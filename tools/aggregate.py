"""python3 -I aggregate.py <results_dir> <combo>...  -> prints markdown per combo, writes summary.csv"""
import sys, os, csv, collections
R = sys.argv[1]; combos = sys.argv[2:]
STRUCTS = ['regular', 'desert', 'ice', 'derelict', 'derelict_grass', 'jungle', 'badlands', 'ocean_warm', 'ocean']

def rd(c, n):
    p = os.path.join(R, c, n)
    return list(csv.DictReader(open(p))) if os.path.exists(p) else []

summ = []
for c in combos:
    loc = rd(c, 'locate_structures.csv'); ver = rd(c, 'located_towers_verified.csv'); grid = rd(c, 'grid_cells_6000.csv')
    bl = rd(c, 'biome_locate.csv'); cov = rd(c, 'coverage_matrix.csv')
    print('### %s\n' % c)
    print('| structure | unique towers found by /locate (9 origins) | nearest to 0,0 (blocks) | within 4000 of 0,0 |')
    print('|---|---|---|---|')
    tot4000 = 0
    for s in STRUCTS:
        rows = [r for r in loc if r['structure'] == s]
        u = {(r['x'], r['z']) for r in rows if r['x']}
        near = [r for r in rows if r['origin_x'] == '0' and r['origin_z'] == '0']
        nd = near[0]['distance'] if near and near[0]['distance'] else 'not found'
        w4 = sum(1 for x, z in u if (int(x) ** 2 + int(z) ** 2) ** .5 <= 4000)
        tot4000 += w4
        print('| %s | %d | %s | %d |' % (s, len(u), nd, w4))
        summ.append({'combo': c, 'structure': s, 'unique_found': len(u), 'nearest_from_0_0': nd, 'within_4000': w4})
    print()
    if ver:
        g = collections.Counter(r['generated'] for r in ver)
        print('Located towers checked in the saved chunk data: %d checked, %d really generated as that tower, %d generated as a different tower type, %d not generated.\n' % (len(ver), g['yes'], g['other tower'], g['NO']))
        bc = collections.Counter(r['surface_biome_from_chunk'] for r in ver if r['generated'] != 'NO')
        print('Biomes of those towers: ' + ', '.join('%s (%d)' % kv for kv in bc.most_common()) + '\n')
    if grid:
        n = len(grid); t = [r for r in grid if r['tower_generated'] != 'NONE']
        tc = collections.Counter(r['tower_generated'] for r in t)
        print('Every possible tower spot inside the 6000x6000 square around 0,0 was generated and read from disk: **%d of %d spots have a tower** (%d%%).\n' % (len(t), n, round(100 * len(t) / n)))
        print('By type: ' + ', '.join('%s %d' % (k.replace('totw_modded:', ''), v) for k, v in tc.most_common()) + '\n')
        BK = 'biome_at_start_corner' if 'biome_at_start_corner' in grid[0] else 'surface_biome_at_cell'
        nb = collections.Counter(r[BK] for r in grid if r['tower_generated'] == 'NONE')
        print('Biomes at the empty spots: ' + ', '.join('%s (%d)' % kv for kv in nb.most_common()) + '\n')
        tb = collections.Counter(r[BK] for r in t)
        print('Biomes at the spots with a tower: ' + ', '.join('%s (%d)' % kv for kv in tb.most_common()) + '\n')
        summ.append({'combo': c, 'structure': 'ALL (grid 6000x6000)', 'unique_found': len(t), 'nearest_from_0_0': '', 'within_4000': 'spots=%d' % n})
    if bl:
        for ns in ('terralith', 'biomesoplenty', 'minecraft'):
            b = [r for r in bl if r['biome'].startswith(ns + ':')]
            if not b: continue
            f = [r for r in b if r['result'] == 'found']
            covd = {r['biome']: r for r in cov}
            nt = [r['biome'] for r in f if r['biome'] in covd and covd[r['biome']]['any_tower'] == 'NO TOWER']
            print('%s biomes: %d tested, %d exist in this world, %d of those can get at least one tower, %d can get none.\n' % (ns, len(b), len(f), len(f) - len(nt), len(nt)))
            if ns != 'minecraft':
                print('  No-tower %s biomes: %s\n' % (ns, ', '.join(x.split(':')[1] for x in nt) or 'none'))
                nf = [r['biome'].split(':')[1] for r in b if r['result'] != 'found']
                print('  Not found within search range: %s\n' % (', '.join(nf) or 'none'))
            else:
                print('  No-tower vanilla biomes: %s\n' % ', '.join(x.split(':')[1] for x in nt))
        tags = ['regular_tower', 'desert_tower', 'ice_tower', 'derelict_tower', 'derelict_grass_tower', 'jungle_tower', 'badlands_tower', 'ocean_tower', 'ocean_warm_tower']
        print('Modded biomes (that exist in the world) accepted by each tower tag: ' + ', '.join('%s %d' % (t, sum(1 for r in cov if not r['biome'].startswith('minecraft:') and r[t] == 'yes')) for t in tags) + '\n')

with open(os.path.join(R, 'summary_locate.csv'), 'w', newline='') as f:
    w = csv.DictWriter(f, ['combo', 'structure', 'unique_found', 'nearest_from_0_0', 'within_4000']); w.writeheader(); w.writerows(summ)
