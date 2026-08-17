#!/bin/sh
# Компілює та запускає термінальний застосунок системи бронювання квитків.
set -e
cd "$(dirname "$0")"

mkdir -p build/classes
find src/main/java -name "*.java" > build/sources.txt
javac -encoding UTF-8 -d build/classes @build/sources.txt

java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
     -cp build/classes ua.edu.fczi.ticketbooking.app.Main
