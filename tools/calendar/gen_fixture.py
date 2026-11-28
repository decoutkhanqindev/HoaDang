import re, sys, datetime
js = open(sys.argv[1], encoding="utf-8").read()
tables = {}
for name in ("TK19", "TK20", "TK21", "TK22"):
    body = re.search(name + r"\s*=\s*new Array\((.*?)\);", js, re.S).group(1)
    tables[name] = [int(x, 16) for x in re.findall(r"0x[0-9a-fA-F]+", body)]
def year_code(y):
    if y < 1900: return tables["TK19"][y - 1800]
    if y < 2000: return tables["TK20"][y - 1900]
    if y < 2100: return tables["TK21"][y - 2000]
    return tables["TK22"][y - 2100]
def decode(y):
    k = year_code(y)
    tet = datetime.date(y, 1, 1) + datetime.timedelta(days=k >> 17)
    leap = k & 0xF
    leap_len = 30 if (k >> 16) & 1 else 29
    regular = [30 if (k >> (4 + 11 - i)) & 1 else 29 for i in range(12)]
    months, cur = [], tet
    for m in range(1, 13):
        months.append((y, m, 0, cur, regular[m - 1])); cur += datetime.timedelta(days=regular[m - 1])
        if m == leap:
            months.append((y, m, 1, cur, leap_len)); cur += datetime.timedelta(days=leap_len)
    return months
rows = [r for y in range(1900, 2101) for r in decode(y)]
for a, b in zip(rows, rows[1:]):
    assert a[3] + datetime.timedelta(days=a[4]) == b[3], (a, b)
out = open(sys.argv[2], "w", encoding="utf-8")
out.write("lunar_year,lunar_month,is_leap,first_day,length\n")
for y, m, l, d, n in rows:
    out.write(f"{y},{m},{l},{d.isoformat()},{n}\n")
print("rows", len(rows), "first", rows[0], "last", rows[-1])
