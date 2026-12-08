#!/usr/bin/env bash
# Usage: ./run_item.sh N   (N = 1..20, defense item number from table 8.2), same logic as run_item.bat
set -e
cd "$(dirname "$0")"
DIR=src/test/java/ru/edu/pr11/defense
SRC=src/main/java/ru/edu/pr11/BonusCalculator.java
if [ -z "$1" ]; then echo "Usage: ./run_item.sh N   where N = 1..20"; ls "$DIR"; exit 1; fi
N=$(printf "%02d" "$((10#$1))")
case "$N" in
  15)
    sed -i 's/p.kpiPercent() >= 80 ?/p.kpiPercent() > 80 ?/' "$SRC"
    echo "===== RED: p.kpiPercent() > 80 ====="; grep -n "kpiPercent() > 80 ?" "$SRC"
    mvn -B -ntp -q clean test -Dtest='Item15_*' || true
    sed -i 's/p.kpiPercent() > 80 ?/p.kpiPercent() >= 80 ?/' "$SRC"
    echo "===== GREEN: p.kpiPercent() >= 80 ====="; grep -n "kpiPercent() >= 80 ?" "$SRC"
    mvn -B -ntp clean test -Dtest='Item15_*' ;;
  17)
    mvn -B -ntp test
    ls target/surefire-reports
    cat target/surefire-reports/ru.edu.pr11.BonusCalculatorTest.txt ;;
  18|19|20)
    CLS=$(basename "$(ls $DIR/Item${N}_*.java)" .java)
    rm -rf out && mkdir -p out
    javac -encoding UTF-8 -d out $(find src/main/java -name "*.java") "$DIR/$CLS.java"
    java -cp out "ru.edu.pr11.defense.$CLS" ;;
  *)
    mvn -B -ntp test -Dtest="Item${N}_*" ;;
esac
