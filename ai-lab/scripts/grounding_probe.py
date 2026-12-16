"""Desktop development probes only. Mirror the single-turn Kotlin prompt."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LOCAL = ROOT / "app/src/main/java/com/yatra/ai/local"
OUT = ROOT / ".gradle/grounding"
HINTS = {
    0: "Give two short day plans. Suggest a vegetarian meal choice. No restaurant names, prices or cost breakdown. Treat the budget as a limit, not a guarantee.",
    1: "केवल हिंदी में एक छोटा उत्तर दें। सुबह और दोपहर का सुझाव दें।",
    2: "Reply in Roman Hindi. Give the waterfall name and nearby town only.",
    4: "सिर्फ़ हिंदी में एक वाक्य लिखें। झरने का नाम Nohkalikai Falls ही रखें।",
}


def generate():
    OUT.mkdir(exist_ok=True)
    fixture = ROOT / "ai-lab/evaluations/cp7-2b-arm64.jsonl"
    questions = {r["case"]: r["prompt"] for r in map(json.loads, fixture.read_text("utf8").splitlines())}
    engine = (LOCAL / "LocalEngine.kt").read_text("utf8")
    guide = (LOCAL / "Guide.kt").read_text("utf8")
    for i, city in zip((0, 1, 2, 4), ("Puri", "Jaipur", "Meghalaya", "Meghalaya")):
        block = guide.split(f'DestinationGuide("{city} ', 1)[1].split("https:", 1)[0]
        names, region, *stops, advice = re.findall('"([^"]+)"', '"' + city + ' ' + block)
        prefix = "".join(re.findall(r'append\("([^"]+)"\)', engine.split("return buildString {", 1)[1])[:2])
        notes = f"{names}: In {region}. {', '.join(stops)}. {advice}\n"
        if i in (1, 2, 4):
            notes += re.search(r'append\("((?:जयपुर में|Sohra is a town)[^"]+)"', engine.split(f'"{city}" ->', 1)[1])[1]
        for mode, hint in (("base", ""), ("hint", HINTS[i] + "\n")):
            prompt = (prefix + notes).replace("\\n", "\n") + hint + "<|im_end|>\n"
            prompt += f"<|im_start|>user\n{questions[i]}<|im_end|>\n<|im_start|>assistant\n<think>\n\n</think>\n\n"
            (OUT / f"{i}-{mode}.txt").write_bytes(prompt.encode())


if __name__ == "__main__":
    generate()
