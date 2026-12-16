import re
import unittest
from datetime import datetime
from collections import Counter
import curate as c


class CurationTests(unittest.TestCase):
    def test_all_grounded(self):
        rows=list(c.cases())
        self.assertEqual(Counter(r["language"] for r in rows),{"hi":36,"en":36,"hinglish":36})
        for r in rows:
            c.validate(r,set())
            t=[m["content"] for m in r["messages"]]
            f=r["family"].removeprefix("grounded-")
            nums=lambda s:list(map(int,re.findall(r"\d+",s)))
            x=nums(t[0])
            y=nums(t[-1])
            if f=="guide-cap":
                count,price,limit=x
                bill=price*count
                self.assertEqual(y,[count,price,bill]+([abs(limit-bill)] if bill!=limit else []))
                expected={-1:["over budget","ज़्यादा","zyada"],0:["full budget","पूरा बजट","Poora"],1:["left","बचेंगे","bachenge"]}
                self.assertTrue(any(s in t[-1] for s in expected[(limit>bill)-(limit<bill)]))
            elif f=="nights":
                self.assertEqual(y[:2],[x[1]-x[0],x[1]-1])
            elif f=="pickup":
                hh,mm,travel,lead=x
                got=datetime.strptime(t[-1],"%H:%M")
                self.assertEqual(got.hour*60+got.minute,hh*60+mm-travel-lead)
            elif f=="deposit-return":
                start,paid,fee=x
                self.assertEqual(y,[start-paid,paid-fee,start-fee])
            elif f=="seat-unit":
                budget,price=x
                seats=nums(t[2])[0]
                self.assertEqual(sorted(y),sorted([seats,price*seats,budget-price*seats]))
                self.assertGreaterEqual(budget-price*seats,0)
            elif f=="choose-stop":
                self.assertIn(t[-1],t[0])
                self.assertNotIn(t[-1],t[2])
                self.assertTrue(any(s in t[2] for s in c.v2.GUIDES[r["route"]][1]))
            else:
                self.fail(f)

    def test_holdout_and_owner(self):
        r=next(c.cases())
        signature=c.b.cp7c.signature(r["messages"][0]["content"])
        self.assertRaisesRegex(ValueError,"holdout",c.validate,r,{signature})
        kept,ledger=c.curate([r,r],set(),set())
        self.assertEqual(len(kept),1)
        self.assertEqual(ledger[-1]["decision"],"hold")
        protected={c.d.encode(r["messages"])}
        self.assertRaisesRegex(ValueError,"duplicate owner",c.curate,[r,r],protected,set())

    def test_worksheet(self):
        base=c.v2.read(c.ROOT/"cp7d-b7-working.jsonl")
        count=0
        for r in base:
            if r["family"] in c.VALUES:
                row,_=c.revise(r)
                c.validate(row,set())
                self.assertNotEqual(r["id"],row["id"])
                count+=1
        self.assertEqual(count,45)

    def test_counts_and_approvals(self):
        pool=c.v2.read(c.SOURCE)
        owners={c.d.encode(r["messages"]) for r in c.v2.read(c.OWNER)}
        rows,h=c.curate(pool+list(c.cases()),owners,set())
        self.assertEqual(len(h),len(pool)+108)
        self.assertEqual(len(rows),len({r["id"] for r in rows}))
        self.assertTrue(owners.issubset({c.d.encode(r["messages"]) for r in rows}))
        self.assertEqual(sum(r["decision"]=="owner" for r in h),66)
        self.assertTrue(all("Map pe Shillong open" not in c.d.encode(r) for r in rows))
