from tempfile import TemporaryDirectory
from pathlib import Path
from unittest import TestCase
from unittest.mock import Mock
import estimate as e


class QuoteTests(TestCase):
    def test_edit_scope(self):
        a = e.approved
        rows = {r["id"]:r for r in a.v2.read(a.repair.DEST/"train.jsonl")}
        self.assertEqual(len(a.ORIGINAL),6)
        for i,key in enumerate(a.ORIGINAL):
            old = rows[key]
            new = a.edit(old)
            if i<4:
                self.assertEqual(old,new)
            else:
                self.assertEqual(new["parent"],key)
                self.assertNotEqual(old["id"],new["id"])
                self.assertEqual(old["messages"][2:],new["messages"][2:])
                self.assertTrue(new["messages"][1]["content"].startswith(a.EDITS[key][1]))

    def test_quote_only_and_reuse(self):
        api = Mock()
        api.upload_file.return_value.dataset_id = "test"
        api.get_status.return_value.status = "awaiting_input"
        api.get_status.return_value.row_count = 6
        api.adapt.return_value.estimated_credits_consumed = 0.1
        with TemporaryDirectory() as folder:
            for _ in range(2):
                self.assertEqual(e.quote(api,"demo",Path(folder)/"receipt"),0.1)
            api.upload_file.assert_called_once()
            for call in api.adapt.call_args_list:
                self.assertIs(call.kwargs["estimate"],True)
                self.assertEqual(call.kwargs["column_mapping"],{"chat":"messages"})
            api.get_status.return_value.row_count = 7
            with self.assertRaises(ValueError):
                e.quote(api,"demo",Path(folder)/"receipt")
