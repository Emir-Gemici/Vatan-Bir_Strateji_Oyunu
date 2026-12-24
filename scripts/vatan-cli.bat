@echo off
chcp 65001 >nul
call "%~dp0vatan.bat" --cli %*
