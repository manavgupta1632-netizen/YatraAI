"""Six existing scenarios edited for natural follow-ups. No uploads."""
import batch2 as b
from repair import d, v2, save

BOOK = b.PRIVATE/"batch3-v2-decisions.csv"


EDITS = {
    "5532ae6312f1b734597d": {
        3: "That leaves just ₹160 for parking and everything else today. I'd ask for the total including parking first. Keep the ₹300 for your ride home separate."},
    "eb25f79e0df94a8415db": {
        2: "Taj Mahal से लौटते वक्त फ़ोन की बैटरी खत्म हो गई तो होटल कैसे पहुँचूँगा?",
        3: "निकलने से पहले होटल का नाम, पता और पास की कोई पहचान कागज़ पर लिख लें। लौटते समय ऑटो वाले को दिखा सकेंगे। किराए के लिए थोड़ा नकद भी रख लें।"},
    "087a6e07259bc9c03f10": {
        3: "Jo dish pasand ho, uske liye poochho, “Isse bina doodh, dahi, paneer, cream, ghee ya butter ke bana sakte hain?” Jaise, agar dal-roti ka mann hai toh bolo, “Dal ka tadka tel mein aur roti bina butter ke bana denge?”"},
    "f46f83fbcdc9338ccf54": {
        0: "We've got two days in Darjeeling and prefer slow mornings. How should we split Tiger Hill and a tea garden visit?",
        1: "Try Tiger Hill on the first afternoon and the tea garden on the second. Check visiting hours for both before you book a ride.",
        2: "I get overwhelmed in queues. Is Tiger Hill quieter than the tea garden right now?",
        3: "I can't see the queues. Ask your host about the wait at Tiger Hill and call the tea garden before leaving. If both are busy, keep the afternoon free."},
    "2e51fd0d86044ac982d7": {
        3: "अभी कोई छोटा रास्ता न लें। स्थानीय प्रशासन से रास्ता खुलने की पुष्टि होने तक सोहरा जाने का प्लान टाल दें। चारों दोस्त एक ही जगह मिलने का समय तय कर लें।"},
    "705752fed1ee06a97220": {
        1: "Pehle dekho ki wapas aane mein kitna time lagega. Uske hisaab se ek stop pakka rakho, doosra time mile toh.",
        2: "Checkout 11 baje hai aur bags heavy hain. Udayagiri caves pe luggage counter milega?",
        3: "Wahan counter hai ya nahi, main confirm nahi kar sakta. Hotel se poochho ki checkout ke baad bags rakh lenge kya. Pickup ka time aisa rakho ki sunset se pehle laut sako."}
}


def build():
    base = {r["id"]:r for r in v2.read(b.a.DEST/"train.jsonl")}
    pilot = v2.read(b.a.DEST/"YatraLM-CP7D-pilot.jsonl")
    for parent,changes in EDITS.items():
        r = base[parent]
        d.require(all(p["messages"]!=r["messages"] for p in pilot),"pilot protected")
        turns = [changes.get(i,m["content"]) for i,m in enumerate(r["messages"])]
        yield v2.candidate(r["route"],r["language"],r["family"],turns,parent)


def main():
    rows = list(build())
    held = [r for split in v2.LOCK for r in v2.read(d.OUT/(split+".jsonl"))]
    held.extend(v2.read(d.LAB/"evaluations/cp4c-arm64.jsonl"))
    v2.check(rows,{d.norm(r["prompt"]) for r in held})
    d.require(len({r["route"] for r in rows})==6,"coverage")
    save(b.PRIVATE/"batch3-v2-candidates.jsonl",rows)
    print(b.review(rows,BOOK))
    lines = ["# YatraLM · Batch 3", "", "Six proposed replacements. Reply by number with edits. No parent or pilot rows will be overwritten.", ""]
    for i,r in enumerate(rows,1):
        lines.extend([f"## {i}. {r['route']} · {r['language']}",""])
        for m in r["messages"]:
            name = "Traveller" if m["role"]=="user" else "Yatri"
            lines.extend([f"**{name}**  {m['content']}",""])
    (b.PRIVATE/"batch3-v2-review.md").write_text("\n".join(lines),encoding="utf8")


if __name__=="__main__":
    main()
