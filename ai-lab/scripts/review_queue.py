"""Render a local review sheet. Decisions remain in private ledgers."""
import csv
from html import escape
from pathlib import Path

import batch2 as b
import batch3
from repair import d,v2
from collections import Counter


def meal_replacements(base, drafts):
    meals = [r for r in base if r["family"]=="dialog-meal" and r["id"] not in batch3.EDITS]
    replacements,previous = [],[]
    for row in drafts:
        parent = next(r for r in meals if r["language"]==row["language"] and r["route"]==row["route"])
        previous.append(parent)
        revised = dict(row,parent=parent["id"])
        del revised["id"]
        revised["id"] = d.digest(d.encode(revised).encode())[:20]
        replacements.append(revised)
    d.require(len({r["id"] for r in previous})==len(drafts),"duplicate meal parent")
    return meals,replacements,previous


def short_replacements(pool, protected, blocked):
    previous, revised = [], []
    seen = {b.cp7c.signature(m["content"]) for r in pool for m in r["messages"][::2]}
    seen.update(b.cp7c.signature(r["prompt"]) for r in blocked)
    for line in Path(__file__).with_name("batch7.txt").read_text(encoding="utf8").splitlines():
        lang,city,family,prompt,answer = line.split("|")
        parent = next(r for r in pool if r["language"]==lang and r["route"]==city
                      and r["family"]==family and len(r["messages"])==2
                      and r["id"] not in protected)
        sig = b.cp7c.signature(prompt)
        d.require(sig and sig not in seen,"repeated question")
        seen.add(sig)
        previous.append(parent)
        row = v2.candidate(city,lang,family,[prompt,answer],parent["id"])
        row["origin"]="synthetic-cp7d-b7"
        del row["id"]
        row["id"]=d.digest(d.encode(row).encode())[:20]
        revised.append(row)
    d.require(len({r["parent"] for r in revised})==30,"parent count")
    d.require(Counter(r["route"] for r in revised)==Counter({c:5 for c in d.SPLITS["train"]}),"city balance")
    d.require(Counter(r["language"] for r in revised)==Counter({l:10 for l in d.LANG}),"languages")
    v2.check(revised,{d.norm(r["prompt"]) for r in blocked})
    return revised,previous


def gather():
    base = v2.read(b.a.DEST/"train.jsonl")
    by_id = {r["id"]:r for r in base}
    old = v2.read(b.PRIVATE/"batch2-v2-candidates.jsonl")
    previous = v2.read(b.PRIVATE/"batch3-candidates.jsonl")
    second, third = list(b.build()),list(batch3.build())
    b.audit(second)
    fourth = list(b.build(4))
    b.audit(fourth,extra=second+third,per_language=4)
    d.require(Counter(r["route"] for r in fourth)==Counter({c:2 for c in d.SPLITS["train"]}),"routes")
    prior_fourth = v2.read(b.PRIVATE/"batch4-candidates.jsonl")
    d.require([r["family"] for r in prior_fourth]==[r["family"] for r in fourth],"batch 4 order")
    b.save(b.PRIVATE/"batch4-v2-candidates.jsonl",fourth)
    fifth = list(b.build(5))
    b.audit(fifth,extra=second+third+fourth,per_language=4)
    d.require(Counter(r["route"] for r in fifth)==Counter({c:2 for c in d.SPLITS["train"]}),"routes")
    d.require(len(old)==len(second),"batch 2 baseline")
    parents = {r["parent"] for r in third}
    d.require(len(parents)==6 and parents<=by_id.keys(),"replacement lineage")
    proposed = [r for r in base if r["id"] not in parents]+third
    meals,sixth,meal_originals = meal_replacements(base,list(b.build(6)))
    b.audit(sixth,extra=second+third+fourth+fifth,per_language=4)
    d.require(Counter(r["route"] for r in sixth)==Counter({c:2 for c in d.SPLITS["train"]}),"routes")
    reserved = {r["id"] for r in meals}
    d.require(not any(p["messages"]==r["messages"] for p in v2.read(b.a.DEST/"YatraLM-CP7D-pilot.jsonl")
                      for r in meals),"pilot protected")
    held = [r for name in v2.LOCK for r in v2.read(d.OUT/(name+".jsonl"))]
    held += v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl")
    v2.check(proposed,{d.norm(r["prompt"]) for r in held})
    full = [r for r in proposed if r["id"] not in reserved]+second+fourth+fifth+sixth
    def signature(r):
        return tuple(b.cp7c.signature(m["content"]) for m in r["messages"][::2])
    seen = {signature(r) for r in base if r["id"] not in parents}
    for r in third+second+fourth+fifth+sixth:
        sig = signature(r)
        if sig in seen:
            d.require(r in third and sig==signature(by_id[r["parent"]]),"new repeated pattern")
        seen.add(sig)
    print("Working pool:",len(full),"patterns:",len(set(map(b.pattern,full))))
    d.require([r["parent"] for r in previous]==[r["parent"] for r in third],"revision order")
    b.save(b.PRIVATE/"batch5-candidates.jsonl",fifth)
    b.save(b.PRIVATE/"batch6-candidates.jsonl",sixth)
    b.save(b.PRIVATE/"meal-review-hold.jsonl",[r for r in meals if r not in meal_originals])
    b.save(b.PRIVATE/"cp7d-b6-working.jsonl",full)
    with b.a.BOOK.open(encoding="utf-8-sig",newline="") as f:
        protected={r["id"] for r in csv.DictReader(f)}
    seventh,prior_seventh=short_replacements(full,protected,held)
    removed={r["id"] for r in prior_seventh}
    working=[r for r in full if r["id"] not in removed]+seventh
    d.require(len(working)==len(full),"replacement count")
    b.save(b.PRIVATE/"batch7-candidates.jsonl",seventh)
    b.save(b.PRIVATE/"cp7d-b7-working.jsonl",working)
    print("Batch 7 working pool:",len(working),"patterns:",len(set(map(b.pattern,working))))
    return [(2,second,old,b.BOOK),(3,third,previous,batch3.BOOK),
            (4,fourth,prior_fourth,b.PRIVATE/"batch4-v2-decisions.csv"),
            (5,fifth,fifth,b.PRIVATE/"batch5-decisions.csv"),
            (6,sixth,meal_originals,b.PRIVATE/"batch6-decisions.csv"),
            (7,seventh,prior_seventh,b.PRIVATE/"batch7-decisions.csv")]


