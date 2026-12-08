#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
bash build.sh
mkdir -p 输出
java -cp apriori-serial.jar AprioriSerial ../1准备数据/transactions.txt 输出/result.txt 2500
