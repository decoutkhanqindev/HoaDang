import sys, csv, datetime
sys.path.insert(0, sys.argv[1])
import amlich
rows = list(csv.DictReader(open(sys.argv[2], encoding="utf-8")))
bad = 0
for r in rows:
    d = datetime.date.fromisoformat(r["first_day"])
    got = amlich.s2l(d.day, d.month, d.year)
    exp = (1, int(r["lunar_month"]), int(r["lunar_year"]), int(r["is_leap"]))
    if tuple(got[:4]) != exp:
        bad += 1
        print("MISMATCH", r, got)
print("checked", len(rows), "mismatch", bad)
start = datetime.date.fromisoformat(rows[0]["first_day"])
d, day0 = start, []
while d <= datetime.date(2100, 12, 31):
    if amlich.s2l(d.day, d.month, d.year)[0] < 1:
        day0.append(d.isoformat())
    d += datetime.timedelta(days=1)
print("days where amlich.py gives lunar day 0:", day0)
