import unittest
import check_holdouts as h


class HoldoutTests(unittest.TestCase):
    def test_challenge(self):
        rows = h.c.challenge()
        self.assertEqual(h.check_challenge(rows, set())["masked_patterns"], 18)
        key = h.c.b.cp7c.signature(rows[0]["prompt"])
        self.assertRaisesRegex(ValueError, "overlap", h.check_challenge, rows, {key})
        next(r for r in rows if r["id"] == "split")["rubric"] = "₹320"
        self.assertRaisesRegex(ValueError, "wrong challenge", h.check_challenge, rows, set())

    def test_all_numeric_rubrics(self):
        for name, count in (("validation",12),("evaluation",24)):
            rows = h.v2.read(h.d.OUT/(name+".jsonl"))
            self.assertEqual(sum(map(h.check_math,rows)),count)

    def test_invalid_rubric_fails(self):
        row = dict(family="evaluation-5",prompt="₹300 twice plus ₹100 from ₹2400",rubric="₹2000")
        self.assertRaisesRegex(ValueError,"wrong amount",h.check_math,row)
