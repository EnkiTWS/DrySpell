@echo off
rem Builds the Dry Spell mod jar. Uses JAVA_HOME if set, otherwise the JDK path below.
cd /d "%~dp0"
if not defined JAVA_HOME set "JAVA_HOME=I:\Java Releases\jdk-25.0.5.1+2"
call gradlew.bat build > build-log.txt 2>&1
if errorlevel 1 (
  echo.
  echo BUILD FAILED - the details are in build-log.txt.
  pause
  exit /b 1
)
echo.
echo Built: %~dp0build\libs\dry-spell-1.0.0.jar
echo Copy it into your Prism 26.3 instance's mods folder.
pause
