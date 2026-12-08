@echo off
setlocal
where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java 21 or newer was not found. Install a JDK and add java to PATH.
  pause
  exit /b 1
)
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do set JAVA_VERSION=%%v
echo Starting FIREWALLX (Java %JAVA_VERSION%)...
if exist mvnw.cmd (
  call mvnw.cmd spring-boot:run
) else (
  where mvn >nul 2>nul
  if errorlevel 1 (
    echo ERROR: Maven Wrapper is unavailable and mvn was not found.
    pause
    exit /b 1
  )
  call mvn spring-boot:run
)
if errorlevel 1 (
  echo.
  echo FIREWALLX failed to start. Review the Maven output above.
  pause
)
endlocal
