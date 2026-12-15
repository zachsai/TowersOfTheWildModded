"""add biome at the structure start point (chunk min corner, surface) to grid_cells_6000.csv"""
import sys, os, csv
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mc import read_chunk, surface_y, biome_at
res, combo = sys.argv[1], sys.argv[2]
world = os.path.join(open(os.path.join(res, combo, '.serverdir')).read().strip(), 'world')
p = os.path.join(res, combo, 'grid_cells_6000.csv')
rows = list(csv.DictReader(open(p)))
for r in rows:
    cx, cz = int(r['chunk_x']), int(r['chunk_z'])
    ch = read_chunk(world, cx, cz)
    y = surface_y(ch, cx * 16, cz * 16)
    r['biome_at_start_corner'] = biome_at(ch, cx * 16, y, cz * 16)
    r['corner_surface_y'] = y
with open(p, 'w', newline='') as f:
    w = csv.DictWriter(f, list(rows[0].keys())); w.writeheader(); w.writerows(rows)
