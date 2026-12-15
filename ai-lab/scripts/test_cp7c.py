import unittest
import cp7c as c


class ReviewTests(unittest.TestCase):
    def test_mask(self):
        self.assertEqual(c.signature("Puri Beach, ₹250"),c.signature("Hawa Mahal ₹300"))
        self.assertNotEqual(c.signature("Visit Puri"),c.signature("Skip Puri"))

    def test_flags(self):
        rows = list(c.v2.pool([]))
        self.assertTrue(any("solo vs plural" in c.flags(r) for r in rows))
        self.assertFalse(any("check city vs venue" in c.flags(r) for r in rows
                            if "Nohkalikai Falls" in r["messages"][-2]["content"]))
