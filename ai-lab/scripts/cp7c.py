"""Read-only input audit. Only local, derived review files are written."""
import csv
import json
import re
from collections import Counter, defaultdict
import dataset as d
import v2

TERMS = sorted({s for city,(region,places,_) in v2.GUIDES.items()
                for s in (city,region,*places)},key=len,reverse=True)
PLACE = re.compile("|".join(map(re.escape,TERMS)),re.I)


def signature(text):
    return d.norm(re.sub(r"\d+", " NUM ",PLACE.sub(" PLACE ",text)))


def flags(row):
    first = row["messages"][0]["content"]
    last = row["messages"][-2]["content"]
    issues = []
    if "solo" in first.lower() and re.search(r"\b(our|we)\b",last,re.I):
        issues.append("solo vs plural")
    if "college" in first.lower() and "stroller" in last:
        issues.append("check stroller context")
    venue = re.search(r"hotel|होटल|guided tour|गाइडेड टूर",last,re.I)
    if (not venue and re.search(r"Shillong|Sohra",last) and
            (row["family"] in ("dialog-stairs","tickets","access") or "luggage counter" in last)):
        issues.append("check city vs venue")
    return issues


def audit():
    rows = v2.read(v2.DEST/"train.jsonl")
    d.require(d.digest((v2.DEST/"train.jsonl").read_bytes()) ==
              "416997736afbad60116c8d940fad5a2715997dbaf9067f4c5cd03d1833dbbfc6","v2.1 changed")
    reviews = v2.reviews(rows,v2.BOOK)
    held = []
    for split,h in v2.LOCK.items():
        path = d.OUT/(split+".jsonl")
        d.require(d.digest(path.read_bytes())==h,"holdout changed")
        held.extend(v2.read(path))
    prior = v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl")
    blocked = {signature(r["prompt"]) for r in held+prior}
    v2.check(rows,{d.norm(r["prompt"]) for r in held+prior})
    groups = defaultdict(list)
    for r in rows:
        parts = tuple(signature(m["content"]) for m in r["messages"][::2])
        groups[parts].append(r)
    counts = Counter()
    queue = []
    for parts,group in groups.items():
        for i,r in enumerate(group):
            issues = flags(r)
            if blocked.intersection(parts):
                issues.append("masked holdout overlap")
            counts.update(issues)
            queue.append(dict(priority=1 if issues else (2 if i==0 else 3),
                              reason=", ".join(issues) or ("template sample" if i==0 else "variant"),
                              cluster=group[0]["id"],size=len(group),**v2.sheet(r)))
    queue.sort(key=lambda x:(x["priority"],x["cluster"]))
    with (v2.DEST/"cp7c-review.csv").open("w",encoding="utf-8-sig",newline="") as f:
        writer = csv.DictWriter(f,list(queue[0]))
        writer.writeheader()
        writer.writerows(queue)
    report = dict(rows=len(rows),templates=len(groups),largest_cluster=max(map(len,groups.values())),
                  flagged=sum(r["priority"]==1 for r in queue),signals=dict(counts),reviews=reviews)
    print(json.dumps(report,indent=2))
    (v2.DEST/"cp7c.json").write_text(json.dumps(report,indent=2)+"\n",encoding="utf8")


if __name__=="__main__":
    audit()
