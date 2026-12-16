"""Local CP7 builder and audit. Python 3.11 standard library only."""
import argparse
import csv
import hashlib
import json
from pathlib import Path
import re
import unicodedata

from examples import TRAIN, COSTS, VALIDATION, VAL_KEYS, EVALUATION

LAB = Path(__file__).resolve().parents[1]
OUT = LAB / "datasets" / "v1"
GUIDE = LAB.parent / "app/src/main/java/com/yatra/ai/local/Guide.kt"
LANG = ("en", "hi", "hinglish")
SPLITS = {
    "train": ["Puri", "Jaipur", "Darjeeling", "Meghalaya", "Bhubaneswar", "Agra"],
    "validation": ["Amritsar", "Varanasi"],
    "evaluation": ["Mysuru", "Udaipur"],
}
TARGET = {"train": 1000, "validation": 60, "evaluation": 150}


def digest(data):
    return hashlib.sha256(data).hexdigest()


def encode(obj):
    return json.dumps(obj, ensure_ascii=False, sort_keys=True, separators=(",", ":"))


def norm(text):
    value = unicodedata.normalize("NFKC", text).casefold()
    return "".join(c for c in value if unicodedata.category(c)[0] in "LNM")


def guides():
    pattern = r'DestinationGuide\("([^"]+)", "([^"]+)", listOf\(([^)]+)\),\s*"[^"]+",\s*"(https://[^"]+)"(?=[,)])'
    result = {}
    for aliases, region, places, url in re.findall(pattern, GUIDE.read_text(encoding="utf8")):
        result[aliases.split()[0]] = (region, re.findall('"([^"]+)"', places), url)
    return result


