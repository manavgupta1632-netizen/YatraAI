import unittest
from cp8_review import review, flags


class ReviewTests(unittest.TestCase):
    def setUp(self):
        self.q = [{"role": "user", "content": "Budget?"}]
        self.a = "₹1,200 बचेंगे।"
        self.record = dict(id="a", family="budget", language="hi",
                           messages=self.q + [{"role": "assistant", "content": self.a}])
        self.row = dict(original_prompt=self.q, original_completion=self.a,
                        enhanced_prompt=None, enhanced_completion="₹900 left.")

    def test_owner_edits(self):
        summary, rows = review([self.record], [self.row], {"a"})
        self.assertEqual(summary["owner_changed"], 1)
        self.assertEqual(set(rows[0]["flags"]), {"numbers_changed", "new_number", "script_changed", "new_rupee_amount"})

    def test_new_amount_distinct_from_list_marker(self):
        self.assertNotIn("new_rupee_amount", flags(("₹1,000", "OK"), ("₹1,000", "1. ₹1000")))
        self.assertIn("new_rupee_amount", flags(("₹10", "OK"), ("₹10", "₹10.50")))
        self.row.update(checklist_total_score=10, checklist_max_score=10)
        summary, _ = review([self.record], [self.row], set())
        self.assertEqual(summary["full_score_new_amount"], 1)

    def test_drop_and_duplicate(self):
        summary, _ = review([self.record], [], set())
        self.assertEqual(summary["missing_ids"], ["a"])
        with self.assertRaisesRegex(ValueError, "repeated"):
            review([self.record], [self.row, self.row], set())

    def test_prompt_rewrite(self):
        self.row.update(enhanced_prompt=[dict(role="user", content="Total?")], enhanced_completion=self.a)
        _, rows = review([self.record], [self.row], set())
        self.assertEqual(rows[0]["flags"], ["history_changed"])

    def test_number_format(self):
        self.assertFalse(flags(("Q", "₹1,200"), ("Q", "₹1200")))
        self.assertIn("currency_changed", flags(("Q", "₹1,200"), ("Q", "1200")))
