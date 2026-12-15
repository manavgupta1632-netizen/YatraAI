"""Apply the two reviewed edits to the v2.2 snapshot."""
import re
from copy import deepcopy
import repair
from repair import d,v2

DEST = d.OUT.parent/"v2.3"
BOOK = d.LAB/"private/cp7d-reviews.csv"
ORIGINAL = "15cd7e93172adee63021 f7aebcb3b7a3ffcbe6af 672f92841037ff1e90ce b59b66091991f760ae05 b0df585e133d2dc56b19 52d1ca55a68089d3249e".split()
EDITS = {ORIGINAL[4]:("पहले Shillong रखें।","पहले Shillong में रुको।"),
         ORIGINAL[5]:("Pehle Sohra, phir proper break.","Pehle Sohra mein break lo.")}


def edit(row):
    if row["id"] not in EDITS:
        return row
    old,new = EDITS[row["id"]]
    r = deepcopy(row)
    msg = r["messages"][1]
    d.require(msg["content"].startswith(old),"source changed")
    msg["content"] = new + msg["content"][len(old):]
    r.update(parent=r.pop("id"),origin="synthetic-v2.3")
    r["id"] = d.digest(d.encode(r).encode())[:20]
    return r


def prepare():
    rows,decisions = repair.main()
    revised = {r["id"]:edit(r) for r in rows}
    pilot = [revised[key] for key in ORIGINAL]
    review = (d.LAB/"private/pilot-review.md").read_text(encoding="utf-8-sig")
    d.require(re.findall(r"Review ID — (\w+)",review)==ORIGINAL,"review order")
    d.require([s.strip() for s in re.findall(r"^\*\*(?:Traveller|Yatri)\*\*(.*)$",review,re.M)]==
              [m["content"] for r in pilot for m in r["messages"]],"review mismatch")
    held = [r for name in v2.LOCK for r in v2.read(d.OUT/(name+".jsonl"))]
    held += v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl")
    v2.check(list(revised.values()),{d.norm(r["prompt"]) for r in held})
    DEST.mkdir(exist_ok=True)
    repair.save(DEST/"train.jsonl",revised.values())
    counts = v2.reviews(pilot,BOOK)
    if counts.get("approve")!=6:
        return []
    return [{"messages":r["messages"]} for r in pilot]


if __name__=="__main__":
    batch = prepare()
    if batch:
        repair.save(DEST/"YatraLM-CP7D-pilot.jsonl",batch)
        print("Approved messages-only rows:",len(batch))
