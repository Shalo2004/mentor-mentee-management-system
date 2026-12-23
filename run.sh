#!/bin/sh
cd "$(dirname "$0")" && javac -encoding UTF-8 -d out src/mms/*.java && java -cp out mms.Main
