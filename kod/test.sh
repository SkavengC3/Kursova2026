#!/bin/sh
# Компілює основний код і тести, після чого запускає автоматичні перевірки.
set -e
cd "$(dirname "$0")"

mkdir -p build/classes build/test-classes data
find src/main/java -name "*.java" > build/sources.txt
javac -encoding UTF-8 -d build/classes @build/sources.txt

find test/java -name "*.java" > build/test-sources.txt
javac -encoding UTF-8 -cp build/classes -d build/test-classes @build/test-sources.txt

java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
     -cp build/classes:build/test-classes ua.edu.fczi.ticketbooking.test.ApplicationSelfTest
