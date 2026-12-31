@echo off
setlocal
cd /d "%~dp0"
set "JDK=%JAVA_HOME%"
if not exist "%JDK%\bin\javac.exe" set "JDK=%ProgramFiles%\Android\Android Studio\jbr"
if exist "%JDK%\bin\javac.exe" set "PATH=%JDK%\bin;%PATH%"
javac --release 17 -encoding UTF-8 -d build -sourcepath src src\Main.java
if errorlevel 1 goto erreur
java -cp build Main
if errorlevel 1 goto erreur
exit /b 0
:erreur
echo Verifiez que le JDK 17 ou plus recent est installe.
pause
