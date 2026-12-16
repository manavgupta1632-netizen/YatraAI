import re
import unittest
from collections import Counter
from refine_cp8 import ROOT, curate, revise, v2


class RefineTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        folder = ROOT / "curation-a5d44d2c1a96"
        cls.records = v2.read(folder / "records.jsonl")
        cls.log = {a["id"]: a["decision"] for a in v2.read(folder / "audit.jsonl")
                   if a["decision"] != "hold"}

    def test_preservation(self):
        counts = Counter()
        for r in self.records:
            decision = self.log[r["id"]]
            new = revise(r, decision)
            if decision == "owner" or len(r["messages"]) > 2:
                self.assertEqual(new, r)
            if new != r:
                self.assertEqual(new["parent"], r["id"])
                counts[r["language"]] += 1
                curate.validate(new, set())
        self.assertEqual(counts, dict(en=37, hi=37, hinglish=37))

    def test_amounts_and_stops(self):
        for r in self.records:
            new = revise(r, self.log[r["id"]])
            if new == r:
                continue
            q, a = [m["content"] for m in new["messages"]]
            if r["family"] in curate.OPS:
                x, y, z = re.findall(r"\d+", r["messages"][1]["content"])
                self.assertEqual(re.findall(r"\d+", q), [x, y])
                self.assertEqual(re.findall(r"₹(\d+)", a), [z])
            else:
                stops = v2.GUIDES[r["route"]][1]
                self.assertEqual(sorted((s for s in stops if s in q), key=q.index),
                                 sorted((s for s in stops if s in a), key=a.index))
                self.assertNotRegex(a, r"[₹\d\u0400-\u04ff]")
