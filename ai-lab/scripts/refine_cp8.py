"""Build a private candidate from verified source rows. No network or model calls."""
from copy import deepcopy
from collections import Counter
import json
from cp8_preflight import curate, d, v2, inspect, adaptive_row, conversation
from cp8_edits import math_pair, guide_pair

ROOT = d.LAB / "private"
GUIDE = {"vegetarian", "fare", "access", "rain"}


def revise(row, decision):
    if decision == "owner":
        return row
    family = row["family"]
    if family in curate.OPS:
        texts = math_pair(row, curate.OPS[family], curate.VALUES[family])
    elif family in GUIDE and row["origin"] == "synthetic-v2":
        texts = guide_pair(row, v2.GUIDES[row["route"]][1])
    else:
        return row
    d.require(len(row["messages"]) == len(texts) == 2, "would lose history")
    result = deepcopy(row)
    for msg, text in zip(result["messages"], texts):
        msg["content"] = text
    result.update(origin="synthetic-cp8-reviewed", parent=result.pop("id"))
    result["id"] = d.digest(d.encode(result).encode())[:20]
    return result


def build():
    receipt = json.loads((ROOT/"cp8-adaptive.json").read_text("utf8"))
    folder = (ROOT/receipt["source"]).parent
    d.require(inspect(folder)["sha256"] == receipt["sha256"], "source changed")
    export = ROOT / receipt["export"]
    d.require(d.digest(export.read_bytes()) == receipt["export_sha256"], "provider export changed")
    originals = Counter(conversation(adaptive_row(row, False)) for row in v2.read(export))
    records = v2.read(folder/"records.jsonl")
    audit = v2.read(folder/"audit.jsonl")
    log = {entry["id"]:entry for entry in audit if entry["decision"] != "hold"}
    blocked = {curate.b.cp7c.signature(r["prompt"]) for r in
               curate.challenge()+v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl")}
    changes = Counter()
    selected = []
    for row in records:
        key = conversation(dict(messages=row["messages"]))
        d.require(originals.pop(key, 0) == 1, "unmatched original")
        entry = log[row["id"]]
        new = revise(row, entry["decision"])
        if new != row:
            entry.update(id=new["id"], cp7d_id=row["id"], reviewer="Codex CP8 wording review",
                         basis="Locally revised after Adaptive Data review")
            changes[row["family"]] += 1
        curate.validate(new, blocked)
        selected.append(new)
    d.require(not originals, "extra provider rows")
    d.require(len({d.norm(r["messages"][0]["content"]) for r in selected}) ==
              len({d.norm(r["messages"][0]["content"]) for r in records}), "opening prompt collision")
    payload = [dict(messages=r["messages"]) for r in selected]
    dest = ROOT / ("cp8-candidate-" + d.digest(d.encode(payload).encode())[:12])
    dest.mkdir(exist_ok=True)
    for name, data in [("records", selected), ("audit", audit), ("conversations", payload)]:
        curate.b.save(dest/(name+".jsonl"), data)
    summary = dict(selected=len(selected), revised=sum(changes.values()), changes=changes,
                   decisions=Counter(a["decision"] for a in audit),
                   sha256=d.digest((dest/"conversations.jsonl").read_bytes()),
                   source_sha256=receipt["sha256"], export_sha256=receipt["export_sha256"],
                   language=Counter(r["language"] for r in selected),
                   masked_patterns=len(set(map(curate.b.pattern, selected))))
    (dest/"summary.json").write_text(json.dumps(summary, indent=2), encoding="utf8")
    inspect(dest)
    print(dest.name, summary)


if __name__ == "__main__":
    build()
