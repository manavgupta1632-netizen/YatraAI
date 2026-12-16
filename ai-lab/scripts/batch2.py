"""Local review batch. No network, promotion or change to the pilot."""
import csv
import re
from collections import Counter
from pathlib import Path
import approved as a
import cp7c
from repair import d, v2, save

PRIVATE = d.LAB/"private"
BOOK = PRIVATE/"batch2-v3-decisions.csv"


def build(number=2):
    blocks = Path(__file__).with_name(f"batch{number}.txt").read_text(encoding="utf8").strip().split("\n\n")
    for block in blocks:
        header,*turns = block.splitlines()
        lang,city,topic = header.split("|")
        d.require(len(turns)==6 and all(x.strip() for x in turns),topic)
        row = v2.candidate(city,lang,topic,turns)
        row.update(origin=f"synthetic-cp7d-b{number}",group=f"b{number}-"+topic)
        del row["id"]
        row["id"] = d.digest(d.encode(row).encode())[:20]
        yield row


def pattern(row):
    return tuple(cp7c.signature(m["content"]) for m in row["messages"])


def audit(rows, *, extra=(), per_language=6):
    base = v2.read(a.DEST/"train.jsonl")
    base.extend(extra)
    held = v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl")
    for split,h in v2.LOCK.items():
        file = d.OUT/(split+".jsonl")
        d.require(d.digest(file.read_bytes())==h,"holdout changed")
        held.extend(v2.read(file))
    pilot = v2.read(a.DEST/"YatraLM-CP7D-pilot.jsonl")
    d.require(len(pilot)==6 and all(sum(r["messages"]==p["messages"] for r in base)==1 for p in pilot),"pilot")
    seen = {cp7c.signature(r["prompt"]) for r in held}
    seen.update(cp7c.signature(m["content"]) for r in base for m in r["messages"][::2])
    families = {r["family"] for r in base+held if "family" in r}
    d.require(Counter(r["language"] for r in rows)==Counter({lang:per_language for lang in d.LANG}),"language")
    d.require(len({(r["language"],r["route"]) for r in rows})==len(rows),"coverage")
    for r in rows:
        d.require(r["route"] in d.SPLITS["train"] and r["family"] not in families,"split or family")
        families.add(r["family"])
        d.require([m["role"] for m in r["messages"]]==["user","assistant"]*3,"roles")
        for m in r["messages"]:
            text = m["content"]
            d.require(not re.search(r"@|\d{10}|[{}]|<\||https?://",text),"unsafe")
            if m["role"]=="user":
                p = cp7c.signature(text)
                d.require(p and p not in seen,"duplicate or overlap "+text)
                seen.add(p)
            else:
                d.require(len(text.split())<=50,"length "+text)
    print("Masked conversation patterns before/after:",len(set(map(pattern,base))),len(set(map(pattern,base+rows))))


def review(rows,path):
    fields = ["number","id","topic","decision","reviewer","rights","notes"]
    if not path.exists():
        with path.open("x",encoding="utf-8-sig",newline="") as f:
            w = csv.writer(f)
            w.writerow(fields)
            for i,r in enumerate(rows,1):
                w.writerow([i,r["id"],r["family"],"pending","","",""])
    counts = Counter()
    with path.open(encoding="utf-8-sig",newline="") as f:
        for i,(r,s) in enumerate(zip(rows,csv.DictReader(f),strict=True),1):
            d.require((str(i),r["id"],r["family"])==(s["number"],s["id"],s["topic"]),"review mismatch")
            d.require(s["decision"] in ("approve","pending","reject","content_checked"),"decision")
            if s["decision"]=="content_checked":
                d.require(s["reviewer"].strip() and s["rights"]!="cleared","content review")
            if s["decision"]=="approve":
                d.require(s["rights"]=="cleared" and s["reviewer"].strip(),"reviewer/rights")
            counts[s["decision"]]+=1
    return counts


def main():
    rows=list(build())
    audit(rows)
    save(PRIVATE/"batch2-v3-candidates.jsonl",rows)
    print(review(rows,BOOK))
    lines=["# YatraLM · Review batch 2","",
           "18 fictional conversations. Check whether Yatri remembers corrections, respects the traveller’s constraints and avoids guessing. Reply by number with edits or approval and reuse permission. The first language labels the opening message.",""]
    for i,r in enumerate(rows,1):
        lines.extend([f"## {i}. {r['route']} · {r['language']} · {r['family'].replace('-', ' ')}",""])
        for m in r["messages"]:
            name = "Traveller" if m["role"]=="user" else "Yatri"
            lines.extend([f"**{name}**  {m['content']}",""])
    (PRIVATE/"batch2-v3-review.md").write_text("\n".join(lines),encoding="utf8")


if __name__=="__main__":
    main()
