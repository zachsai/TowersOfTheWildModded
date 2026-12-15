import sys, zipfile, json, re
jar, ns = sys.argv[1], sys.argv[2]
z = zipfile.ZipFile(jar)
names = z.namelist()
nether = set()
for n in names:
    if re.search(r'data/minecraft/tags/worldgen/biome/is_(nether|end)\.json$', n):
        for v in json.loads(z.read(n))['values']:
            v = v['id'] if isinstance(v, dict) else v
            nether.add(v)
for n in sorted(names):
    m = re.match(r'data/%s/worldgen/biome/(.+)\.json$' % ns, n)
    if not m: continue
    b = ns + ':' + m.group(1)
    if m.group(1).startswith('cave/') or b in nether or m.group(1).startswith('end_'): print('#skip', b); continue
    print(b)
