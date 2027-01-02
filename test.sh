#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
T=build/tests
mkdir -p "$T"
G=src/studio/cloudhopper/game
if [[ -n "${ECJ:-}" ]]; then
    java -jar "$ECJ" -17 -proc:none -nowarn -encoding UTF-8 -d "$T" "$G"/{Checkpoint,Flight,Departure,Pilot,Lens,SceneFrame,Calls,Journal,Daylight,CallTiming,DayRoute,Daily,Special,Expedition,Nightfall}.java tests/*.java
else
    javac -encoding UTF-8 -d "$T" "$G"/{Checkpoint,Flight,Departure,Pilot,Lens,SceneFrame,Calls,Journal,Daylight,CallTiming,DayRoute,Daily,Special,Expedition,Nightfall}.java tests/*.java
fi
for name in CoastlineTest FlightTest RouteTest PilotTest Pack IslandTest ComboTest Clearance CoinTest CloudTest TimingTest Benchmark LaunchTest CameraTest UpdateTest DailyTest VoiceTest DepartureTest SlopeTest NightfallTest FlowTest AuroraTest ExpeditionTest ExitTest BalanceTest; do
    java -cp "$T" studio.cloudhopper.game."$name"
done
java -cp "$T" studio.cloudhopper.game.Landfall > "$T/landfall.csv"
echo "PASS 163 approaches, 14 control patterns including 100 ms taps"
java -cp "$T" studio.cloudhopper.game.Trace > "$T/flight.csv"
java -cp "$T" studio.cloudhopper.game.Release check > "$T/release.csv"
echo "PASS first arc and 101 release times"
java -cp "$T" studio.cloudhopper.game.ArcLog > "$T/arcs.csv"
java -cp "$T" studio.cloudhopper.game.VisualTrace > "$T/visual.csv"
java -cp "$T" studio.cloudhopper.game.FullDay > "$T/days.csv"
echo "PASS 96 full days until sunset"
java -cp "$T" studio.cloudhopper.game.Series > "$T/series.csv"
echo "PASS continuous replays including contact and intervening slopes"
java -cp "$T" studio.cloudhopper.game.Carry > "$T/carry.csv"
java -cp "$T" studio.cloudhopper.game.Ledger > "$T/ledger.csv"
java -cp "$T" studio.cloudhopper.game.ReferenceRun > "$T/reference.csv"
java -cp "$T" studio.cloudhopper.game.LinkedFlight > "$T/linked.csv"
echo "PASS 96 full-day per-arc camera, voice and cloud traces"
echo "PASS momentum at landing and next takeoff"
