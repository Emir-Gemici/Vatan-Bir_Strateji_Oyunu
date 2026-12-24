@echo off
chcp 65001 >nul
setlocal
set "JAR=%~dp0vatan.jar"
if not exist "%JAR%" (
    for %%F in ("%~dp0vatan-*.jar") do set "JAR=%%~fF"
)
if not exist "%JAR%" (
    echo [HATA] vatan JAR dosyasi bulunamadi. Lutfen JAR ile ayni klasorde calistirin.
    pause
    exit /b 1
)
java -Dfile.encoding=UTF-8 -Djansi.mode=force --enable-native-access=ALL-UNNAMED -jar "%JAR%" %*
if errorlevel 1 pause
