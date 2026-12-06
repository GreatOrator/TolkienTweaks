"""Verify every block in docs/chapter-one-walk.md against the Java tables, mechanically.

Reads (textually, no compile):
  Marks.VISITED, Pins.SOURCE, Sites.STANDING, ArdaMap.hobbitonMilestone/gundabadStone,
  TownHalls.key for the halls and Bree.BARLIMAN.
Then checks the doc three ways:
  1. every block in a code span is one a table writes (a named history number is allowed);
  2. each stop section carries exactly the blocks its keys say;
  3. the route table's steps follow Campaign's page line, with each page's giver and turn-in.

Run from the project root: python tools/verify_walk_blocks.py [doc]
A missing block, a block under the wrong label, a step out of the page line or a page handed over by the wrong
body all exit non-zero, so this can be run before a commit the way compileJava is.
"""
import io, re, sys

JAVA = "src/main/java/com/greatorator/tolkienmobs/"
MARKS = JAVA + "faction/Marks.java"
PINS = JAVA + "faction/Pins.java"
SITES = JAVA + "faction/Sites.java"
TOWNHALLS = JAVA + "faction/TownHalls.java"
BREE = JAVA + "faction/Bree.java"
ARDAMAP = JAVA + "world/registration/ArdaMap.java"
CAMPAIGN = JAVA + "faction/Campaign.java"
DOC = sys.argv[1] if len(sys.argv) > 1 else "docs/chapter-one-walk.md"

def read(path):
    with io.open(path, "r", encoding="utf-8", newline="") as f:
        return f.read().replace("\r\n", "\n")

ENTRY = re.compile(r'Map\.entry\(\s*(.+?)\s*,\s*new BlockPos\(\s*(-?\d+)\s*,\s*(-?\d+)\s*,\s*(-?\d+)\s*\)\s*\)')
CONST = re.compile(r'public static final String ([A-Z0-9_]+)\s*=\s*"([^"]*)"\s*;')

classes = {}
for name, path in (("Sites", SITES), ("Bree", BREE), ("TownHalls", TOWNHALLS)):
    classes[name] = dict(CONST.findall(read(path)))
sites = classes["Sites"]
m = re.search(r'static final String KEY\s*=\s*"([^"]*)"', read(TOWNHALLS))
hall_key = m.group(1) if m else None

positions = []

def key_of(expr):
    expr = expr.strip()
    m = re.fullmatch(r'"([^"]*)"', expr)
    if m:
        return m.group(1)
    m = re.fullmatch(r'(\w+)\.([A-Z0-9_]+)\s*\+\s*"([^"]*)"', expr)
    if m and m.group(2) in classes.get(m.group(1), {}):
        return classes[m.group(1)][m.group(2)] + m.group(3)
    m = re.fullmatch(r'(\w+)\.([A-Z0-9_]+)', expr)
    if m:
        return classes.get(m.group(1), {}).get(m.group(2))
    m = re.fullmatch(r'TownHalls\.key\("([^"]*)"\)', expr)
    if m and hall_key:
        return hall_key + m.group(1)
    return None

def table(text):
    """key -> BlockPos, and every literal position recorded whether or not its key resolves."""
    out = {}
    for m in ENTRY.finditer(text):
        pos = (int(m.group(2)), int(m.group(3)), int(m.group(4)))
        positions.append(pos)
        key = key_of(m.group(1))
        if key is not None:
            out[key] = pos
    return out

marks = table(read(MARKS))
pins = table(read(PINS))

arda = read(ARDAMAP)
def method_pos(name):
    m = re.search(r'BlockPos ' + name + r'\(\)\s*\{\s*return new BlockPos\(\s*(-?\d+)\s*,\s*(-?\d+)\s*,\s*(-?\d+)\s*\)\s*;\s*\}', arda)
    if not m:
        sys.exit("could not read ArdaMap." + name + "()")
    return (int(m.group(1)), int(m.group(2)), int(m.group(3)))

