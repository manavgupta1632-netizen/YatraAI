import json
from unittest import TestCase
from pilot_check import compare


class PilotChecks(TestCase):
    def setUp(self):
        self.source = [{"messages":[{"content":str(i)},{"content":"ok"}]} for i in range(6)]
        self.output = [dict(original_prompt=json.dumps(r["messages"][:-1]),original_completion="ok",
                            enhanced_prompt=None,enhanced_completion="short") for r in reversed(self.source)]

    def test_order(self):
        self.output[0]["enhanced_completion"]="word "*46
        self.assertEqual(compare(self.source,self.output)[6][2],["over 45 words"])

    def test_duplicate(self):
        self.output[0]=self.output[1]
        self.assertRaises(ValueError,compare,self.source,self.output)

    def test_changed_reply(self):
        self.output[1]["original_completion"]="wrong"
        self.assertRaises(ValueError,compare,self.source,self.output)
