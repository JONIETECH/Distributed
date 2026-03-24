@echo off
REM Start the Sequencer Server
echo Starting Sequencer Server...
cd /d "%~dp0src"
java SequencerServer %1
pause