hobbiton_stone = method_pos("hobbitonMilestone")
gundabad_stone = method_pos("gundabadStone")

sites_text = read(SITES)
standing = re.findall(r'new Stand\("([^"]+)", "([^"]+)"\)', sites_text)

code_blocks = set(positions) | {hobbiton_stone, gundabad_stone}

doc = read(DOC)
problems = []

def fmt(p):
    return "%d, %d, %d" % p

# ---- 1. every block in a code span is a block a table writes ----------------------------------
HISTORY = {(4864, 0, -3328)}   # the camp anchor retired with PINNED_BUILDS, named in the doc as retired
TRIPLE = re.compile(r'(-?\d{1,5}),\s*(-?\d{1,5}),\s*(-?\d{1,5})')
checked = 0
for span in re.finditer(r'`([^`\n]*)`', doc):
    for m in TRIPLE.finditer(span.group(1)):
        p = (int(m.group(1)), int(m.group(2)), int(m.group(3)))
        checked += 1
        if p in code_blocks or p in HISTORY:
            continue
        line = doc.count("\n", 0, span.start()) + 1
        problems.append("line %d: block %s is in no table" % (line, fmt(p)))

# ---- 2. each stop section carries the blocks its keys say -------------------------------------
print("== registry ==")
print("Marks.VISITED keys: %d, Pins.SOURCE keys: %d, Sites.STANDING: %s" %
      (len(marks), len(pins), ", ".join(s[0] for s in standing)))
print("hobbitonMilestone %s, gundabadStone %s" % (fmt(hobbiton_stone), fmt(gundabad_stone)))

sections = {}
heads = [(m.start(), m.group(0)) for m in re.finditer(r'^#{2,3} .*$', doc, re.M)]
for i, (start, head) in enumerate(heads):
    end = heads[i + 1][0] if i + 1 < len(heads) else len(doc)
    sections[head.strip()] = doc[start:end]

def section(prefix):
    for head, body in sections.items():
        if head.startswith(prefix):
            return head, body
    sys.exit("no section starting %r" % prefix)

def carries(prefix, label, pos):
    head, body = section(prefix)
    if fmt(pos) not in body:
        problems.append("%s: %s %s is missing from the section" % (head, label, fmt(pos)))

def no_extras(prefix, expected):
    """A stop section may carry only the blocks its own keys write."""
    head, body = section(prefix)
    allowed = set(expected) | HISTORY
    for span in re.finditer(r'`([^`\n]*)`', body):
        for m in TRIPLE.finditer(span.group(1)):
            p = (int(m.group(1)), int(m.group(2)), int(m.group(3)))
            if p not in allowed:
                problems.append("%s: block %s is not one of this stop's keys" % (head, fmt(p)))

for label, pos in [("arrival (Marks)", marks["rivendell"]), ("pin", pins["rivendell"]),
                   ("milestone", pins["rivendell.stone"])]:
    carries("### Rivendell", label, pos)

for label, pos in [("arrival (Marks)", marks["thorenhad"]),
                   ("camp pin", pins[sites["ELLADAN_CAMP"]]),
                   ("camp stone", pins[sites["ELLADAN_CAMP"] + ".stone"]),
                   ("keeper", pins[sites["ELLADAN_CAMP"] + ".keeper"]),
                   ("road end", pins[sites["ELLADAN_CAMP"] + ".end"])]:
    carries("### Thorenhad", label, pos)

for label, pos in [("arrival (Marks)", marks[sites["WOOD_RUIN"]]),
                   ("build pin", pins[sites["WOOD_RUIN"]]),
                   ("steed (.body)", pins[sites["WOOD_RUIN"] + ".body"]),
                   ("road end (.end)", pins[sites["WOOD_RUIN"] + ".end"])]:
    carries("### the wood ruin", label, pos)

for label, pos in [("name pin", pins["ford"]), ("road marker", pins["ford.road"])]:
    carries("### the ford", label, pos)

