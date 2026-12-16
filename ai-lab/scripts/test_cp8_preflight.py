import unittest
import json
from cp8_preflight import audit_export, compare, d, verify


class RetentionTests(unittest.TestCase):
    def setUp(self):
        self.turns = [dict(role=("user", "assistant")[i % 2], content=t)
                      for i, t in enumerate(["जयपुर", "कब?", "कल", "ठीक है"])]
        self.original = [{"messages": self.turns}, {"messages": self.turns[:2]}]

    def test_reordered_structured_prompts(self):
        result = compare(self.original, [dict(prompt="जयपुर", completion="कब?"),
                                         dict(prompt=self.turns[:-1], completion="ठीक है")])
        self.assertEqual((result["unchanged"], result["unchanged_multi"]), (2, 1))

    def test_lost_history_and_duplicates(self):
        result = compare(self.original, [dict(messages=self.turns[2:])] * 2)
        self.assertEqual(result["missing_or_changed"], 2)
        self.assertEqual(result["duplicate_rows"], 1)
        self.assertEqual(result["unchanged_multi"], 0)

    def test_rewritten_answer(self):
        result = compare(self.original, [dict(prompt=self.turns[:-1], completion="हाँ")])
        self.assertEqual(result["extra_or_changed"], 1)

    def test_provider_columns_are_checked_separately(self):
        row = dict(original_prompt=json.dumps(self.turns[:-1]), original_completion="ठीक है",
                   enhanced_prompt="", enhanced_completion="हाँ")
        result = audit_export(self.original[:1], [row])
        self.assertEqual(result["original"]["unchanged_multi"], 1)
        self.assertEqual(result["enhanced"]["missing_or_changed"], 1)
        row.update(enhanced_prompt=self.turns[-2:-1], enhanced_completion="ठीक है")
        self.assertEqual(audit_export(self.original[:1], [row])["enhanced"]["unchanged"], 0)
        for invalid in [dict(row, messages=[]), dict(row, enhanced_completion=""), dict(row, original_prompt="bad")]:
            with self.assertRaises(ValueError):
                audit_export(self.original[:1], [invalid])

    def test_malformed_chat(self):
        for row in [dict(messages=self.turns[:-1]), dict(messages=self.turns, prompt="x"),
                    dict(messages=self.turns[::-1]), dict(prompt=[], completion="x")]:
            with self.assertRaises(ValueError):
                compare(self.original, [row])


class PreflightTests(unittest.TestCase):
    def setUp(self):
        metadata = dict(id="demo", language="hi", family="test", source="guide")
        self.item = dict(messages=[dict(role="user", content="गोवा")])
        self.row = dict(**metadata, **self.item)
        self.audit = dict(**metadata, decision="assistant", reuse="synthetic")

    def test_export_is_exact(self):
        self.assertEqual(verify([self.row], [self.item], [self.audit], set()), {"assistant": 1})
        with self.assertRaisesRegex(ValueError, "export mismatch"):
            verify([self.row], [self.row], [self.audit], set())

    def test_held_rows_cannot_enter(self):
        self.audit.update(decision="hold")
        with self.assertRaisesRegex(ValueError, "row count"):
            verify([self.row], [self.item], [self.audit], set())

    def test_attribution_requires_owner_snapshot(self):
        self.audit.update(decision="owner", reuse="owner-cleared")
        with self.assertRaisesRegex(ValueError, "review attribution"):
            verify([self.row], [self.item], [self.audit], set())
        owners = {d.encode(self.item["messages"])}
        self.assertEqual(verify([self.row], [self.item], [self.audit], owners), {"owner": 1})
