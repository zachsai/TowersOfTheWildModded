"""Usage: python3 -I measure.py <server_dir> <out_dir> <combo> <biome_list_file> [phases]
phases: comma list of locate,towers,grid,biomes,coverage (default all)"""
import sys, os, csv, time, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mc import Rcon, read_chunk, surface_y, biome_at, starts, candidate, parse_locate

srv, out, combo, blist = sys.argv[1:5]
phases = (sys.argv[5] if len(sys.argv) > 5 else 'locate,towers,grid,biomes,coverage').split(',')
os.makedirs(out, exist_ok=True)
props = dict(l.strip().split('=', 1) for l in open(os.path.join(srv, 'server.properties')) if '=' in l and not l.startswith('#'))
SEED = int(props['level-seed'])
r = Rcon('127.0.0.1', int(props['rcon.port']), props['rcon.password'])
world = os.path.join(srv, props.get('level-name', 'world'))
cmdlog = open(os.path.join(out, 'rcon_commands.log'), 'a')

def C(c):
    t = time.time()
    rep = r.cmd(c)
    cmdlog.write('%s\t%.1fs\t/%s\t=> %s\n' % (combo, time.time() - t, c, rep.replace('\n', ' ')))
    cmdlog.flush()
    return rep

STRUCTS = ['regular', 'desert', 'ice', 'derelict', 'derelict_grass', 'jungle', 'badlands', 'ocean_warm', 'ocean']
TAGS = ['regular_tower', 'desert_tower', 'ice_tower', 'derelict_tower', 'derelict_grass_tower', 'jungle_tower', 'badlands_tower', 'ocean_tower', 'ocean_warm_tower']
ORIGINS = [(x, z) for z in (-4000, 0, 4000) for x in (-4000, 0, 4000)]

def wcsv(name, header, rows):
    with open(os.path.join(out, name), 'w', newline='') as f:
        w = csv.writer(f); w.writerow(header); w.writerows(rows)

# ---------- 1. locate structures ----------
locs = []
lpath = os.path.join(out, 'locate_structures.csv')
if 'locate' in phases:
    for s in STRUCTS:
        for (ox, oz) in ORIGINS:
            rep = C('execute in minecraft:overworld positioned %d 64 %d run locate structure totw_modded:%s' % (ox, oz, s))
            p = parse_locate(rep)
            locs.append([combo, s, ox, oz, p[0] if p else '', p[2] if p else '', p[3] if p else '', rep])
    wcsv('locate_structures.csv', ['combo', 'structure', 'origin_x', 'origin_z', 'x', 'z', 'distance', 'raw_reply'], locs)
elif os.path.exists(lpath):
    locs = list(csv.reader(open(lpath)))[1:]

def gen_chunks(chunks):
    """force-generate chunks (list of (cx,cz)), save, return NBT per chunk"""
    res = {}
    for i in range(0, len(chunks), 8):
        batch = chunks[i:i + 8]
        for cx, cz in batch:
            C('forceload add %d %d' % (cx * 16 + 8, cz * 16 + 8))
        for cx, cz in batch:
            t0 = time.time()
            while 'passed' not in C('execute in minecraft:overworld if loaded %d 64 %d' % (cx * 16 + 8, cz * 16 + 8)):
                if time.time() - t0 > 300: break
                time.sleep(1)
        C('save-all flush')
        for cx, cz in batch:
            res[(cx, cz)] = read_chunk(world, cx, cz)
            C('forceload remove %d %d' % (cx * 16 + 8, cz * 16 + 8))
    return res

def describe(ch, cx, cz):
    if ch is None: return ('', '', '', 'chunk not found')
    st = starts(ch)
    tw = [k for k in st if k.startswith('totw_modded:')]
    x, z = cx * 16 + 8, cz * 16 + 8
    y = surface_y(ch, x, z)
    b = biome_at(ch, x, y, z) if y is not None else ''
    pieces = sum(len(st[k].get('Children', [])) for k in tw)
    return (';'.join(tw), b, y, 'status=%s pieces=%d other_starts=%s' % (ch.get('Status'), pieces, ';'.join(k for k in st if k not in tw)))

