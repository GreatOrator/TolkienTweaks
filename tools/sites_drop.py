"""Take records out of a world's sites.dat, so the next load seats those pieces on new ground.

`sites.dat` is gzipped NBT: a root compound holding a list named `data` of site compounds, and an int `DataVersion`.
Each site compound is kept byte for byte; the ones asked for are dropped and the list's count is lowered. The file is
backed up first, and `--dry` only reports.

`--structure` names a template, and `--box` names a block rectangle (x0,x1,z0,z1) that a record's centre must lie in.
With no selector the castle is dropped, which is the one this tool was written for.

    py -3 -P tools/sites_drop.py "run/saves/Chapter 2/dimensions/minecraft/overworld/data/tolkienmobs/sites.dat" \
        "run/chunk-trim-backup/sites-before-<time>.dat" [--structure ID] [--box 4410,4720,-8080,-7760] [--dry]

Run it only with the client closed: it rewrites a file the client writes when it saves.
"""

import gzip
import pathlib
import shutil
import struct
import sys

CASTLE = "tolkienmobs:carndum/carn_dum_castle"
SIZES = {1: 1, 2: 2, 3: 4, 4: 8, 5: 4, 6: 8}


def skip(payload, at, tag):
    if tag in SIZES:
        return at + SIZES[tag]
    if tag == 7:
        return at + 4 + struct.unpack_from(">i", payload, at)[0]
    if tag == 8:
        return at + 2 + struct.unpack_from(">H", payload, at)[0]
    if tag == 9:
        kind, count = payload[at], struct.unpack_from(">i", payload, at + 1)[0]
        at += 5
        for _ in range(count):
            at = skip(payload, at, kind)
        return at
    if tag == 10:
        while payload[at] != 0:
            tag_id = payload[at]
            at += 1
            at = skip(payload, at + 2 + struct.unpack_from(">H", payload, at)[0], tag_id)
        return at + 1
    if tag == 11:
        return at + 4 + 4 * struct.unpack_from(">i", payload, at)[0]
    if tag == 12:
        return at + 4 + 8 * struct.unpack_from(">i", payload, at)[0]
    raise ValueError("unknown tag %d at %d" % (tag, at))


def fields(payload, start):
    found, at = {}, start
    while payload[at] != 0:
        tag_id = payload[at]
        at += 1
        length = struct.unpack_from(">H", payload, at)[0]
        name = payload[at + 2:at + 2 + length].decode("utf-8", "replace")
        at += 2 + length
        if tag_id == 8:
            size = struct.unpack_from(">H", payload, at)[0]
            found[name] = payload[at + 2:at + 2 + size].decode("utf-8", "replace")
        elif tag_id == 11:
            count = struct.unpack_from(">i", payload, at)[0]
            found[name] = list(struct.unpack_from(">%di" % count, payload, at + 4))
        at = skip(payload, at, tag_id)
    return found


def wants(row, structure, box):
    """Whether a site's record is one of the ones asked for. Every selector given has to agree."""
    if structure is not None and row.get("structure") != structure:
        return False
    if box is not None:
        centre = row.get("centre")
        if not centre or len(centre) < 3:
            return False
        if not (box[0] <= centre[0] <= box[1] and box[2] <= centre[2] <= box[3]):
            return False
    return True


def main(argv):
    positional = [value for value in argv if not value.startswith("--")]
    dry = "--dry" in argv
    structure = CASTLE
    box = None
    if "--structure" in argv:
        structure = argv[argv.index("--structure") + 1]
        positional = [value for value in positional if value != structure]
    elif "--box" in argv:
        # A box on its own asks for every record whose centre is in it, whatever it holds.
        structure = None
    if "--box" in argv:
        box = tuple(int(value) for value in argv[argv.index("--box") + 1].split(","))
        if len(box) != 4:
            sys.exit("--box wants x0,x1,z0,z1")
        positional = [value for value in positional
                      if value != argv[argv.index("--box") + 1]]
    if len(positional) != 2:
        sys.exit(__doc__)
    path, backup = pathlib.Path(positional[0]), pathlib.Path(positional[1])
    raw = gzip.decompress(path.read_bytes())
    at = 3
    if raw[at] != 9:
        sys.exit("the root's first tag is not the site list")
    at += 1 + 2 + struct.unpack_from(">H", raw, at + 1)[0]
    if raw[at] != 10:
        sys.exit("the site list does not hold compounds")
    count = struct.unpack_from(">i", raw, at + 1)[0]
    length_at = at + 1
    at += 5

    spans = []
    for _ in range(count):
        start = at
        at = skip(raw, at, 10)
        spans.append((start, at))
    tail = raw[at:]
    check = at
    while raw[check] != 0:
        tag_id = raw[check]
        check = skip(raw, check + 1 + 2 + struct.unpack_from(">H", raw, check + 1)[0], tag_id)
    if check != len(raw) - 1:
        sys.exit("the root did not end the file: %d of %d" % (check, len(raw)))

    drop = [(start, end) for start, end in spans if wants(fields(raw, start), structure, box)]
    print("%d records, %d of them asked for" % (count, len(drop)))
    if not drop:
        print("nothing to do")
        return
    if dry:
        print("dry run: %d would remain" % (count - len(drop)))
        return

    kept = [raw[start:end] for start, end in spans if (start, end) not in drop]
    made = raw[:length_at] + struct.pack(">i", len(kept)) + b"".join(kept) + tail
    backup.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(path, backup)
    path.write_bytes(gzip.compress(made, 9))
    print("wrote %s: %d records, %d bytes; backup %s" % (path, len(kept), len(made), backup))


if __name__ == "__main__":
    main(sys.argv[1:])
