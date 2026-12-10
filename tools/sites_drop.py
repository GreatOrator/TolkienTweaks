"""Take Carn Dum's castle record out of a world's sites.dat, so the next load seats it on the new ground.

`sites.dat` is gzipped NBT: a root compound holding a list named `data` of site compounds, and an int `DataVersion`.
Each site compound is kept byte for byte; the one whose `structure` is the castle is dropped and the list's count is
lowered. The file is backed up first, and `--dry` only reports.

    py -3 -P tools/sites_drop.py "run/saves/Chapter 2/dimensions/minecraft/overworld/data/tolkienmobs/sites.dat" \
        "run/chunk-trim-backup/sites-before-<time>.dat" [--dry]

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
        at = skip(payload, at, tag_id)
    return found


def main(argv):
    path, backup = pathlib.Path(argv[0]), pathlib.Path(argv[1])
    dry = "--dry" in argv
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

    drop = [(start, end) for start, end in spans if fields(raw, start).get("structure") == CASTLE]
    print("%d records, %d of them the castle" % (count, len(drop)))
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
