"""Materialize only the verified training rows, preserving prior turns."""
import json
import sys
from collections import Counter
from pathlib import Path
from cp8_preflight import compare, inspect, d, v2, curate

folder = d.LAB / "private/cp8-candidate-ad24b5a8085d"
expected = "6505d6866b38dd7c651dbf13bb081c51d3e49e38460ce654daca11d52c028814"


def prepare():
    d.require(inspect(folder)["sha256"] == expected, "source changed")
    chats = v2.read(folder / "conversations.jsonl")
    rows = [dict(prompt=r["messages"][:-1], completion=r["messages"][-1]["content"]) for r in chats]
    path = folder / "YatraLM-CP8-chat-v2.jsonl"
    # Nested JSONL arrays were flattened into invalid text by raw ingestion.
    curate.b.save(path, [dict(prompt=json.dumps(r["prompt"], ensure_ascii=False),
                              completion=r["completion"]) for r in rows])
    stats = compare(chats, [dict(prompt=json.loads(r["prompt"]), completion=r["completion"])
                            for r in v2.read(path)])
    d.require(stats["unchanged"] == 1104 and stats["unchanged_multi"] == 739, "lost context")
    return path


if __name__ == "__main__":
    path = prepare()
    print(path.name, path.stat().st_size, d.digest(path.read_bytes()))
    if len(sys.argv) == 2:
        def pair(row, prefix):
            return json.dumps([json.loads(row[prefix+"prompt"]), row[prefix+"completion"]], sort_keys=True)
        source = Counter(pair(r, "") for r in v2.read(path))
        result = Counter(pair(r, "original_") for r in v2.read(Path(sys.argv[1])))
        d.require(source == result, "processed conversations differ")
        print("Verified", sum(result.values()), "complete conversations")
