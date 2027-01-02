#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
d=$(mktemp -d)
trap 'rm -rf "$d"' EXIT
src=src/studio/cloudhopper/game
javac -encoding UTF-8 -d "$d" "$src"/{Checkpoint,Flight,Departure,Pilot,Lens,SceneFrame,Calls,Journal,Daylight,CallTiming,DayRoute,Daily,Special,Expedition,Nightfall}.java qa/v0649/Fork.java qa/v0652/*.java
java -Xmx320m -cp "$d" studio.cloudhopper.game.ShoreWindow
java -Xmx320m -cp "$d" studio.cloudhopper.game.RoadTest
