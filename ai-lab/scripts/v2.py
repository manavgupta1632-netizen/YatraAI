"""Build local CP7B pool. Never calls a provider or edits v1."""
import csv
import json
import re
from collections import Counter
from examples import COSTS
from dataset import LAB, OUT, LANG, SPLITS, digest, encode, guides, norm, require, audit
from dialogues import START, CASES, PLANS

DEST = OUT.parent / "v2.1"
BOOK = LAB / "private/cp7b-v2.1-reviews.csv"
FIELDS = ["id","language","route","family","user","assistant","followup","reply","source"]
LOCK = {"validation":"0f98d3a79ebd8af05f44ebeee3922620264cebbc72895d68580d553a16f6b798",
        "evaluation":"31c59bb5907998a9f7b2fc9ed0df53a6c320eb15cb63be9e2b6de7ce930f2762"}


def read(path):
    return [json.loads(line) for line in path.read_text(encoding="utf-8-sig").splitlines()]


def candidate(city, lang, family, turns, parent=None):
    messages = [dict(role=["user","assistant"][i%2],content=t) for i,t in enumerate(turns)]
    item = dict(messages=messages,language=lang,route=city,family=family,split="train",
                origin="synthetic-v2",parent=parent,consent="no-personal-data",
                group=f"{city}-{family}",source=GUIDES[city][2],review="pending")
    return dict(item,id=digest(encode(item).encode())[:20])


GUIDES = guides()


