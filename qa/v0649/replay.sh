#!/bin/bash
# Runs independently of Android SDK. Pass --sweep to test 253 landing inputs per takeoff.
set -euo pipefail
cd "$(dirname "$0")/../.."
root=$PWD
out="$root/build/replay649"
mkdir -p "$out"
compile=(javac)
if [[ -n "${ECJ:-}" ]]; then compile=(java -jar "$ECJ" -17 -proc:none -nowarn); fi
"${compile[@]}" -encoding UTF-8 -d "$out" src/studio/cloudhopper/game/{Checkpoint,Flight,Departure,Pilot,Lens,SceneFrame,Calls,Journal,Daylight,CallTiming,DayRoute,Daily,Special,Nightfall}.java qa/v0649/*.java
cd "$out"
java -Xmx384m -cp . studio.cloudhopper.game.Matched "$root/qa/v0649" > matched.txt
if [[ "${1:-}" == --sweep ]]; then
  for seed in 0 12 24; do java -Xmx384m -cp . studio.cloudhopper.game.Sweep "$seed"; done
  awk 'FNR>1 {n[$3]++; loss[$3]+=$6} END {for(i=0;i<2;i++)print "previous="i, "lost",loss[i],"of",n[i]; if(n[0]!=71599 || n[1]!=71599 || loss[1]!=25719 || loss[0]>3447)exit 1}' sweep0 sweep12 sweep24
fi