def cost_pair(task, labels, op, index, lang, city, stop):
    x = 1800 + 120 * index
    y = 2 + index % 4 if op in "×÷" else 110 + 15 * index
    if op == "÷":
        x = (400 + index * 10) * y
    result = {"+": x+y, "−": x-y, "×": x*y, "÷": x//y}[op]
    second = str(y) if op in "×÷" else f"₹{y}"
    prefix = [f"My {city} worksheet for {stop}", f"{city} में {stop} के लिए मेरा हिसाब",
              f"{city} mein {stop} ka mera budget"][lang]
    label = labels.split("|")[lang]
    prompt = f"{prefix} — {label} (₹{x}, {second})."
    return prompt, f"{x} {op} {y} = ₹{result}", [x, op, y, result]


def generate():
    guide = guides()
    for split, cities in SPLITS.items():
        for i, city in enumerate(cities):
            region, stops, url = guide[city]
            for direction in range(2):
                a, b = stops[direction], stops[1-direction]
                for lang, code in enumerate(LANG):
                    def row(task, question, answer, arithmetic=None):
                        data = dict(split=split, language=code, route=city, source=url,
                                    family=task, group=f"{city}-{task}-{direction}",
                                    origin="synthetic-v1", consent="no-personal-data",
                                    review="pending", prompt=question, arithmetic=arithmetic)
                        data["answer" if split == "train" else "rubric"] = answer
                        data["id"] = digest(encode(data).encode())[:20]
                        return data

                    j = 2*i + direction
                    x, y = 2400 + 400*j, 300 + 25*j
                    values = dict(c=city, a=a, b=b, region=region, n=j+2, x=x, y=y,
                                  half=x//2, spend=x*3//4, left=x-2*y-100,
                                  minutes=75+5*j, usable=55+5*j,
                                  first=a if i % 2 else b, rank="A,B" if i % 2 else "B,A")
                    if split == "train":
                        for task, prompt, answer in TRAIN:
                            yield row(task, prompt.split("|")[lang].format(**values),
                                      answer.split("|")[lang].format(**values))
                        for k, (task, labels, op) in enumerate(COSTS):
                            yield row(task, *cost_pair(task, labels, op, j+12*k, lang, city, a))
                    else:
                        tasks = zip(VALIDATION, VAL_KEYS, strict=True) if split == "validation" else EVALUATION
                        for k, (prompt, key) in enumerate(tasks):
                            yield row(f"{split}-{k+1}", prompt.split("|")[lang].format(**values),
                                      key.format(**values))


def require(condition, message):
    if not condition:
        raise ValueError(message)


def audit(rows):
    known = guides()
    seen, owners = set(), {}
    prior = {norm(json.loads(line)["prompt"]) for line in
             (LAB / "evaluations/cp4c-arm64.jsonl").read_text(encoding="utf-8-sig").splitlines()}
    counts = {s: dict.fromkeys(LANG, 0) for s in SPLITS}
    for r in rows:
        key, split, city = r["id"], r["split"], r["route"]
        require(city in SPLITS[split] and r["source"] == known[city][2], f"source mismatch {key}")
        for col in ("route", "family", "group", "source"):
            require(owners.setdefault((col, r[col]), split) == split, f"split leakage {key}")
        p = norm(r["prompt"])
        require(p and p not in seen and p not in prior, f"duplicate {key} {r['prompt']}")
        seen.add(p)
        target = "answer" if split == "train" else "rubric"
        require(r[target].strip() and (("answer" in r) != ("rubric" in r)), f"target {key}")
        require(r["origin"] == "synthetic-v1" and r["consent"] == "no-personal-data" and
                r["review"] == "pending", f"provenance {key}")
        require(not re.search(r"@|\d{10}|<\||\{|\}|https?://", r["prompt"] + r[target]), f"unsafe {key}")
        if r["arithmetic"]:
            x, op, y, total = r["arithmetic"]
            expected = {"+": x+y, "−": x-y, "×": x*y, "÷": x/y}[op]
            require(total == expected and r[target] == f"{x} {op} {y} = ₹{total}", f"math {key}")
        require(key == digest(encode({k:v for k,v in r.items() if k != "id"}).encode())[:20],
                f"content changed {key}")
        counts[split][r["language"]] += 1
    for split, languages in counts.items():
        require(sum(languages.values()) >= TARGET[split] and min(languages.values()) > 0, split)
    return counts


def build():
    rows = list(generate())
    audit(rows)
    OUT.mkdir(parents=True, exist_ok=True)
    for split in SPLITS:
        path = OUT / f"{split}.jsonl"
        payload = "".join(encode(r)+"\n" for r in rows if r["split"] == split).encode()
        require(not path.exists() or path.read_bytes() == payload, f"Use a new version for changes to {path}")
        path.write_bytes(payload)


def report():
    rows, hashes = [], {}
    for split in SPLITS:
        raw = (OUT / f"{split}.jsonl").read_bytes()
        part = [json.loads(line) for line in raw.splitlines()]
        require(all(r["split"] == split for r in part), split)
        rows.extend(part)
        hashes[split] = digest(raw)
    require(hashes["evaluation"] == "31c59bb5907998a9f7b2fc9ed0df53a6c320eb15cb63be9e2b6de7ce930f2762",
            "Evaluation snapshot changed. Restore v1 or version the new set.")
    counts = audit(rows)
    reviews = LAB / "private/cp7-reviews.csv"
    fields = ["id","split","route","language","family","prompt","answer","rubric","source"]
    if not reviews.exists():
        reviews.parent.mkdir(exist_ok=True)
        with reviews.open("x", encoding="utf-8-sig", newline="") as f:
            writer = csv.DictWriter(f, fields + ["decision","reviewer","rights","notes"], extrasaction="ignore")
            writer.writeheader()
            writer.writerows(dict(r, decision="pending") for r in rows)
    approved = dict.fromkeys(SPLITS, 0)
    by_id = {r["id"]:r for r in rows}
    decisions = set()
    if reviews.exists():
        with reviews.open(encoding="utf-8-sig", newline="") as f:
            for review in csv.DictReader(f):
                key = review["id"]
                require(key in by_id and key not in decisions, f"unknown or repeated review {key}")
                decisions.add(key)
                require(all(review[k] == by_id[key].get(k, "") for k in fields), f"edited example {key}")
                require(review["decision"] in ("approve", "reject", "pending"), key)
                if review["decision"] == "approve":
                    require(review["reviewer"].strip() and review["rights"] == "cleared", key)
                    approved[by_id[key]["split"]] += 1
    summary = dict(counts=counts, approved=approved, sha256=hashes, guide_sha256=digest(GUIDE.read_bytes()),
                   unique_prompts=len(rows), arithmetic_rows=sum(bool(r["arithmetic"]) for r in rows),
                   distinct_train_answers=len({norm(r["answer"]) for r in rows if "answer" in r}),
                   families={s:len({r["family"] for r in rows if r["split"] == s}) for s in SPLITS})
    print(json.dumps(summary, indent=2))
    (OUT / "audit.json").write_text(json.dumps(summary, indent=2)+"\n", encoding="utf8")
    sample = OUT / "review-sample.csv"
    with sample.open("w", encoding="utf-8-sig", newline="") as f:
        writer = csv.DictWriter(f, fields, extrasaction="ignore")
        writer.writeheader()
        for split in SPLITS:
            for language in LANG:
                subset = [r for r in rows if r["split"] == split and r["language"] == language]
                writer.writerows(sorted(subset, key=lambda r:r["id"])[:4])


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--build", action="store_true")
    if parser.parse_args().build:
        build()
    report()
