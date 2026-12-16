import re
import tempfile
from pathlib import Path
from unittest import TestCase
import batch2 as b


class BatchTests(TestCase):
    def setUp(self):
        self.rows=list(b.build())

    def amounts(self,number):
        turns=self.rows[number-1]["messages"]
        return [[int(x.replace(",","")) for x in re.findall(r"₹([\d,]+)",m["content"])] for m in turns]

    def test_money(self):
        a=self.amounts(1)
        self.assertEqual(a[0][0]-a[2][0],a[3][0])
        self.assertEqual(a[2],a[5])
        a=self.amounts(9)
        cab,parking,advance=a[0][0],a[2][0],a[4][0]
        share=(cab+parking)//4
        self.assertEqual(a[1],[cab//5,cab])
        self.assertEqual(a[3],[cab+parking,share])
        self.assertEqual(a[5],[share,3*share,cab+parking-advance,share])
        a=self.amounts(13)
        room,meal=a[0][0]*3,a[2][0]*2*3
        self.assertEqual(a[3],[room,meal,room+meal])
        other,tax=a[4]
        self.assertEqual(a[5],[other,room+meal+tax,room+meal+tax-other])
        a=self.amounts(16)
        cash,paid,repeated=a[0]
        self.assertEqual(cash,repeated)
        refund=a[2][0]
        self.assertEqual(a[3],[cash-paid+refund,paid-refund])
        self.assertEqual(a[5][0],cash-paid+refund-a[4][0])

    def test_split_settlement(self):
        a=self.amounts(2)
        ride,food=a[0]
        personal=a[2][0]
        shared=(ride+food-personal)//3
        transfer=a[4][0]
        first,third=a[5]
        self.assertEqual([ride-transfer+first,food-first-third,transfer+third],
                         [shared+personal,shared,shared])

    def test_midnight(self):
        from datetime import datetime,timedelta
        pickup=datetime(2026,12,19,0,20)-timedelta(minutes=40+35+15)
        self.assertEqual(self.rows[3]["messages"][-1]["content"],pickup.strftime("%A, %I:%M %p.").replace("PM","pm"))

    def test_overlap(self):
        self.rows[-1]["messages"][2]["content"]=self.rows[1]["messages"][0]["content"]
        self.assertRaisesRegex(ValueError,"overlap",b.audit,self.rows)

    def test_hindi_followups(self):
        puri = self.rows[10]["messages"]
        self.assertIn("बीच जाने से पहले",puri[3]["content"])
        self.assertIn("लहरें",puri[3]["content"])
        self.assertIn("एक बजे",puri[5]["content"])
        self.assertNotIn("स्थिति",puri[5]["content"])
        agra = self.rows[16]["messages"]
        self.assertIn("मैप खुल नहीं रहा",agra[4]["content"])
        self.assertIn("किस इलाके",agra[5]["content"])
        self.assertNotIn("रास्ते का समय",str(agra))

    def test_review_integrity(self):
        with tempfile.TemporaryDirectory() as folder:
            book=Path(folder)/"decisions.csv"
            self.assertEqual(b.review(self.rows,book)["pending"],18)
            book.write_bytes(book.read_bytes().replace(b"pending",b"approve",1))
            self.assertRaisesRegex(ValueError,"rights",b.review,self.rows,book)
            self.rows[0]["id"]="edited"
            self.assertRaisesRegex(ValueError,"mismatch",b.review,self.rows,book)