for label, pos in [("arrival (Marks)", marks["barachen"]),
                   ("name pin", pins["barachen"]),
                   ("camp pin", pins[sites["BARACHENS_CAMP"]]),
                   ("camp stone", pins[sites["BARACHENS_CAMP"] + ".stone"]),
                   ("keeper", pins[sites["BARACHENS_CAMP"] + ".keeper"]),
                   ("road end", pins[sites["BARACHENS_CAMP"] + ".end"])]:
    carries("### Barachen's fire", label, pos)

for cave in ("TROLL_CAVE", "TROLL_CAVE_2", "TROLL_CAVE_3"):
    key = sites[cave]
    carries("### the three crags", cave + " pin", pins[key])
    carries("### the three crags", cave + " mouth (Marks)", marks[key])

# the sheet's own arithmetic: a crag's mark is its pin's x + 16 and z + 34
for cave in ("TROLL_CAVE", "TROLL_CAVE_2", "TROLL_CAVE_3", "TROLL_CAVE_4"):
    pin, mouth = pins[sites[cave]], marks[sites[cave]]
    if (mouth[0], mouth[2]) != (pin[0] + 16, pin[2] + 34):
        problems.append("%s: the mark %s is not the pin's x+16/z+34, pin %s"
                        % (cave, fmt(mouth), fmt(pin)))

carries("### Matuna's crag", "lair pin", pins[sites["TROLL_CAVE_4"]])
carries("### Matuna's crag", "mouth (Marks)", marks[sites["TROLL_CAVE_4"]])

barliman_key = classes["Bree"]["BARLIMAN"]
towns = [("Hobbiton arrival", marks["hobbiton"]), ("Hobbiton name pin", pins["hobbiton"]),
         ("Hobbiton hall", pins[hall_key + "hobbiton"]), ("Hobbiton stone", hobbiton_stone),
         ("Michel Delving arrival", marks["micheldelving"]), ("Michel Delving pin", pins["micheldelving"]),
         ("Michel Delving stone", pins["micheldelving.stone"]),
         ("Bucklebury arrival", marks["bucklebury"]), ("Bucklebury pin", pins["bucklebury"]),
         ("Bucklebury hall", pins[hall_key + "bucklebury"]), ("Bucklebury stone", pins["bucklebury.stone"]),
         ("Bree arrival", marks["bree"]), ("Bree pin", pins["bree"]),
         ("Bree hall", pins[hall_key + "bree"]), ("Bree stone", pins["bree.stone"]),
         ("Barliman", pins[barliman_key]),
         ("Forsaken Inn arrival", marks["forsakeninn"]),
         ("Forsaken Inn village", pins[sites["MEDIEVAL_VILLAGE"]]),
         ("Forsaken Inn name", pins["forsakeninn"]), ("Forsaken Inn stone", pins["forsakeninn.stone"]),
         ("Weathertop arrival", marks["weathertop"]), ("Weathertop name", pins["weathertop"]),
         ("Weathertop hill", pins[sites["WEATHERTOP"]])]
for label, pos in towns:
    carries("## The towns on the way", label, pos)

carries("## The one reading still open", "Gundabad stone (gundabadStone)", gundabad_stone)
carries("## The one reading still open", "Gundabad jump (Marks)", marks["gundabad"])

# and nothing else in a stop section: a wrongly labelled block fails even when it exists in code
no_extras("### Rivendell", [marks["rivendell"], pins["rivendell"], pins["rivendell.stone"]])
no_extras("### Thorenhad", [marks["thorenhad"], pins[sites["ELLADAN_CAMP"]],
                              pins[sites["ELLADAN_CAMP"] + ".stone"],
                              pins[sites["ELLADAN_CAMP"] + ".keeper"],
                              pins[sites["ELLADAN_CAMP"] + ".end"]])
no_extras("### the wood ruin", [marks[sites["WOOD_RUIN"]], pins[sites["WOOD_RUIN"]],
                                pins[sites["WOOD_RUIN"] + ".body"], pins[sites["WOOD_RUIN"] + ".end"]])
