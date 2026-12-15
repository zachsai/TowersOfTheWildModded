#!/bin/bash
# usage: run_combo.sh <combo> <forge|neo> <biome_list> <outroot> <jar> [jar...]
set -u
S=/tmp/claude-0/s/553763801138/scratchpad
COMBO=$1; LOADER=$2; BL=$3; OUTROOT=$4; shift 4
OUT=$OUTROOT/$COMBO; mkdir -p $OUT
W=$(mktemp -d)
echo "$W" > $OUT/.serverdir
ln -s $S/base/$LOADER/libraries $W/libraries
mkdir $W/mods
for j in "$@"; do cp $S/jars/$j $W/mods/; done
(cd $W/mods && sha256sum *.jar) > $OUT/mods_sha256.txt
echo eula=true > $W/eula.txt
PW=$(python3 -c 'import secrets;print(secrets.token_hex(16))')
PORT=$((20000 + RANDOM % 20000)); RPORT=$((PORT + 1))
cat > $W/server.properties <<EOF
level-seed=20261215
online-mode=false
enable-rcon=true
rcon.password=$PW
rcon.port=$RPORT
server-port=$PORT
spawn-protection=0
view-distance=4
simulation-distance=4
max-tick-time=-1
level-type=minecraft\:normal
generate-structures=true
level-name=world
EOF
if [ $LOADER = forge ]; then
  JAVA=/usr/lib/jvm/java-17-openjdk-amd64/bin/java; ARGS=@libraries/net/minecraftforge/forge/1.20.1-47.4.29/unix_args.txt
else
  JAVA=/usr/lib/jvm/java-21-openjdk-amd64/bin/java; ARGS=@libraries/net/neoforged/neoforge/21.1.268/unix_args.txt
fi
cd $W
START=$(date +%s)
nohup $JAVA -Xmx3G $ARGS nogui > $W/console.out 2>&1 < /dev/null &
PID=$!
echo $PID > $OUT/.pid
echo "$(date -u +%FT%TZ) started pid $PID in $W" >> $OUT/run.log
while ! grep -q 'Done (' $W/logs/latest.log 2>/dev/null; do
  sleep 5
  if ! kill -0 $PID 2>/dev/null; then echo "SERVER EXITED BEFORE DONE" >> $OUT/run.log; break; fi
  if [ $(( $(date +%s) - START )) -gt 900 ]; then echo "TIMEOUT waiting for Done" >> $OUT/run.log; kill $PID; break; fi
done
echo "startup seconds: $(( $(date +%s) - START ))" >> $OUT/run.log
# log excerpts
grep -iE 'Done \(|totw|Couldn.t load tag|missing following references|Failed to load|ERROR|Exception|Caused by' $W/logs/latest.log | grep -v 'rcon' | head -300 > $OUT/latest_log_excerpt.txt
grep -E 'Loading [0-9]+ mods|^\s+- [a-z0-9_]+ [0-9]' $W/logs/debug.log 2>/dev/null | head -60 > $OUT/mod_list_from_debug_log.txt
grep -E 'Found mod file|mod file .* of type' $W/logs/debug.log 2>/dev/null | head -40 >> $OUT/mod_list_from_debug_log.txt
cp $W/console.out $OUT/.console_full.out 2>/dev/null
if kill -0 $PID 2>/dev/null; then
  timeout 7200 python3 -I $S/tools/measure.py $W $OUT $COMBO $BL "${PHASES:-locate,towers,grid,biomes,coverage}" >> $OUT/run.log 2>&1
  echo "measure exit $?" >> $OUT/run.log
  python3 -I -c "
import sys; sys.path.insert(0,'$S/tools'); from mc import Rcon
p=dict(l.strip().split('=',1) for l in open('$W/server.properties') if '=' in l)
Rcon('127.0.0.1',int(p['rcon.port']),p['rcon.password']).cmd('stop')" 2>/dev/null
  for i in $(seq 60); do kill -0 $PID 2>/dev/null || break; sleep 2; done
  kill -0 $PID 2>/dev/null && kill $PID
fi
grep -iE 'totw|Couldn.t load tag|missing following references|Failed to load' $W/logs/latest.log | grep -viE 'rcon|forceload|locate' | head -200 > $OUT/totw_log_lines_full_run.txt
echo "$(date -u +%FT%TZ) finished" >> $OUT/run.log
