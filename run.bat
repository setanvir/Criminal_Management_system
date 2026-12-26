@echo off
cd /d "%~dp0"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-*") do if exist "%%~D\bin\java.exe" set "PATH=%%~D\bin;%PATH%"
for /d %%D in ("%ProgramFiles%\Java\jdk-*") do if exist "%%~D\bin\java.exe" set "PATH=%%~D\bin;%PATH%"
if not exist bin\com\crimemanagement\ui\MainApp.class (
  echo Compiled classes not found. Run compile.bat first.
  exit /b 1
)
where java >nul 2>nul
if errorlevel 1 (
  echo Java runtime not found. Install JDK 8 or newer and add it to PATH.
  exit /b 1
)
java -cp bin com.crimemanagement.ui.MainApp
