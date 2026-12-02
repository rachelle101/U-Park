#!/bin/sh
# Compiles the Java files and starts U PARK.   Usage:  sh run.sh
mkdir -p out
javac -d out $(find src -name "*.java") || exit 1
java -cp out upark.Main
