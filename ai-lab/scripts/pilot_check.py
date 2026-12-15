"""Compare an unordered Adaptive Data export against the exact six source chats."""
import json
import re
import sys
import approved as a
from repair import d,v2

PRIVATE = d.LAB/"private"


def compare(source,output):
    by_prompt = {d.encode(r["messages"][:-1]):(i,r["messages"][-1]["content"])
                 for i,r in enumerate(source,1)}
    d.require(len(by_prompt)==len(output)==len(source)==6,"pilot size")
    pairs = {}
    for row in output:
        prompt = d.encode(json.loads(row["original_prompt"]))
        d.require(prompt in by_prompt,"unexpected or duplicate history")
        i,original = by_prompt.pop(prompt)
        d.require(original==row["original_completion"] and not row["enhanced_prompt"],"changed source")
        reply = row["enhanced_completion"]
        d.require(isinstance(reply,str) and reply.strip(),"empty reply")
        issues = []
        if len(reply.split())>45:
            issues.append("over 45 words")
        if "₹" in reply and "₹" not in original:
            issues.append("new currency claim")
        if bool(re.search("[ऀ-ॿ]",original)) != bool(re.search("[ऀ-ॿ]",reply)):
            issues.append("check script")
        pairs[i] = (original,reply,issues)
    return pairs


def report(name):
    source = v2.read(a.DEST/"YatraLM-CP7D-pilot.jsonl")
    pairs = compare(source,v2.read(PRIVATE/(name+".jsonl")))
    lines = ["# Yatri pilot comparison", "", "Generated replies are pending review. No automatic promotion."]
    for i,(original,reply,issues) in sorted(pairs.items()):
        print(i,len(original),len(reply),len(reply.split()),issues)
        lines.extend(["",f"## {i}", ""])
        for m in source[i-1]["messages"][:-1]:
            lines.extend([m["role"].title()+" — "+m["content"],""])
        lines.extend(["Approved reply — "+original,"","Generated reply — "+reply,"",
                      "Checks — "+(", ".join(issues) or "manual review needed")])
    (PRIVATE/(name+".md")).write_text("\n".join(lines),encoding="utf8")


if __name__=="__main__":
    report("cp7d-short" if "--short" in sys.argv else "cp7d-output")
