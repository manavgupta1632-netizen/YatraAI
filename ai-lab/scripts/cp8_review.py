"""Compare Adaptive Data responses with their source. Never promote a rewrite."""
import argparse
import json
import re
from statistics import median
from collections import Counter
from pathlib import Path

from cp8_preflight import adaptive_row, conversation, d, inspect, v2


def numbers(text):
    return Counter(re.findall(r"\d+(?:\.\d+)?", re.sub(r"(?<=\d),(?=\d)", "", text)))


def amounts(text):
    return {value.replace(",", "") for value in
            re.findall(r"₹\s*([0-9]+(?:,[0-9]+)*(?:\.[0-9]+)?)", text)}


def flags(source, updated):
    before, after = source[-1], updated[-1]
    out = []
    if source[:-1] != updated[:-1]:
        out.append("history_changed")
    if numbers(before) != numbers(after):
        out.append("numbers_changed")
    if numbers(after) - numbers(" ".join(source)):
        out.append("new_number")
    if amounts(after) - amounts(" ".join(source)):
        out.append("new_rupee_amount")
    if "search results" in after.lower() and "search results" not in before.lower():
        out.append("search_reference")
    if ("₹" in before) != ("₹" in after):
        out.append("currency_changed")
    if bool(re.search("[ऀ-ॿ]", before)) != bool(re.search("[ऀ-ॿ]", after)):
        out.append("script_changed")
    if len(after.split()) > 60:
        out.append("long")
    if re.search(r"https?://|<\||@|\d{10}", after):
        out.append("contact_or_control")
    return out


def review(records, processed, owners):
    by_chat = {conversation({"messages": r["messages"]}): r for r in records}
    d.require(len(by_chat) == len(records), "duplicate input")
    results = []
    for row in processed:
        source = conversation(adaptive_row(row, False))
        record = by_chat.pop(source, None)
        d.require(record is not None, "unknown or repeated original")
        updated = conversation(adaptive_row(row, True))
        changed = source != updated
        results.append(dict(id=record["id"], language=record["language"], family=record["family"],
                            owner=record["id"] in owners, changed=changed,
                            flags=flags(source, updated) if changed else []))
    counts = Counter(flag for result in results for flag in result["flags"])
    full = [row.get("checklist_total_score") == row.get("checklist_max_score")
            and (row.get("checklist_max_score") or 0) > 0 for row in processed]
    summary = dict(input_rows=len(records), matched=len(results), missing=len(by_chat),
                   median_words={k: median(len(r[k].split()) for r in processed) if processed else None
                                 for k in ("original_completion", "enhanced_completion")},
                   full_score=sum(full),
                   full_score_new_amount=sum(ok and "new_rupee_amount" in result["flags"]
                                             for ok, result in zip(full, results)),
                   matched_multi=sum(len(r["messages"]) > 2 for r in records if
                                     conversation({"messages": r["messages"]}) not in by_chat),
                   changed=sum(r["changed"] for r in results),
                   owner_changed=sum(r["owner"] and r["changed"] for r in results),
                   flagged=sum(bool(r["flags"]) for r in results), flags=counts,
                   missing_ids=sorted(r["id"] for r in by_chat.values()))
    return summary, results


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("export", type=Path)
    args = parser.parse_args()
    root = d.LAB / "private"
    receipt = json.loads((root / "cp8-adaptive.json").read_text("utf8"))
    folder = (root / receipt["source"]).parent
    checks = inspect(folder)
    d.require(checks["sha256"] == receipt["sha256"], "different source upload")
    owners = {a["id"] for a in v2.read(folder / "audit.jsonl") if a["decision"] == "owner"}
    summary, results = review(v2.read(folder / "records.jsonl"), v2.read(args.export), owners)
    summary["export_sha256"] = d.digest(args.export.read_bytes())
    report = root / ("cp8-review-" + summary["export_sha256"][:12] + ".json")
    report.write_text(json.dumps(dict(summary=summary, rows=results), indent=2), encoding="utf8")
    print(report.name, {k: v for k, v in summary.items() if k != "missing_ids"})
    if summary["missing"] or summary["changed"]:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
