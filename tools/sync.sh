#!/bin/bash
# copy result files (no jars, no server files, no world data) into results repo
S=/tmp/claude-0/s/553763801138/scratchpad; R=$(cat $S/repo_path)
for c in "$@"; do
  mkdir -p $R/data/$c
  for f in locate_structures.csv located_towers_verified.csv grid_cells_6000.csv biome_locate.csv coverage_matrix.csv rcon_commands.log mods_sha256.txt; do
    [ -f $S/results/$c/$f ] && cp $S/results/$c/$f $R/data/$c/
  done
  W=$(cat $S/results/$c/.serverdir)
  { echo "# startup and Towers-related log lines (trimmed)"; grep -E 'Done \(|totw|Couldn.t load tag|missing following references|Failed to load|Caused by|Exception|/ERROR\]' $W/logs/latest.log | grep -vE 'LocateCommand|Rcon:|Yggdrasil|authlib|minecraftservices|UnknownHost' | head -150; } > $R/data/$c/log_excerpt.txt
  { echo "# mods loaded (from logs/debug.log or latest.log)"; grep -hE 'Found valid mod file .*mods|Found mod file "[^"]+\.jar" \[locator: \{mods folder' $W/logs/debug.log $W/logs/latest.log 2>/dev/null | sed -E 's#/tmp/tmp\.[A-Za-z0-9]+#<serverdir>#g' | sed -E "s/^\[[^]]*\] //" | sort -u; grep -hA1 'Found mod file' $W/logs/latest.log | grep -E '^\s+.*\([a-z_]+\)$' | sort -u; } > $R/data/$c/mods_loaded.txt
  sed -i -E 's#/tmp/tmp\.[A-Za-z0-9]+#<serverdir>#g' $R/data/$c/log_excerpt.txt
  grep -E 'started|startup|finished|exit|TIMEOUT|EXITED' $S/results/$c/run.log | sed -E 's#/tmp/tmp\.[A-Za-z0-9]+#<serverdir>#g' > $R/data/$c/run_timeline.txt
done
