from unittest import TestCase
from review_queue import card, b, batch3


class ReviewPageTests(TestCase):
    def test_ask_for_missing_destination(self):
        agra = list(b.build())[16]
        self.assertEqual(agra["messages"][1]["content"],"किले से आपको कहाँ जाना है?")

    def test_meal_is_optional(self):
        answer = list(batch3.EDITS.values())[2][3]
        self.assertIn("Jo dish pasand ho",answer)
        self.assertIn("agar dal-roti",answer)
        self.assertIn("bina butter",answer)

    def test_changed_turn_only(self):
        old = dict(route="Puri",messages=[dict(role="user",content="same"),
                                         dict(role="assistant",content="old")])
        new = dict(route="Puri",messages=[old["messages"][0],
                                         dict(role="assistant",content="<new>")])
        html = card("B2.11",new,old)
        self.assertEqual(html.count("<mark>"),1)
        self.assertIn("&lt;new&gt;",html)
        self.assertIn("</summary>old",html)
        self.assertIn("<option>Pending</option>",html)

    def test_missing_turn(self):
        with self.assertRaises(ValueError):
            card("B2.11",dict(messages=[]),dict(messages=[{}]))
