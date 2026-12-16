import re
import unittest
from collections import Counter
import review_queue as q


class MealTests(unittest.TestCase):
    def setUp(self):
        self.rows=list(q.b.build(6))

    def amounts(self,n):
        return [[int(x.replace(",","")) for x in re.findall(r"₹([\d,]+)",m["content"])]
                for m in self.rows[n-1]["messages"]]

    def test_lineage(self):
        base=list(q.v2.pool([]))
        meals,rows,original=q.meal_replacements(base,self.rows)
        self.assertEqual(len(meals),71)
        self.assertEqual(Counter(r["language"] for r in rows),{"en":4,"hi":4,"hinglish":4})
        for row,old in zip(rows,original,strict=True):
            self.assertEqual(row["parent"],old["id"])
            self.assertNotIn(old["id"],q.batch3.EDITS)
            self.assertIn("Original scenario",q.card("B6",row,old))
            self.assertEqual(row["route"],old["route"])
            self.assertEqual(row["language"],old["language"])

    def test_discount(self):
        a=self.amounts(4)
        cap,bill=a[0]
        self.assertEqual(a[1],[bill,bill//5,cap,bill-cap])
        eligible=bill-a[2][0]
        self.assertEqual(a[3],[eligible,eligible//5,bill-eligible//5])
        self.assertEqual(a[5][0]*3,a[4][0])

    def test_packaging(self):
        a=self.amounts(9)
        combo,budget=a[0]
        self.assertEqual(a[1],[3*combo,3*combo-budget])
        food=combo*2+a[2][0]
        box=a[4][0]
        self.assertEqual(a[3],[combo*2,a[2][0],food,budget-food])
        self.assertEqual(a[5],[food+box*3,food+box*2])

    def test_transfer(self):
        turns=[m["content"] for m in self.rows[9]["messages"]]
        times=re.findall(r"12:(\d+)",turns[0])
        gap=int(times[1])-int(times[0])
        self.assertIn(f"{gap-15-10} मिनट",turns[3])
        self.assertIn(f"सिर्फ़ {gap-20-10} मिनट",turns[5])

    def test_deposit(self):
        a=self.amounts(11)
        self.assertEqual(a[5],[a[4][0]-a[2][0],a[2][0]])
