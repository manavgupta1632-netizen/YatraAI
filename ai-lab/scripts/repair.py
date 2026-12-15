"""CP7C versioned repairs and CP7D local, approval-filtered pilot preparation."""
import csv
import re
from copy import deepcopy
import cp7c
import dataset as d
import v2

DEST = d.OUT.parent/"v2.2"
BOOK = d.LAB/"private/cp7c-v2.2-reviews.csv"


def fix(original):
    issues = cp7c.flags(original)
    if not issues:
        return original
    row = deepcopy(original)
    messages = row["messages"]
    q,a = messages[-2]["content"],messages[-1]["content"]
    lang = row["language"]
    family = row["family"]
    city = re.search("Shillong|Sohra",q)
    if "check stroller context" in issues:
        place = q.split(" pe stroller")[0]
        if city:
            place += " ke hotel"
        q = f"Ek dost crutches use karta hai. {place} ke paas short drop-off kaise confirm karein?"
        a = f"{place} ke liye driver se legal drop point aur wahan se walking distance poochho. Steps aur seating local contact se verify karo. "+a.split("rakho. ")[-1]
    elif family=="dialog-delay":
        trip = q.split("I wanted ")[1].split(", but")[0]
        first,second = trip.split(" and ")
        q = f"My train is late. I planned to visit {trip}. How do I prioritise {second}?"
        a = f"Skip {first} today. Check the onward journey to {second} and the return time. If the trip is too tight, postpone it. "+a.split("tomorrow. ")[-1]
    elif family=="dialog-stairs" and not city:
        place = q.split("Someone said ")[1].split(" is accessible")[0]
        q = f"I use a wheelchair. Can I rely on step-free access at {place}?"
    else:
        c = city.group()
        if family=="tickets":
            n = re.search(r"\d+",q)[0]
            q,a = {
                "en":(f"Can I reserve {n} seats on a guided tour departing from {c} tomorrow?",f"I can't check live seats or book the tour. Ask the organiser about {n} seats, the meeting point and cancellation terms."),
                "hi":(f"कल {c} से निकलने वाले गाइडेड टूर में {n} सीटें मिलेंगी?",f"मेरे पास ताज़ा उपलब्धता नहीं है। संचालक से {n} सीटों, मिलने की जगह और रद्द करने की शर्तों की पुष्टि करें।"),
                "hinglish":(f"Kal {c} se guided tour start hota hai. {n} seats milengi?",f"Live availability nahi dikh rahi. Organiser se {n} seats, pickup aur cancellation terms confirm karo.")}[lang]
        elif family=="access":
            q,a = {
                "en":(f"How can I check wheelchair access at a hotel in {c} before paying?","Ask the hotel for photos of the step-free route from drop-off to room. Check door widths, lift dimensions and bathroom access."),
                "hi":(f"{c} के होटल में व्हीलचेयर से कमरे तक पहुँच कैसे जाँचूँ?","होटल से गाड़ी उतरने की जगह से कमरे तक का वीडियो माँगें। दरवाज़े की चौड़ाई, लिफ्ट और शौचालय की सुविधा जाँचें।"),
                "hinglish":(f"{c} ke hotel mein wheelchair ke saath room tak kaise pahunchu?","Hotel se drop point se room tak ka video maango. Steps, lift size, door width aur bathroom access check karo.")}[lang]
        elif family=="dialog-work":
            q = f"Checkout 11 baje hai. {c} ke hotel mein bags shaam tak chhod sakta hoon?"
            a = "Hotel reception se storage fee, receipt aur latest pickup time confirm karo. "+a[a.index("Valuables"):]
        elif lang=="en":
            q = f"I use a wheelchair. Is a ground-floor room at my hotel in {c} enough?"
            a = "A ground-floor room may still have entrance steps. Confirm the drop-off route, doorway width and accessible bathroom with the hotel. "+a.split("transport. ")[-1]
        elif lang=="hi":
            q = f"घुटनों में दर्द है। {c} के होटल में सीढ़ियों से बचने के लिए क्या पूछूँ?"
            a = "होटल से प्रवेश तक की दूरी, बिना सीढ़ियों वाले कमरे और चालू लिफ्ट की पुष्टि करें। "+a.split("लें। ")[-1]
        else:
            q = f"{c} ke hotel mein bags heavy honge. Lift working hai kaise pata chalega?"
            a = "Reception ko call karke lift ka status aur ground-floor room ka option poochho. "+a.split("rakho. ")[-1]
    messages[-2]["content"],messages[-1]["content"] = q,a
    row.update(parent=original["id"],origin="synthetic-v2.2")
    del row["id"]
    row["id"] = d.digest(d.encode(row).encode())[:20]
    return row


def save(path,rows):
    data = "".join(d.encode(r)+"\n" for r in rows).encode()
    if path.exists():
        d.require(path.read_bytes()==data,"Snapshot changed. Version separately.")
    else:
        path.write_bytes(data)


def pilot(rows,decisions):
    selected = []
    for lang in d.LANG:
        candidates = [r for r in rows if r["language"]==lang and decisions.get(r["id"])=="approve"]
        candidates.sort(key=lambda r:(r["origin"]!="synthetic-v2.2",r["id"]))
        families = set()
        for r in candidates:
            if r["family"] not in families:
                selected.append({"messages":r["messages"]})
                families.add(r["family"])
            if len(families)==10:
                break
    return selected


def main():
    cp7c.audit()
    old = v2.read(v2.DEST/"train.jsonl")
    rows = list(map(fix,old))
    changed = [r for r,o in zip(rows,old) if r!=o]
    d.require(len(changed)==41 and not any(map(cp7c.flags,rows)),"repair coverage")
    held = [r for name in v2.LOCK for r in v2.read(d.OUT/(name+".jsonl"))]
    held += v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl")
    stats = v2.check(rows,{d.norm(r["prompt"]) for r in held})
    blocked = {cp7c.signature(r["prompt"]) for r in held}
    d.require(all(cp7c.signature(m["content"]) not in blocked for r in rows for m in r["messages"][::2]),"masked overlap")
    DEST.mkdir(exist_ok=True)
    save(DEST/"train.jsonl",rows)
    with (DEST/"corrections.csv").open("w",encoding="utf-8-sig",newline="") as f:
        writer = csv.DictWriter(f,["previous_id"]+v2.FIELDS)
        writer.writeheader()
        writer.writerows(dict(previous_id=r["parent"],**v2.sheet(r)) for r in changed)
    decisions = {}
    for part,path in ((changed,BOOK), (old,v2.BOOK)):
        v2.reviews(part,path)
        with path.open(encoding="utf-8-sig",newline="") as f:
            decisions.update({r["id"]:r["decision"] for r in csv.DictReader(f)})
    batch = pilot(rows,decisions)
    if batch:
        label = d.digest(d.encode(batch).encode())[:16]
        save(d.LAB/f"private/pilot-{label}.jsonl",batch)
    print(dict(stats,corrected=len(changed),pilot=len(batch)))
    return rows,decisions


if __name__=="__main__":
    main()
