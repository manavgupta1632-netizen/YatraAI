import unittest
import dataset as d


class DatasetTests(unittest.TestCase):
    def setUp(self):
        self.rows = list(d.generate())

    def test_snapshot(self):
        d.audit(self.rows)
        for split in d.SPLITS:
            data = "".join(d.encode(r)+"\n" for r in self.rows if r["split"] == split)
            self.assertEqual(data.encode(), (d.OUT / (split+".jsonl")).read_bytes())

    def test_duplicate(self):
        self.rows[1]["prompt"] = self.rows[0]["prompt"].upper()+"!"
        self.assertRaisesRegex(ValueError, "duplicate", d.audit, self.rows)

    def test_leak(self):
        self.rows[-1]["group"] = self.rows[0]["group"]
        self.assertRaisesRegex(ValueError, "split leakage", d.audit, self.rows)

    def test_math(self):
        next(r for r in self.rows if r["arithmetic"])["arithmetic"][-1] += 1
        self.assertRaisesRegex(ValueError, "math", d.audit, self.rows)

    def test_tamper(self):
        self.rows[0]["answer"] += " changed"
        self.assertRaisesRegex(ValueError, "content changed", d.audit, self.rows)