no_extras("### the ford", [pins["ford"], pins["ford.road"]])
no_extras("### Barachen's fire", [marks["barachen"], pins["barachen"], pins[sites["BARACHENS_CAMP"]],
                                  pins[sites["BARACHENS_CAMP"] + ".stone"],
                                  pins[sites["BARACHENS_CAMP"] + ".keeper"],
                                  pins[sites["BARACHENS_CAMP"] + ".end"]])
no_extras("### the three crags", [pins[sites[c]] for c in ("TROLL_CAVE", "TROLL_CAVE_2", "TROLL_CAVE_3")]
          + [marks[sites[c]] for c in ("TROLL_CAVE", "TROLL_CAVE_2", "TROLL_CAVE_3")])
no_extras("### Matuna's crag", [pins[sites["TROLL_CAVE_4"]], marks[sites["TROLL_CAVE_4"]]])
no_extras("## The towns on the way", [p for _, p in towns])
no_extras("## The one reading still open", [gundabad_stone, marks["gundabad"]])

# ---- 3. the route table against Campaign.PAGE_LINES -------------------------------------------
campaign = read(CAMPAIGN)
west_start = campaign.index("Alliance.WEST, List.of(")
west_end = campaign.index("// 2-1 - Onward", west_start)
west = campaign[west_start:west_end]

def page_args(text):
    out = []
    for m in re.finditer(r'new Page\(', text):
        i = m.end()
        depth, start = 1, i
        while depth:
            if text[i] == '(':
                depth += 1
            elif text[i] == ')':
                depth -= 1
            i += 1
        inner = text[start:i - 1]
        args, depth, cur = [], 0, ''
        for c in inner:
            if c == '(':
                depth += 1
            elif c == ')':
                depth -= 1
            if c == ',' and depth == 0:
                args.append(cur.strip())
                cur = ''
            else:
                cur += c
        args.append(cur.strip())
        out.append(args)
    return out

pages = page_args(west)
print("\n== Campaign, chapter one: %d pages ==" % len(pages))
code = []
for args in pages:
    giver = args[5].strip().strip('"')
    turn = args[6].strip().strip('"')
    code.append((giver, turn))
    print("  giver %-12s turn-in %s" % (giver or "(the herald)", turn))

order = []
for m in re.finditer(r'^\s*//\s*((?:\d+-\d+[a-z]?|\d+)(?:\s*(?:,|and)\s*(?:\d+-\d+[a-z]?|\d+))*)\s', west, re.M):
    for token in re.split(r'\s*(?:,|and)\s*', m.group(1)):
        if token:
            order.append(token)
print("  page line order: " + ", ".join(order))

route_head, route = section("## The route")
rows = []
for line in route.split("\n"):
    if not line.startswith("|") or "---" in line:
        continue
    cells = [c.strip() for c in line.strip().strip("|").split("|")]
    if len(cells) < 6 or not cells[0].isdigit():
        continue
    rows.append(cells)

print("\n== route table: %d steps ==" % len(rows))

STOP_KEYS = {
    "Rivendell": marks["rivendell"],
    "Thorenhad": marks["thorenhad"],
    "the wood ruin": marks[sites["WOOD_RUIN"]],
    "the ford": pins["ford"],
    "Bandrith's crag": marks[sites["TROLL_CAVE"]],
    "Hoklond's crag": marks[sites["TROLL_CAVE_2"]],
    "Sholdroth's crag": marks[sites["TROLL_CAVE_3"]],
    "Barachen's fire": marks["barachen"],
    "Matuna's crag": marks[sites["TROLL_CAVE_4"]],
}

def stop_of(cell):
    name = re.sub(r'[*`]', '', cell).strip()
    for key in STOP_KEYS:
        if key.lower() in name.lower():
            return key
    return None

# the three cave readings are one page in Campaign, so the order folds them together
groups = []
for token in order:
    flat = "1-8" if token.startswith("1-8") else token
    if not groups or groups[-1] != flat:
        groups.append(flat)
