#!/usr/bin/env bash
set -eu
if [ "$#" = 0 ]; then set -- 1.21 1.21.{1..11} 26.1 26.1.1 26.1.2 26.2 26.3 26.4; fi
python3 prepare.py "$@"
mkdir -p deps/boot
javac -proc:none -cp deps/lib/loader.jar -d deps/boot tests/Check.java src/{Settings,Rollbacks}.java
java -ea -cp deps/boot dev.testmaster7.crystals.Check
for v in "$@"; do python3 build.py "$v"; done
if [[ ${SMOKE:-0} == 1 ]];then
 export PYTHONPATH="$PWD"
 python3 tests/runtime.py "$@"
 python3 tests/menus.py "$@"
 javac --release 21 -proc:none -cp 'deps/run/*' -d deps/boot tests/{Smoke,Link}.java
 for v in "$@";do bash tests/smoke.sh "$v";done
 bash tests/link.sh
fi
