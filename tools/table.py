"""summary table per combo -> markdown"""
import sys, os, csv, collections
R = sys.argv[1]; combos = sys.argv[2:]
S = ['regular', 'desert', 'ice', 'derelict', 'derelict_grass', 'jungle', 'badlands', 'ocean_warm', 'ocean']
def rd(c, n):
    p = os.path.join(R, c, n)
    return list(csv.DictReader(open(p))) if os.path.exists(p) else []
print('| combo | tower spots with a tower (6000x6000 around spawn) | towers per type in that square | nearest tower to spawn | its biome | regular tower from spawn (issue #18 test) | modded biomes in world | modded biomes that can never get a tower | Towers errors in log |')
print('|---|---|---|---|---|---|---|---|---|')
for c in combos:
    loc = rd(c, 'locate_structures.csv'); grid = rd(c, 'grid_cells_6000.csv'); cov = rd(c, 'coverage_matrix.csv'); ver = rd(c, 'located_towers_verified.csv')
    z = [r for r in loc if r['origin_x'] == '0' and r['origin_z'] == '0' and r['distance']]
    n = min(z, key=lambda r: int(r['distance']))
    vb = {(r['x'], r['z']): r['surface_biome_from_chunk'] for r in ver}
    reg = [r for r in z if r['structure'] == 'regular']
    t = [r for r in grid if r['tower_generated'] != 'NONE']
    tc = collections.Counter(r['tower_generated'].replace('totw_modded:', '') for r in t)
    mod = [r for r in cov if not r['biome'].startswith('minecraft:')]
    nt = [r for r in mod if r['any_tower'] == 'NO TOWER']
    logp = os.path.join(R, c, 'log_excerpt.txt')
    errs = 'none'
    if os.path.exists(logp):
        e = [l for l in open(logp) if any(k in l for k in ('totw_modded', "Couldn't load tag", 'missing following references', 'Failed to load')) and 'Done (' not in l and ('/WARN' in l or '/ERROR' in l)]
        errs = '%d lines' % len(e) if e else 'none'
    print('| %s | %d of %d | %s | %s blocks (%s) | %s | %s | %d | %s | %s |' % (
        c, len(t), len(grid), ', '.join('%s %d' % kv for kv in tc.most_common()), n['distance'], n['structure'], vb.get((n['x'], n['z']), '?'),
        (reg[0]['distance'] + ' blocks') if reg else 'not found', len(mod), ('%d' % len(nt)) if mod else '-', errs))
