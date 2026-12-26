@echo off
setlocal
cd /d "%~dp0"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-*") do if exist "%%~D\bin\javac.exe" set "PATH=%%~D\bin;%PATH%"
for /d %%D in ("%ProgramFiles%\Java\jdk-*") do if exist "%%~D\bin\javac.exe" set "PATH=%%~D\bin;%PATH%"

where javac >nul 2>nul
if errorlevel 1 (
  echo JDK compiler not found. Install JDK 8 or newer and add it to PATH.
  exit /b 1
)

if not exist bin mkdir bin
javac -encoding UTF-8 -source 8 -target 8 -sourcepath src -d bin src\com\crimemanagement\ui\MainApp.java
if errorlevel 1 (
  echo Compilation failed.
  exit /b 1
)
if not exist bin\com\crimemanagement\assets mkdir bin\com\crimemanagement\assets
copy /Y src\com\crimemanagement\assets\criminal-management-system-logo.png bin\com\crimemanagement\assets\criminal-management-system-logo.png >nul
if errorlevel 1 (
  echo Logo resource packaging failed.
  exit /b 1
)
jar cfe CrimeManagementJava-BirthDate-Logo.jar com.crimemanagement.ui.MainApp -C bin .
if errorlevel 1 (
  echo Packaging failed.
  exit /b 1
)
echo Build successful: CrimeManagementJava-BirthDate-Logo.jar
