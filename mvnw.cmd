@REM Maven Wrapper for Windows
@REM Downloads Maven automatically if not installed

@echo off
setlocal

@REM Auto-detect JAVA_HOME if not set
if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-17" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-17"
    )
)

set MAVEN_VERSION=3.9.6
set MAVEN_HOME=%USERPROFILE%\.m2\wrapper\apache-maven-%MAVEN_VERSION%
set MAVEN_ZIP=%USERPROFILE%\.m2\wrapper\apache-maven-%MAVEN_VERSION%-bin.zip
set MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip

if exist "%MAVEN_HOME%\bin\mvn.cmd" goto runMaven

echo Maven not found. Downloading Maven %MAVEN_VERSION%...
if not exist "%USERPROFILE%\.m2\wrapper" mkdir "%USERPROFILE%\.m2\wrapper"

powershell -Command "Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%MAVEN_ZIP%'"
if %ERRORLEVEL% neq 0 (
    echo Failed to download Maven. Please check your internet connection.
    exit /b 1
)

echo Extracting Maven...
powershell -Command "Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%USERPROFILE%\.m2\wrapper' -Force"
if %ERRORLEVEL% neq 0 (
    echo Failed to extract Maven.
    exit /b 1
)

del "%MAVEN_ZIP%" 2>nul
echo Maven %MAVEN_VERSION% installed successfully.

:runMaven
"%MAVEN_HOME%\bin\mvn.cmd" %*
