#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p target/classes
javac --release 11 -encoding UTF-8 -d target/classes AprioriCommon.java AprioriSerial.java
jar --create --file apriori-serial.jar -C target/classes .
