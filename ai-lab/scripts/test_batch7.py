import unittest
from pathlib import Path
import re
import review_queue as q


class ShortReviewTests(unittest.TestCase):
    def setUp(self):
        self.data = [line.split("|") for line in Path(__file__).with_name("batch7.txt").read_text(encoding="utf8").splitlines()]

    def test_replacements(self):
        pool = [q.v2.candidate(city,lang,family,["old","answer"]) for lang,city,family,*_ in self.data]
        rows,parents = q.short_replacements(pool,set(),[])
        self.assertEqual(len(rows),30)
        for r,parent in zip(rows,parents,strict=True):
            self.assertEqual(parent["id"],r["parent"])
            self.assertNotEqual(parent["id"],r["id"])
            self.assertLessEqual(len(r["messages"][1]["content"].split()),50)
        self.assertRaisesRegex(ValueError,"repeated question",q.short_replacements,pool,set(),[{"prompt":self.data[0][3]}])

    def test_group_sizes_and_fares(self):
        def money(i):
            return [int(n.replace(",","")) for n in re.findall(r"₹([\d,]+)"," ".join(self.data[i-1][3:]))]
        seat,auto,total,repeat,saving=money(1)
        self.assertEqual(auto,repeat)
        self.assertEqual((total,saving),(3*seat,3*seat-auto))
        budget,ride,wait,total,over,goal=money(11)
        self.assertEqual((total,over,goal),(ride*2+wait,ride*2+wait-budget,budget))
        total,repeat,share=money(22)
        self.assertEqual((repeat,4*share),(total,total))

    def test_time_and_distance(self):
        self.assertIn(f"{90-2*20} मिनट",self.data[4][-1])
        self.assertIn(f"{50-35} minute",self.data[11][-1])
        self.assertIn(f"{75-25-15} minutes",self.data[20][-1])
        self.assertIn("12:20 pm",self.data[20][-1])
        self.assertIn(f"{2*9} minutes",self.data[25][-1])
        self.assertIn(f"{75-72} cm",self.data[5][-1])

    def test_neutral_destination(self):
        self.assertEqual(self.data[1][-1],"स्टेशन से आपको कहाँ जाना है?")
