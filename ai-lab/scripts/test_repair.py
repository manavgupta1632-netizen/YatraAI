import unittest
from repair import cp7c, d, fix, pilot, v2


class Repairs(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.old = v2.read(v2.DEST/"train.jsonl")
        cls.rows = list(map(fix,cls.old))

    def test_lineage(self):
        changed = [(o,r) for o,r in zip(self.old,self.rows) if o!=r]
        self.assertEqual(41,len(changed))
        for old,row in changed:
            self.assertTrue(cp7c.flags(old))
            self.assertEqual(old["id"],row["parent"])
            self.assertEqual(old["messages"][:-2],row["messages"][:-2])
            self.assertFalse(cp7c.flags(row))
            self.assertEqual(row["id"],d.digest(d.encode({k:v for k,v in row.items() if k!="id"}).encode())[:20])

    def test_no_implicit_approval(self):
        states = {r["id"]:"reject" for r in self.old}
        states.update({r["id"]:"approve" for r in self.old if cp7c.flags(r)})
        self.assertFalse(pilot(self.rows,states))

    def test_pilot_format(self):
        batch = pilot(self.rows,{r["id"]:"approve" for r in self.rows})
        self.assertEqual(len(batch),30)
        self.assertTrue(all(set(r)=={"messages"} for r in batch))

    def test_concrete_venues(self):
        for r in self.rows:
            if r["origin"]=="synthetic-v2.2":
                q = r["messages"][-2]["content"]
                if r["family"]=="tickets":
                    self.assertRegex(q,"guided tour|गाइडेड टूर")
                if r["family"]=="access":
                    self.assertRegex(q,"hotel|होटल")