def pool(old):
    for r in old:
        if r["split"] != "train" or r["family"] in {"rank","order","remove"}:
            continue
        if r["arithmetic"] and (r["route"] != SPLITS["train"][list(MATH).index(r["family"])%6]
                                or not r["group"].endswith("-0")):
            continue
        yield candidate(r["route"],r["language"],r["family"],[r["prompt"],r["answer"]],r["id"])
    for i,c in enumerate(SPLITS["train"]):
        stops = GUIDES[c][1]
        for lang in LANG:
            for k,(family,u,a) in enumerate(CASES[lang]):
                for j,(first,answer,reminder) in enumerate(START[lang]):
                    if family not in ("quote","refund","rest","network") and (j+k+i)%4 != 0:
                        first,answer,reminder = PLANS[lang][j]
                    x = 3000 + 200*i + 100*k + 50*j
                    y = 250 + 25*((i+k)%7)
                    z = [x-y,x-4*y,x-y,x//2][j]
                    r = 140+20*i+10*j
                    params = dict(c=c,a=stops[(j+k)%len(stops)],b=stops[(j+k+1)%len(stops)],
                                  x=x,y=y,z=z,m=4*y,q=z-r,r=r,twice=2*r)
                    last = a if family=="refund" or (family=="quote" and j==2) else a+" "+reminder
                    yield candidate(c,lang,"dialog-"+family,
                                    [t.format(**params) for t in (first,answer,u,last)])


MATH = [task for task,_,_ in COSTS]


def check_dialog(row):
    turns = row["messages"]
    money = lambda i: [int(v) for v in re.findall(r"₹(\d+)",turns[i]["content"])]
    start = sorted(money(0),reverse=True)
    if not start:
        require(not any(money(i) for i in range(1,4)), "unexpected price")
        return
    total = start[0]
    if len(start)==1:
        balance = total//2
    else:
        group = re.search("Four|चार|4 college",turns[0]["content"],re.I)
        balance = total-start[1]*(4 if group else 1)
    require(balance in money(1), "balance")
    if money(2):
        left = balance-money(2)[0]
        require(left >= 0 and money(3)[0]==left,"quote")
        if row["family"]=="dialog-refund":
            require(money(3)[1]==left+money(2)[1],"refund")


def check(rows,blocked):
    ids,seen,answers,shapes,followups = set(),set(),set(),set(),set()
    for row in rows:
        require(row["route"] in SPLITS["train"] and row["source"]==GUIDES[row["route"]][2],"source")
        t = row["messages"]
        require(len(t) in (2,4) and [m["role"] for m in t]==["user","assistant"]*(len(t)//2),"roles")
        for m in t:
            require(m["content"].strip() and not re.search(r"@|\d{10}|[{}]|<\||https?://",m["content"]),"unsafe")
        prompts = tuple(norm(m["content"]) for m in t[::2])
        require(not blocked.intersection(prompts),"held-out")
        require(prompts not in seen and row["id"] not in ids,"duplicate")
        seen.add(prompts)
        ids.add(row["id"])
        answers.add(norm(t[-1]["content"]))
        if len(t)==4:
            check_dialog(row)
            followups.add(prompts[1])
            shapes.add(tuple(re.sub(r"\d+","#",p) for p in prompts))
    return dict(rows=len(rows),languages=dict(Counter(r["language"] for r in rows)),
                dialogues=sum(len(r["messages"])==4 for r in rows),
                nonbudget_dialogues=sum(len(r["messages"])==4 and "₹" not in encode(r["messages"]) for r in rows),
                standalone_math=sum(r["family"] in MATH for r in rows),
                distinct_final_answers=len(answers),distinct_followups=len(followups),
                numeric_masked_dialogues=len(shapes))


def sheet(row):
    values = [m["content"] for m in row["messages"]]+["",""]
    return dict(zip(FIELDS,[row[k] for k in FIELDS[:4]]+values[:4]+[row["source"]]))


def reviews(rows,path):
    expected = {r["id"]:sheet(r) for r in rows}
    if not path.exists():
        with path.open("x",encoding="utf-8-sig",newline="") as f:
            w = csv.DictWriter(f,FIELDS+["decision","reviewer","rights","notes"])
            w.writeheader()
            w.writerows(dict(s,decision="pending") for s in expected.values())
    counts = Counter()
    with path.open(encoding="utf-8-sig",newline="") as f:
        for s in csv.DictReader(f):
            require(expected.pop(s["id"],None)=={k:s[k] for k in FIELDS},"review mismatch")
            require(s["decision"] in ("pending","reject","approve"),"decision")
            if s["decision"]=="approve":
                require(s["rights"]=="cleared" and s["reviewer"].strip(),"review")
            counts[s["decision"]]+=1
    require(not expected,"missing reviews")
    return dict(counts)


def main():
    for name,h in LOCK.items():
        require(digest((OUT/(name+".jsonl")).read_bytes())==h,"holdout changed")
    old = [r for split in SPLITS for r in read(OUT/(split+".jsonl"))]
    audit(old)
    blocked = {norm(r["prompt"]) for r in old if r["split"]!="train"}
    blocked.update(norm(r["prompt"]) for r in read(LAB/"evaluations/cp4c-arm64.jsonl"))
    with (LAB/"private/cp7-reviews.csv").open(encoding="utf-8-sig",newline="") as f:
        rejected = {r["id"] for r in csv.DictReader(f) if r["decision"]=="reject"}
    rows = [r for r in pool(old) if r["parent"] not in rejected]
    stats = check(rows,blocked)
    DEST.mkdir(exist_ok=True)
    path = DEST/"train.jsonl"
    data = "".join(encode(r)+"\n" for r in rows).encode()
    require(not path.exists() or path.read_bytes()==data,"Changed pool. Create a new version.")
    if not path.exists():
        path.write_bytes(data)
    stats.update(sha256=digest(data),reviews=reviews(rows,BOOK))
    with (DEST/"sample.csv").open("w",encoding="utf-8-sig",newline="") as f:
        w = csv.DictWriter(f,FIELDS)
        w.writeheader()
        for i,lang in enumerate(LANG):
            for k,(family,*_) in enumerate(CASES[lang]):
                group = [r for r in rows if r["language"]==lang and r["family"]=="dialog-"+family]
                w.writerow(sheet(group[(7*k+i)%len(group)]))
    report = json.dumps(stats,indent=2)
    (DEST/"audit.json").write_text(report,encoding="utf8")
    print(report)


if __name__=="__main__":
    main()
