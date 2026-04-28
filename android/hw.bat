@REM @echo off
@REM echo "Print Activity Stack"
@REM pause
@REM adb shell dumpsys activity | findstr "Run"
adb shell dumpsys activity | findstr "cmp=com.sisyphe.mobile"