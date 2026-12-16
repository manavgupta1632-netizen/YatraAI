from datetime import datetime, timedelta
import re
import unittest

import batch2


class BatchFiveTests(unittest.TestCase):
    def setUp(self):
        self.cases = [[m["content"] for m in r["messages"]] for r in batch2.build(5)]

    def amounts(self, number):
        return [[int(n.replace(",", "")) for n in re.findall(r"₹([\d,]+)", text)]
                for text in self.cases[number-1]]

    def test_inclusive_and_additional_friends(self):
        self.assertIn("Hum 3 dost", self.cases[0][0])
        a = self.amounts(1)
        beds = a[0][0]*3
        room, mattress = a[2]
        self.assertEqual(a[1], [beds])
        self.assertEqual(a[3], [room+mattress,room+mattress-beds])
        self.assertEqual(a[5], [room,beds-room])
        self.assertIn("अपने तीन दोस्तों", self.cases[1][0])
        a = self.amounts(2)
        each = a[0][0]//4
        lunch,ride = a[2][0]//3,a[4][0]//4
        self.assertEqual(a[1],[each])
        self.assertEqual(a[3],[lunch,each-lunch,each])
        self.assertEqual(a[5],[ride,each-lunch-ride,each-ride])

    def test_fare_units(self):
        a = self.amounts(5)
        seat,car = a[2]
        self.assertEqual(a[3],[3*seat,car-3*seat])
        total = 3*seat+a[4][0]
        self.assertEqual(a[5],[total,total-car,car])

    def test_corrected_expense(self):
        a = self.amounts(9)
        budget,room,old = a[0]
        new = a[2][-1]
        self.assertEqual(a[3],[room+new,budget-room-new])
        self.assertEqual(a[5],[budget-room-new-a[4][0]])
        self.assertNotEqual(new,old)

    def test_timing(self):
        start = datetime(2026,1,1,6,10)-timedelta(minutes=25+30)
        for turn,extra in [(3,0),(5,15)]:
            alarm = start-timedelta(minutes=extra)
            for t in [alarm,alarm+timedelta(minutes=30)]:
                self.assertIn(t.strftime("%I:%M").lstrip("0"),self.cases[5][turn])
        leave = datetime(2026,1,1,17,30)-timedelta(minutes=30+40+25)
        self.assertIn(leave.strftime("%I:%M").lstrip("0"),self.cases[7][5])

    def test_no_false_action_claims(self):
        self.assertIn("you'll need to set it", self.cases[5][5])
        self.assertIn("I can't change the ticket", self.cases[6][3])
