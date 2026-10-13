@echo off
setlocal
set "URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.11/apache-maven-3.9.11-bin.zip"
set "D=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.11"
set "M=%D%\apache-maven-3.9.11\bin\mvn.cmd"
if not exist "%M%" (
 if not exist "%D%" mkdir "%D%"
 powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop';Invoke-WebRequest -UseBasicParsing -Uri '%URL%' -OutFile '%D%\maven.zip';Expand-Archive -Force '%D%\maven.zip' '%D%';Remove-Item '%D%\maven.zip'"
 if errorlevel 1 exit /b 1
)
call "%M%" %*
exit /b %ERRORLEVEL%