def card(label,current,previous):
    if current.get("origin") in ("synthetic-cp7d-b6","synthetic-cp7d-b7"):
        d.require(current["parent"]==previous["id"],"wrong parent")
        original = "".join(f'<p>{escape(m["content"])}</p>' for m in previous["messages"])
        return card_turns(label,current,current).replace("</h2>",f"</h2><details><summary>Original scenario</summary>{original}</details>")
    return card_turns(label,current,previous)


def card_turns(label,current,previous):
    d.require(len(current["messages"])==len(previous["messages"]),"turn count")
    parts = [f'<article data-label="{label}"><h2>{label} · {escape(current["route"])}</h2>']
    for now,old in zip(current["messages"],previous["messages"]):
        who = "Yatri" if now["role"]=="assistant" else "Traveller"
        text = escape(now["content"])
        if now!=old:
            text = f'<mark>{text}</mark><details><summary>Previous wording</summary>{escape(old["content"])}</details>'
        parts.append(f'<div class="{who}"><b>{who}</b>{text}</div>')
    parts.append(f'<label>Decision <select aria-label="{label} decision"><option>Pending</option><option>Looks good</option><option>Revise</option><option>Reject</option></select></label><textarea aria-label="{label} feedback" placeholder="Suggested wording or comments"></textarea></article>')
    return "".join(parts)


def approved_export(groups):
    base = v2.read(b.a.DEST/"train.jsonl")
    by_id = {r["id"]:r for r in base}
    with b.a.BOOK.open(encoding="utf-8-sig",newline="") as f:
        pilot = [by_id[s["id"]] for s in csv.DictReader(f)]
    d.require(len(pilot)==6 and v2.reviews(pilot,b.a.BOOK)=={"approve":6},"pilot approvals")
    selected = pilot.copy()
    for _,rows,_,book in groups:
        b.review(rows,book)
        with book.open(encoding="utf-8-sig",newline="") as f:
            selected.extend(row for row,s in zip(rows,csv.DictReader(f),strict=True)
                            if s["decision"]=="approve")
    ids = {r["id"] for r in selected}
    working = {r["id"] for r in v2.read(b.PRIVATE/"cp7d-b7-working.jsonl")}
    d.require(len(ids)==len(selected) and ids<=working,"duplicate or replaced row")
    payload = [{"messages":r["messages"]} for r in selected]
    d.require(len({d.encode(r) for r in payload})==len(payload),"duplicate conversation")
    label = d.digest(d.encode(payload).encode())[:16]
    path = b.PRIVATE/f"approved-{label}.jsonl"
    b.save(path,payload)
    print(path.name,len(payload),Counter(r["language"] for r in selected))
    return selected


def render(groups,filename):
    cards,checked = [],[]
    for num,rows,old,book in groups:
        counts = b.review(rows,book)
        print(num,counts)
        with book.open(encoding="utf-8-sig",newline="") as f:
            for record,row,prior in zip(csv.DictReader(f),rows,old,strict=True):
                label = f'B{num}.{record["number"]}'
                if record["decision"]=="pending":
                    cards.append(card(label,row,prior))
                elif record["decision"]=="content_checked":
                    checked.append(label)
    page = Path(__file__).with_name("review_queue.html").read_text(encoding="utf8")
    page = page.replace("{{checked}}",", ".join(checked) or "None").replace("{{cards}}","".join(cards))
    (b.PRIVATE/filename).write_text(page,encoding="utf8")
    print(len(cards),"pending wording reviews")


def main():
    groups = gather()
    render(groups,"review-now.html")
    render([group for group in groups if group[0]==6],"review-meals.html")
    approved_export(groups)


if __name__=="__main__":
    main()
