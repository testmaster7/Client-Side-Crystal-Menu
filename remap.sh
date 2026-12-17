set -e
python3 map.py "$1"
cd "$1"
java -XX:ActiveProcessorCount=3 -Xmx1300m -jar ../tr.jar mc.jar named.jar map.tiny official named --ignoreConflicts >log 2>&1