# ---------- 2. towers found by locate: really generated? biome? ----------
if 'towers' in phases:
    uniq = []
    for row in locs:
        if row[4] != '':
            key = (row[1], int(row[4]), int(row[5]))
            if key not in uniq: uniq.append(key)
    uniq.sort(key=lambda k: abs(k[1]) + abs(k[2]))
    uniq = uniq[:40]
    chunks = sorted(set((x >> 4, z >> 4) for _, x, z in uniq))  # locate reports the start chunk's corner block
    nbt = gen_chunks(chunks)
    rows = []
    for s, x, z in uniq:
        cx, cz = x >> 4, z >> 4
        tw, b, y, note = describe(nbt.get((cx, cz)), cx, cz)
        rows.append([combo, s, x, z, int((x * x + z * z) ** .5), tw, 'yes' if ('totw_modded:' + s) in tw.split(';') else ('other tower' if tw else 'NO'), b, y, note])
    wcsv('located_towers_verified.csv', ['combo', 'locate_structure', 'x', 'z', 'dist_from_0_0', 'structure_starts_in_chunk_nbt', 'generated', 'surface_biome_from_chunk', 'surface_y', 'note'], rows)

# ---------- 5b. every placement cell in 6000x6000 square ----------
if 'grid' in phases:
    cells = []
    for gx in range(-6, 6):
        for gz in range(-6, 6):
            cx, cz = candidate(SEED, gx, gz)
            bx, bz = cx * 16 + 8, cz * 16 + 8
            if -3000 <= bx <= 3000 and -3000 <= bz <= 3000:
                cells.append((cx, cz))
    nbt = gen_chunks(cells)
    rows = []
    for cx, cz in cells:
        tw, b, y, note = describe(nbt.get((cx, cz)), cx, cz)
        rows.append([combo, cx, cz, cx * 16 + 8, cz * 16 + 8, int(((cx * 16 + 8) ** 2 + (cz * 16 + 8) ** 2) ** .5), tw or 'NONE', b, y, note])
    wcsv('grid_cells_6000.csv', ['combo', 'chunk_x', 'chunk_z', 'x', 'z', 'dist_from_0_0', 'tower_generated', 'surface_biome_at_cell', 'surface_y', 'note'], rows)

# ---------- 3. biome sampling ----------
biomes = [l.strip() for l in open(blist) if l.strip()]
bpath = os.path.join(out, 'biome_locate.csv')
brows = []
if 'biomes' in phases:
    for b in biomes:
        found = None
        for ox, oz in ((0, 0), (4000, 4000)):
            rep = C('execute in minecraft:overworld positioned %d 64 %d run locate biome %s' % (ox, oz, b))
            p = parse_locate(rep)
            if p:
                found = [combo, b, 'found', ox, oz, p[0], p[1], p[2], p[3], rep]; break
        brows.append(found or [combo, b, 'not found', '', '', '', '', '', '', rep])
    wcsv('biome_locate.csv', ['combo', 'biome', 'result', 'origin_x', 'origin_z', 'x', 'y', 'z', 'distance', 'raw_reply'], brows)
elif os.path.exists(bpath):
    brows = list(csv.reader(open(bpath)))[1:]

# ---------- 4. coverage matrix ----------
if 'coverage' in phases:
    rows = []
    for row in brows:
        if row[2] != 'found': continue
        x, y, z = row[5], row[6] or 64, row[7]
        # surface y: take max(y, 62) is NOT done; we test at the located position itself
        C('forceload add %s %s' % (x, z))
        t0 = time.time()
        while 'passed' not in C('execute in minecraft:overworld if loaded %s %s %s' % (x, y, z)):
            if time.time() - t0 > 300: break
            time.sleep(1)
        ox0, oz0 = int(x), int(z)
        offs = [(0, 0)] + [(dx, dz) for d in (2, 4, 6, 8, 12) for dx, dz in ((d, 0), (-d, 0), (0, d), (0, -d), (d, d), (-d, -d), (d, -d), (-d, d))] + [(dx, dz) for dx in range(-32, 33, 4) for dz in range(-32, 33, 4)]
        for dx, dz in offs:
            if 'passed' in C('execute in minecraft:overworld positioned %d %s %d if biome ~ ~ ~ %s' % (ox0 + dx, y, oz0 + dz, row[1])):
                x, z = ox0 + dx, oz0 + dz; break
        res = []
        for t in TAGS:
            rep = C('execute in minecraft:overworld positioned %s %s %s if biome ~ ~ ~ #totw_modded:has_structure/%s' % (x, y, z, t))
            res.append('yes' if 'passed' in rep else ('no' if 'failed' in rep else 'ERR:' + rep))
        sanity = C('execute in minecraft:overworld positioned %s %s %s if biome ~ ~ ~ %s' % (x, y, z, row[1]))
        C('forceload remove %s %s' % (x, z))
        rows.append([combo, row[1], x, y, z] + res + ['yes' if 'yes' in res else 'NO TOWER', 'ok' if 'passed' in sanity else 'biome check failed: ' + sanity])
    wcsv('coverage_matrix.csv', ['combo', 'biome', 'x', 'y', 'z'] + TAGS + ['any_tower', 'position_sanity'], rows)

print('measure done', combo, phases)
