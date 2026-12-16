"""CP7D delegated curation. Offline. Never writes to owner ledgers."""
import csv
import json
import re
from collections import Counter
from copy import deepcopy
from grounded import cases

import batch2 as b
from repair import d, v2
from dialogues import START, PLANS

ROOT = b.PRIVATE
SOURCE = ROOT/"cp7d-b7-working.jsonl"
OWNER = ROOT/"approved-da97212be3d989e7.jsonl"
# Synthetic worksheet values only, never a claim about actual local prices.
VALUES = dict(sum=(180,110),daily=(2400,3),increase=(4000,500),remaining=(1600,280),
              nights=(1250,3),rentals=(160,4),shortfall=(5200,4400),snacks=(35,4),
              wallet=(600,300),refund=(1200,750),**{"return":(420,360)},
              buffer=(2600,400),saving=(1850,1500),shared=(2160,4),deposit=(3200,800))
OPS = {k:op for k,_,op in v2.COSTS}


def money_exercise(row):
    m = row["messages"]
    f = row["family"]
    x,y = VALUES[f]
    op = OPS[f]
    answer = {"+": x+y,"−": x-y,"×": x*y,"÷": x//y}[op]
    label = m[0]["content"].split(" — ")[1].split(" (₹")[0]
    unit = "" if op in "×÷" else "₹"
    m[0]["content"] = f'{row["route"]} — {label} (₹{x}, {unit}{y}).'
    m[1]["content"] = f"{x} {op} {y} = ₹{answer}"


def trim_reminder(text,lang):
    for _,_,suffix in START[lang]+PLANS[lang]:
        pattern = re.sub(r"\{[a-z]\}","NUMBER",suffix)
        pattern = re.escape(pattern).replace("NUMBER",r"\d+")
        text = re.sub(" "+pattern+"$","",text)
    return text


def revise(original):
    row = deepcopy(original)
    f,lang = row["family"], row["language"]
    m = row["messages"]
    reasons = []
    if row["origin"].startswith("synthetic-cp7d-"):
        return row,reasons
    if f in VALUES:
        money_exercise(row)
        reasons.append("explicit worksheet values")
    if f=="rain" and row["route"]=="Meghalaya":
        city=re.search("Sohra|Shillong",m[0]["content"])[0]
        q,a={
            "en":(f"Heavy rain is forecast in Meghalaya. Is the road to {city} open today?",
                  "I can't check today's road conditions. Ask the local authorities about your specific route before leaving. Postpone the trip if it's closed."),
            "hi":(f"मेघालय में तेज़ बारिश की आशंका है। क्या आज {city} जाने का रास्ता खुला है?",
                  "मेरे पास अभी सड़क की ताज़ा जानकारी नहीं है। निकलने से पहले स्थानीय प्रशासन से अपने रास्ते की पुष्टि करें। रास्ता बंद हो तो सफ़र टाल दें।"),
            "hinglish":(f"Meghalaya mein heavy rain ka forecast hai. Aaj {city} ka raasta khula hai?",
                        "Live road status mere paas nahi hai. Nikalne se pehle local authorities se route check karo. Road band ho toh trip postpone karo.")
        }[lang]
        m[0]["content"],m[1]["content"]=q,a
        reasons.append("route rather than town opening")
    if f=="arrival":
        m[1]["content"]={
            "en":"Check travel times, any entry cutoffs and a return ride first. If the timing is tight, keep both stops for tomorrow in that order.",
            "hi":"पहले आने-जाने का समय और रास्ते की स्थिति पता कर लें। देर हो रही हो तो दोनों जगह अगले दिन इसी क्रम में जाएँ।",
            "hinglish":"Pehle travel time, entry restrictions aur return ride check kar lo. Late ho raha hai toh kal isi order mein dono jagah jaana."
        }[lang]
        reasons.append("check entire trip")
    if len(m)==4:
        if f=="dialog-closure" and lang in ("en","hinglish"):
            city=re.search("Sohra|Shillong",m[2]["content"])
            if city:
                place=city[0]
                m[2]["content"],m[3]["content"]=(
                    (f"A forward says the road to {place} is closed. Should I cancel the whole day?",
                     "Check the date and exact stretch with the local authorities. If it's closed, stay nearby and postpone that drive.")
                    if lang=="en" else
                    (f"Map pe {place} ka route open hai par hotel wale road band bol rahe hain. Kiski sunu?",
                     "Local authorities se us road ka current status poochho. Jab tak confirm nahi hota, drive postpone karo."))
                reasons.append("clarify road closure")
        if f not in ("dialog-quote","dialog-refund"):
            old = m[3]["content"]
            m[3]["content"] = trim_reminder(old,lang)
            if old!=m[3]["content"]:
                reasons.append("remove stock reminder")
        if f=="dialog-delay":
            for msg in m[2:]:
                msg["content"] = (msg["content"]
                    .replace("Our train is late.","We're running late.")
                    .replace("My train is late.","I'm running late.")
                    .replace("before the last entry","in time")
                    .replace("ट्रेन तीन घंटे देर से है।","निकलने में तीन घंटे की देरी हो गई।")
                    .replace("Train late hai yaar.","Nikalne mein late ho gaya yaar.")
                    .replace("Last entry aur return ka time","Wahan pahunchne aur lautne ka time"))
            reasons.append("avoid assumed train access and entry gates")
        if f=="dialog-rest" and lang=="hi":
            m[3]["content"]=m[3]["content"].split("। ")[0]+"। निकलने से पहले वहाँ जाने का समय जाँच लें और लौटकर आराम करें।"
            reasons.append("avoid repeating completed stop")
        if f=="dialog-quiet" and lang=="en":
            m[2]["content"]=re.sub(r"Is (.+) quieter than (.+) right now\?",r"Which is quieter right now, \1 or \2?",m[2]["content"])
            reasons.append("neutral comparison")
        if f=="dialog-stairs" and "stroller" in m[2]["content"]:
            place=m[2]["content"].split(" pe stroller")[0]
            m[2]["content"]=f"{place} ke liye stroller le jaana hai. Step-free route milega?"
            m[3]["content"]="Step-free access confirm nahi hai. Drop point se poore raaste ka surface, steps aur ramp local contact se check kar lo."
            reasons.append("avoid assuming a lift")
    if f=="context" and lang=="hi":
        m[1]["content"]=m[1]["content"].replace(" का राज्य या क्षेत्र "," ").replace(" है।"," में है।")
        reasons.append("natural region answer")
    if lang=="en":
        for msg in m:
            before=msg["content"]
            msg["content"]=re.sub(r"(caves|gardens|Falls) (is|matters|includes)\b",
                                  lambda match:match[1]+" "+{"is":"are","matters":"matter","includes":"include"}[match[2]],before)
            if before!=msg["content"]:
                reasons.append("plural agreement")
    if f=="tickets" and row["origin"]=="synthetic-v2":
        # Ask about a named tour, not reservations to enter a beach or neighbourhood.
        n = re.search(r"\d+",m[0]["content"])[0]
        city = row["route"]
        stop = next(s for s in v2.GUIDES[city][1] if s in m[0]["content"])
        q,a = {
            "en":(f"Can you check if tomorrow's guided walk around {stop} in {city} has {n} spots left?",
                  f"I can't check live availability. Ask the organiser to confirm {n} places for tomorrow and send the meeting point."),
            "hi":(f"{city} में कल {stop} के आसपास के पैदल टूर में {n} लोगों की जगह है?",
                  f"मैं अभी खाली सीटें नहीं देख सकता। आयोजक से पूछें कि कल {n} लोग साथ जा सकते हैं या नहीं और कहाँ मिलना होगा।"),
            "hinglish":(f"{city} mein kal {stop} ke paas wali guided walk pe {n} log aa sakte hain?",
                        f"Live availability nahi dikh rahi. Organiser se {n} spots aur meeting point confirm kar lo.")}[lang]
        m[0]["content"],m[1]["content"]=q,a
        reasons.append("distinguish tour from destination")
    if row["messages"]!=original["messages"]:
        row.update(origin="synthetic-cp7d-curated",parent=row.pop("id"))
        row["id"]=d.digest(d.encode(row).encode())[:20]
    return row,reasons


def validate(row,blocked):
    d.require(row["split"]=="train" and row["route"] in d.SPLITS["train"],"split")
    d.require(row["source"]==v2.GUIDES[row["route"]][2] and row["consent"]=="no-personal-data","source")
    d.require(row["id"]==d.digest(d.encode({k:v for k,v in row.items() if k!="id"}).encode())[:20],"hash")
    m=row["messages"]
    d.require(len(m) in (2,4,6) and [t["role"] for t in m]==["user","assistant"]*(len(m)//2),"roles")
    for turn in m:
        content=turn["content"]
        d.require(content.strip() and not re.search(r"@|\d{10}|[{}]|<\||https?://",content),"unsafe")
        if turn["role"]=="user":
            d.require(b.cp7c.signature(content) not in blocked,"holdout overlap")
        else:
            d.require(len(content.split())<=60,"length")
    if len(m)==4 and row["origin"]!="synthetic-grounded-v1":
        v2.check_dialog(row)
    if row["family"] in OPS and row["origin"]=="synthetic-cp8-reviewed":
        from cp8_edits import math_pair
        family=row["family"]
        d.require([t["content"] for t in m]==math_pair(row,OPS[family],VALUES[family]),"CP8 math")
    elif row["family"] in OPS:
        x,y=map(int,re.search(r"\(₹(\d+), ₹?(\d+)\)",m[0]["content"]).groups())
        op=OPS[row["family"]]
        total={"+":x+y,"−":x-y,"×":x*y,"÷":x/y}[op]
        d.require(total==int(total) and m[1]["content"]==f"{x} {op} {y} = ₹{int(total)}","math")
    if row["family"]=="time" and row["origin"]=="synthetic-v2":
        x,y=map(int,re.findall(r"\d+",m[0]["content"]))
        d.require(f"{x} − {y} = {x-y}" in m[1]["content"],"time")


def curate(pool,owners,blocked):
    selected,history=[],[]
    seen,patterns=set(),set()
    ordered=sorted(pool,key=lambda r:(d.encode(r["messages"]) not in owners,r["id"]))
    for original in ordered:
        owner=d.encode(original["messages"]) in owners
        row,reasons=(original,[]) if owner else revise(original)
        validate(row,blocked)
        k=tuple(d.norm(t["content"]) for t in row["messages"][::2])
        # Drop same-route slot swaps but keep different user constraints.
        pattern=(row["route"],b.pattern(row))
        if k in seen or pattern in patterns:
            d.require(not owner,"duplicate owner")
            result="hold"
            reasons.append("repeated prompt" if k in seen else "same route and masked conversation")
        else:
            result="owner" if owner else "assistant"
            selected.append(row)
            seen.add(k)
            patterns.add(pattern)
        history.append(dict(source_id=original["id"],id=row["id"],decision=result,
                            reuse="owner-cleared" if owner else "synthetic; no separate owner sign-off",
                            reviewer="Project owner" if owner else "Codex template and automated review",
                            basis="; ".join(reasons) or "source preserved",language=row["language"],
                            family=row["family"],source=row["source"]))
    d.require(len(owners)==sum(h["decision"]=="owner" for h in history),"missing owner rows")
    return selected,history


def challenge():
    path = d.LAB/"evaluations/cp7d-challenge.tsv"
    with path.open(encoding="utf8", newline="") as f:
        return list(csv.DictReader(f, delimiter="\t"))


def main():
    blocked=set()
    for split,h in v2.LOCK.items():
        path=d.OUT/(split+".jsonl")
        d.require(d.digest(path.read_bytes())==h,"holdout changed")
        blocked.update(b.cp7c.signature(r["prompt"]) for r in v2.read(path))
    blocked.update(b.cp7c.signature(r["prompt"]) for r in v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl"))
    blocked.update(b.cp7c.signature(r["prompt"]) for r in challenge())
    owners={d.encode(r["messages"]) for r in v2.read(OWNER)}
    pool=v2.read(SOURCE)
    additions=list(cases())
    rows,history=curate(pool+additions,owners,blocked)
    payload=[{"messages":r["messages"]} for r in rows]
    digest=d.digest(d.encode(payload).encode())
    folder=ROOT/("curation-"+digest[:12])
    folder.mkdir(exist_ok=True)
    b.save(folder/"conversations.jsonl",payload)
    b.save(folder/"records.jsonl",rows)
    b.save(folder/"audit.jsonl",history)
    report=dict(input_rows=len(pool),new_scenarios=len(additions),selected=len(rows),decisions=Counter(h["decision"] for h in history),
                revised=sum(r["origin"]=="synthetic-cp7d-curated" for r in rows),
                language=Counter(r["language"] for r in rows),masked_patterns=len(set(map(b.pattern,rows))),
                sha256=d.digest((folder/"conversations.jsonl").read_bytes()))
    (folder/"summary.json").write_text(json.dumps(report,indent=2),encoding="utf8")
    print(folder.name,report)


if __name__=="__main__":
    main()
