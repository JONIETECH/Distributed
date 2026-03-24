@echo off
REM Start a TestSequencer instance
REM Usage: start-instance.bat [groupName] [sequencerHost] [sequencerPort] [instanceName]
setlocal enabledelayedexpansion
cd /d "%~dp0src"

set groupName=TestGroup
set sequencerHost=localhost
set sequencerPort=1099
set instanceName=TestSequencer

if not "%1"=="" set groupName=%1
if not "%2"=="" set sequencerHost=%2
if not "%3"=="" set sequencerPort=%3
if not "%4"=="" set instanceName=%4

echo Starting %instanceName% in group %groupName%...
echo Connecting to sequencer at %sequencerHost%:%sequencerPort%
java TestSequencer !groupName! !sequencerHost! !sequencerPort! !instanceName!
pause

