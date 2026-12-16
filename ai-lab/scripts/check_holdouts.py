"""Audit frozen evaluation data against the local CP7D export without generating replies."""
import re
from collections import Counter, defaultdict
from pathlib import Path
import json
import curate as c
from repair import d,v2


def check_math(row):
    family = row["family"]
    if family not in ("evaluation-5","evaluation-12","validation-3"):
        return False
    numbers = list(map(int,re.findall(r"\d+",row["prompt"])))
    if family=="evaluation-5":
        repeated,constant,total = numbers
        d.require(constant==100,"unexpected fixed cost")
        expected = total-2*repeated-constant
    else:
        total, = numbers
        expected = total//2 if family=="validation-3" else 3*total//4
    d.require(row["rubric"]==f"₹{expected}"+(" each" if family=="validation-3" else ""),"wrong amount")
    return True


def check_challenge(rows, blocked):
    d.require(Counter(r["language"] for r in rows) == Counter({l: 6 for l in d.LANG}), "language balance")
    d.require(Counter(r["route"] for r in rows) == Counter({r: 9 for r in d.SPLITS["evaluation"]}), "route balance")
    by_id = {r["id"]: r for r in rows}
    d.require(len(by_id) == len(rows) and all(by_id), "duplicate or missing id")
    seen = set()
    for row in rows:
        key = c.b.cp7c.signature(row["prompt"])
        d.require(key and key not in seen and key not in blocked, "challenge overlap")
        d.require(row["rubric"].strip() and "answer" not in row, "invalid rubric")
        seen.add(key)
    calculations = {
        "split": lambda total, friends: total / (friends + 1),
        "reserve": lambda total, reserve, room: (total - reserve - room) / 2,
        "refund": lambda cap, paid, returned: cap - paid + returned,
        "prepaid": lambda people, room: room / people,
        "duration": lambda start, end, buffer: end * 60 - buffer,
    }
    for name, calculate in calculations.items():
        row = by_id[name]
        result = calculate(*map(int, re.findall(r"\d+", row["prompt"])))
        expected = "%d:%02d pm" % divmod(result, 60) if name == "duration" else f"₹{result:g}"
        d.require(re.search(re.escape(expected) + r"(?!\d)", row["rubric"]), "wrong challenge result")
    return dict(rows=len(rows), masked_patterns=len(seen), math_checked=len(calculations))


def audit(folder):
    train = v2.read(folder/"records.jsonl")
    blocked = {c.b.cp7c.signature(m["content"]) for r in train for m in r["messages"][::2]}
    blocked.update(c.b.cp7c.signature(r["prompt"]) for r in v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl"))
    sources = {r["source"] for r in train}
    seen=set()
    out={}
    for split,h in v2.LOCK.items():
        file=d.OUT/(split+".jsonl")
        d.require(d.digest(file.read_bytes())==h,"snapshot changed")
        rows=v2.read(file)
        signatures=Counter()
        groups=defaultdict(list)
        for r in rows:
            d.require(r["split"]==split and r["route"] in d.SPLITS[split],"route")
            d.require(r["source"] not in sources and r["source"]==v2.GUIDES[r["route"]][2],"source")
            d.require(r["rubric"].strip() and "answer" not in r,"invalid rubric")
            key=c.b.cp7c.signature(r["prompt"])
            d.require(key not in blocked and d.norm(r["prompt"]) not in seen,"overlap")
            signatures[key]+=1
            seen.add(d.norm(r["prompt"]))
            groups[r["group"]].append(r)
        for group in groups.values():
            d.require(sorted(r["language"] for r in group)==sorted(d.LANG),"missing translation")
            d.require(len({r["rubric"] for r in group})==1,"rubric differs")
        blocked.update(signatures)
        sources.update(r["source"] for r in rows)
        out[split]=dict(rows=len(rows),translation_groups=len(groups),masked_patterns=len(signatures),
                         task_families=len({r["family"] for r in rows}),math_checked=sum(map(check_math,rows)))
    out["challenge"] = check_challenge(c.challenge(), blocked)
    return out


if __name__=="__main__":
    import sys
    folder=Path(sys.argv[1])
    result=json.dumps(audit(folder),indent=2)
    (folder/"holdout-audit.json").write_text(result,encoding="utf8")
    print(result)
