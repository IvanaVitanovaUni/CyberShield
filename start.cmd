@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin src\CyberShield.java
if errorlevel 1 goto end
java "-Djava.library.path=lib" -cp "bin;lib/*" CyberShield
:end
pause