if len(groups) != len(code):
    sys.exit("page line has %d names but %d pages" % (len(groups), len(code)))
group_index = {}
for token in order:
    group_index[token] = groups.index("1-8" if token.startswith("1-8") else token)
for token in groups:
    group_index[token] = groups.index(token)
for suffix in "abcd":
    group_index["1-8" + suffix] = groups.index("1-8")

def label_of(cell):
    m = re.match(r'([0-9]+-[0-9]+[a-d]?|[0-9]+)', re.sub(r'[*`]', '', cell).strip())
    return m.group(1) if m else None

steps = []
for cells in rows:
    num, stop, block, page, giver, standing = cells[0], cells[1], cells[2], cells[3], cells[4], cells[5]
    m = TRIPLE.search(block)
    if not m:
        if "nowhere" not in block:
            problems.append("step %s: no block in %r" % (num, block))
        steps.append((int(num), stop, page, giver, None, None))
        continue
    pos = (int(m.group(1)), int(m.group(2)), int(m.group(3)))
    key = stop_of(stop)
    if key is None:
        problems.append("step %s: %r has no expected arrival block" % (num, stop))
    elif STOP_KEYS[key] != pos:
        problems.append("step %s (%s): arrival is %s, the code says %s"
                        % (num, key, fmt(pos), fmt(STOP_KEYS[key])))
    steps.append((int(num), stop, page, giver, key, pos))

if [s[0] for s in steps] != list(range(1, len(steps) + 1)):
    problems.append("route step numbers are not 1..%d" % len(steps))
if len(steps) != 19:
    problems.append("route table has %d steps, the sheet says nineteen" % len(steps))

# the pages, in order, with the giver carried over a return leg
prev_giver = None
page_seq = []
for num, stop, page, giver, key, pos in steps:
    label = label_of(page)
    if label is None:
        problems.append("step %d: no page label in %r" % (num, page))
        continue
    idx = group_index.get(label)
    if idx is None:
        problems.append("step %d: page %r is not on Campaign's chapter-one line" % (num, label))
        continue
    page_seq.append(idx)
    given = giver.split(";")[0].strip()
    given = re.sub(r'[*`]', '', given)
    expect = code[idx][0]
    if given in ("-", ""):
        given = prev_giver
        if given is None:
            problems.append("step %d: a dash with no page before it" % num)
            continue
    else:
        prev_giver = given
    if "herald" in given.lower():
        given = "herald"
    want = "herald" if expect == "" else expect.lower()
    if given.lower() != want:
        problems.append("step %d (page %s): handed over by %r, Campaign says %r"
                        % (num, label, given, expect or "(the herald)"))
    if "answered by" in giver:
        answer = re.sub(r'[*`]', '', giver.split("answered by")[1]).strip()
        if answer.lower() != code[idx][1].lower():
            problems.append("step %d (page %s): answered by %r, Campaign's turn-in is %r"
                            % (num, label, answer, code[idx][1]))
    elif num == 1:
        problems.append("step 1: page 1-1 should say Elrond answers it, Campaign's turn-in is %r"
                        % code[idx][1])

if page_seq != sorted(page_seq):
    problems.append("the steps do not follow the page line: %s" % page_seq)
if page_seq and page_seq[0] != 0:
    problems.append("the walk does not open on 1-1")
missing = [i for i in range(len(code)) if i not in page_seq]
if missing:
    problems.append("pages skipped: %s" % [groups[i] for i in missing])

# the herald itself: page 1-1 is the one handed over by nobody but the hall's herald
if code and code[0][0] != "":
    problems.append("page 1-1's giver is %r, not the herald" % code[0][0])
if "herald" not in steps[0][3].lower():
    problems.append("step 1 does not say the herald hands over 1-1")

print("\n== result ==")
if problems:
    for p in problems:
        print("FAIL " + p)
    sys.exit(1)
print("OK - %d blocks in code spans, every one written by the tables; %d steps on Campaign's order; "
      "1-1 at the herald, answered by Elrond" % (checked, len(steps)))
