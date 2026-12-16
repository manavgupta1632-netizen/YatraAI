"""Offline integrity checks only. Does not send data or authorize a run."""
from collections import Counter
import json
from pathlib import Path
import sys

import check_holdouts
import curate
from repair import d, v2


def verify(records, payload, history, owners):
    selected = [a for a in history if a["decision"] in {"owner", "assistant"}]
    d.require(all(a["decision"] in {"owner", "assistant", "hold"} for a in history), "unknown decision")
    by_id = {a["id"]: a for a in selected}
    d.require(len(by_id) == len(selected) == len(records) == len(payload), "row count or duplicate audit")
    seen = set()
    counts = Counter()
    for row, item in zip(records, payload):
        key = row["id"]
        d.require(key in by_id and key not in seen, "missing or duplicate record")
        seen.add(key)
        audit = by_id[key]
        d.require(item == {"messages": row["messages"]}, "export mismatch")
        d.require(all(row[k] == audit[k] for k in ("family", "source", "language")), "audit metadata")
        owner = d.encode(item["messages"]) in owners
        d.require(audit["decision"] == ("owner" if owner else "assistant"), "review attribution")
        d.require((audit["reuse"] == "owner-cleared") == owner, "reuse attribution")
        counts[audit["decision"]] += 1
    d.require(counts["owner"] == len(owners), "owner export incomplete")
    return counts


def conversation(item):
    d.require(not any(k.startswith(("original_", "enhanced_")) for k in item), "mixed export format")
    if "messages" in item:
        d.require("prompt" not in item and "completion" not in item, "ambiguous format")
        turns = item["messages"]
    else:
        prompt, completion = item.get("prompt"), item.get("completion")
        if isinstance(prompt, str):
            prompt = [dict(role="user", content=prompt)]
        if isinstance(completion, str):
            completion = [dict(role="assistant", content=completion)]
        d.require(isinstance(prompt, list) and isinstance(completion, list)
                  and len(prompt) % 2 == 1 and len(completion) == 1, "unsupported chat format")
        turns = prompt + completion
    d.require(isinstance(turns, list) and turns and len(turns) % 2 == 0, "incomplete chat")
    for i, turn in enumerate(turns):
        d.require(isinstance(turn, dict) and set(turn) == {"role", "content"}
                  and turn["role"] == ("user", "assistant")[i % 2]
                  and isinstance(turn["content"], str) and turn["content"].strip(), "invalid turn")
    return tuple(turn["content"] for turn in turns)


def adaptive_row(item, enhanced):
    fields = {"original_prompt", "original_completion", "enhanced_prompt", "enhanced_completion"}
    d.require(fields.issubset(item) and not {"messages", "prompt", "completion"}.intersection(item),
              "ambiguous Adaptive Data row")
    prompt = item["original_prompt"]
    reply = item["original_completion"]
    if enhanced:
        if item["enhanced_prompt"] not in (None, ""):
            prompt = item["enhanced_prompt"]
        reply = item["enhanced_completion"]
    if isinstance(prompt, str):
        prompt = json.loads(prompt)
    d.require(isinstance(prompt, list) and isinstance(reply, str) and reply.strip(), "invalid Adaptive Data row")
    return dict(prompt=prompt, completion=reply)


def audit_export(original, processed):
    if any("original_prompt" in row for row in processed):
        return {"original": compare(original, [adaptive_row(row, False) for row in processed]),
                "enhanced": compare(original, [adaptive_row(row, True) for row in processed])}
    return {"processed": compare(original, processed)}


def compare(original, processed):
    """Match by all turns, regardless of row order. Only report counts."""
    before = Counter(map(conversation, original))
    after = Counter(map(conversation, processed))
    d.require(len(before) == len(original), "duplicate source conversation")
    overlap = before & after
    return dict(unchanged=sum(overlap.values()),
                unchanged_multi=sum(n for chat, n in overlap.items() if len(chat) > 2),
                missing_or_changed=sum((before - after).values()),
                extra_or_changed=sum((after - before).values()),
                duplicate_rows=sum(after.values()) - len(after))


def inspect(folder):
    records = v2.read(folder / "records.jsonl")
    path = folder / "conversations.jsonl"
    summary = json.loads((folder / "summary.json").read_text("utf8"))
    digest = d.digest(path.read_bytes())
    d.require(digest == summary["sha256"], "export checksum")
    owners = {d.encode(r["messages"]) for r in v2.read(curate.OWNER)}
    audit = v2.read(folder / "audit.jsonl")
    counts = verify(records, v2.read(path), audit, owners)
    d.require(Counter(a["decision"] for a in audit) == summary["decisions"], "decision totals")
    d.require(len(records) == summary["selected"] >= 1000, "local target")
    for row in records:
        curate.validate(row, set())
    return dict(local_candidates=len(records), attribution=counts, sha256=digest,
                turns_per_conversation=Counter(len(r["messages"]) // 2 for r in records),
                holdouts=check_holdouts.audit(folder), provider_eligibility="unverified")


if __name__ == "__main__":
    import argparse
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("folder", type=Path)
    parser.add_argument("--compare", type=Path, help="Local processed JSONL to compare")
    args = parser.parse_args()
    report = inspect(args.folder)
    if args.compare:
        report["comparison"] = audit_export(v2.read(args.folder / "conversations.jsonl"), v2.read(args.compare))
    print(json.dumps(report, indent=2))
    if args.compare and any(group["missing_or_changed"] or group["extra_or_changed"]
                            for group in report["comparison"].values()):
        sys.exit(1)
