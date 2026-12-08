@echo off
rem Usage: run_item.bat N   (N = 1..20, defense item number from table 8.2)
rem All 20 files live in src\test\java\ru\edu\pr11\defense (ItemNN_*.java), each is independent.
rem  1-17  JUnit test class ItemNN_*Test via Maven
rem  15    Red -> Green: temporarily breaks ">= 80" in BonusCalculator, runs the test, restores
rem  17    full mvn test + target\surefire-reports
rem  18-20 plain Java programs with main (javac, no Maven)
setlocal
cd /d "%~dp0"
set MVN=mvn
where mvn >nul 2>nul || set "MVN=D:\Tools\apache-maven\bin\mvn.cmd"
set DIR=src\test\java\ru\edu\pr11\defense
if "%~1"=="" (
  echo Usage: run_item.bat N   where N = 1..20
  dir /b %DIR%
  exit /b 1
)
set N=%~1
if "%N:~1%"=="" set N=0%N%
if "%N%"=="15" goto redgreen
if "%N%"=="17" goto maven
if "%N%"=="18" goto plain
if "%N%"=="19" goto plain
if "%N%"=="20" goto plain
call "%MVN%" -B -ntp test -Dtest=Item%N%_*
exit /b

:redgreen
set SRC=src\main\java\ru\edu\pr11\BonusCalculator.java
rem WriteAllText keeps UTF-8 without BOM and updates the file time, so Maven recompiles it
powershell -NoProfile -Command "$p=(Resolve-Path '%SRC%').Path; $t=[IO.File]::ReadAllText($p); [IO.File]::WriteAllText($p, $t.Replace('p.kpiPercent() >= 80 ?', 'p.kpiPercent() > 80 ?'))"
echo.
echo ===== RED: BonusCalculator uses  p.kpiPercent() ^> 80  (expected failure 15000 vs 5000) =====
findstr /c:"kpiPercent() > 80 ?" "%SRC%"
call "%MVN%" -B -ntp -q clean test -Dtest=Item15_*
powershell -NoProfile -Command "$p=(Resolve-Path '%SRC%').Path; $t=[IO.File]::ReadAllText($p); [IO.File]::WriteAllText($p, $t.Replace('p.kpiPercent() > 80 ?', 'p.kpiPercent() >= 80 ?'))"
echo.
echo ===== GREEN: restored  p.kpiPercent() ^>= 80 =====
findstr /c:"kpiPercent() >= 80 ?" "%SRC%"
call "%MVN%" -B -ntp clean test -Dtest=Item15_*
exit /b

:maven
call "%MVN%" -B -ntp test
echo.
echo ===== target\surefire-reports =====
dir /b target\surefire-reports
type target\surefire-reports\ru.edu.pr11.BonusCalculatorTest.txt
exit /b

:plain
set CLS=
for %%f in (%DIR%\Item%N%_*.java) do set CLS=%%~nf
if "%CLS%"=="" (
  echo Item %N% not found in %DIR%
  exit /b 1
)
if exist out rmdir /s /q out
mkdir out
for /r src\main\java %%f in (*.java) do echo %%f>>sources.txt
echo %DIR%\%CLS%.java>>sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
java -cp out ru.edu.pr11.defense.%CLS%
exit /b
