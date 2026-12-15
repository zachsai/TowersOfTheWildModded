import csv, sys
d='/tmp/claude-0/s/553763801138/scratchpad/results/'
T=['regular_tower','desert_tower','ice_tower','derelict_tower','derelict_grass_tower','jungle_tower','badlands_tower','ocean_tower','ocean_warm_tower']
base, fix = sys.argv[1], sys.argv[2]
a={r['biome']:r for r in csv.DictReader(open(d+base+'/coverage_matrix.csv'))}
b={r['biome']:r for r in csv.DictReader(open(d+fix+'/coverage_matrix.csv'))}
nv=0
for k in sorted(set(a)|set(b)):
  if k not in a or k not in b: print('missing',k); continue
  ch=[t for t in T if a[k][t]!=b[k][t]]
  if ch:
    print(k, ', '.join('%s %s->%s'%(t,a[k][t],b[k][t]) for t in ch))
    if k.startswith('minecraft:'): nv+=1
print('VANILLA BIOMES CHANGED:', nv)
print('ice yes:', [k for k in b if b[k]['ice_tower']=='yes'])
ga={(r['chunk_x'],r['chunk_z']):r['tower_generated'] for r in csv.DictReader(open(d+base+'/grid_cells_6000.csv'))}
gb={(r['chunk_x'],r['chunk_z']):r['tower_generated'] for r in csv.DictReader(open(d+fix+'/grid_cells_6000.csv'))}
print('grid spots changed:', sum(1 for k in ga if ga[k]!=gb.get(k)), 'towers before', sum(v!='NONE' for v in ga.values()), 'after', sum(v!='NONE' for v in gb.values()))
