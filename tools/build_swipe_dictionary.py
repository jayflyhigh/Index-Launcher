#!/usr/bin/env python3
"""Generate a gesture dictionary from a locally installed SCOWL/Hunspell en_US.
The generated, normalized list is a modified version; see the accompanying license.
"""
import re
import sys
import unicodedata
from pathlib import Path

base = Path(sys.argv[1] if len(sys.argv) > 1 else "/usr/share/hunspell/en_US")
output = Path(sys.argv[2] if len(sys.argv) > 2 else "app/src/main/res/raw/swipe_english.txt")
rules = {}
cross = {}
for line in base.with_suffix(".aff").read_text(encoding="utf-8").splitlines():
    fields = line.split()
    if not fields or fields[0] not in ("PFX", "SFX"):
        continue
    kind, flag = fields[:2]
    if len(fields) == 4:
        cross[kind, flag] = fields[2] == "Y"
        continue
    strip, add, cond = fields[2:5]
    rules.setdefault((kind, flag), []).append(
        ("" if strip == "0" else strip, "" if add == "0" else add.split("/")[0],
         re.compile(("^" + cond) if kind == "PFX" else (cond + "$")))
    )

def apply(word, kind, flag):
    for strip, add, cond in rules.get((kind, flag), ()):
        if not cond.search(word):
            continue
        if kind == "PFX" and word.startswith(strip):
            yield add + word[len(strip):]
        elif kind == "SFX" and word.endswith(strip):
            yield (word[:-len(strip)] if strip else word) + add

words = set()
def include(word):
    word = "".join(c for c in unicodedata.normalize("NFD", word.lower()) if not unicodedata.combining(c))
    if re.fullmatch("[a-z]{2,40}", word):
        words.add(word)

for line in base.with_suffix(".dic").read_text(encoding="utf-8").splitlines()[1:]:
    entry = line.split(maxsplit=1)[0] if line.strip() else ""
    word, _, flags = entry.partition("/")
    if "!" in flags or "c" in flags:  # Respect NOSUGGEST and ONLYINCOMPOUND.
        continue
    include(word)
    for flag in flags:
        for kind in ("PFX", "SFX"):
            for derived in apply(word, kind, flag):
                include(derived)
                if kind == "SFX" and cross.get((kind, flag)):
                    for p in flags:
                        if cross.get(("PFX", p)):
                            for combined in apply(derived, "PFX", p):
                                include(combined)

output.parent.mkdir(parents=True, exist_ok=True)
output.write_text("\n".join(sorted(words)) + "\n", encoding="ascii")
print(f"{len(words):,} normalized English words written to {output}")
