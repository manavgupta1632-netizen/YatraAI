import tempfile
import unittest
from pathlib import Path
import v2


class DialogTests(unittest.TestCase):
    def setUp(self):
        self.dialog = next(r for r in v2.pool([]) if r["family"]=="dialog-refund")

    def test_refund(self):
        self.dialog["messages"][3]["content"] = "₹140 ₹999"
        self.assertRaisesRegex(ValueError,"refund",v2.check_dialog,self.dialog)

    def test_holdout(self):
        blocked = {v2.norm(self.dialog["messages"][2]["content"])}
        self.assertRaisesRegex(ValueError,"held-out",v2.check,[self.dialog],blocked)

    def test_roles(self):
        self.dialog["messages"][2]["role"]="assistant"
        self.assertRaisesRegex(ValueError,"roles",v2.check,[self.dialog],set())

    def test_incomplete_review(self):
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder)/"sheet.csv"
            v2.reviews([self.dialog],path)
            path.write_bytes(path.read_bytes().replace(b"pending",b"approve"))
            self.assertRaisesRegex(ValueError,"review",v2.reviews,[self.dialog],path)

    def test_duplicates(self):
        self.assertRaisesRegex(ValueError,"duplicate",v2.check,[self.dialog]*2,set())
