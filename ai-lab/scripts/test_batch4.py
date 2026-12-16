import re
from datetime import datetime, timedelta
from unittest import TestCase

import batch2 as b


class BatchFourTests(TestCase):
    def setUp(self):
        self.rows = list(b.build(4))

    def turns(self, number):
        return [m["content"] for m in self.rows[number-1]["messages"]]

    def amounts(self, number):
        return [[int(v.replace(",","")) for v in re.findall(r"₹([\d,]+)",text)]
                for text in self.turns(number)]

    def test_clarification_before_route_or_meal(self):
        self.assertEqual(self.turns(1)[1],"KIIT se kahan jaana hai?")
        self.assertIn("dish you're curious about",self.turns(2)[1])
        self.assertIn("Kaunsi dish",self.turns(8)[1])
        self.assertNotIn("Gatte",self.turns(8)[1])

    def test_fares(self):
        turns = self.turns(1)
        self.assertIn("3 dost hain",turns[2])
        self.assertIn("chaar log hue",turns[3])
        self.assertNotIn("Total 4",turns[4])
        fares = self.amounts(1)
        bus,auto = fares[4]
        self.assertEqual(fares[5],[4*bus,auto,2*auto,2*auto-4*bus])
        group = self.amounts(5)
        out,early,late = group[2]
        each = out//5
        self.assertEqual(group[3],[each,each+early//2,each+late//3])
        owner = group[3][2]
        self.assertEqual(group[5],[group[3][1],owner,out+early+late-owner,owner])

    def test_cash(self):
        amounts = self.amounts(12)
        cash,_ = amounts[0]
        reserve,lunch = amounts[2]
        loan = amounts[4][0]
        balance = cash+loan-lunch
        self.assertEqual(amounts[5],[cash,loan,lunch,balance,reserve,balance-reserve,loan])

    def test_room_and_pickup(self):
        room = self.amounts(10)
        self.assertEqual(room[3],[room[2][1]-room[2][0]])
        turns = self.turns(7)
        station = datetime.strptime("17:15","%H:%M")
        leave = station-timedelta(minutes=25+10+30)
        self.assertIn(leave.strftime("%I:%M").lstrip("0"),turns[3])
        leave -= timedelta(minutes=20)
        self.assertIn(leave.strftime("%I:%M").lstrip("0"),turns[5])
        self.assertIn("15 minutes",turns[5])
