@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out src\mms\*.java && java -cp out mms.Main
