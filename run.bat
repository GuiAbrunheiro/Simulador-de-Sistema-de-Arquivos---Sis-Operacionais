@echo off
chcp 65001 > nul
if not exist out mkdir out
javac -encoding UTF-8 -d out src\simulador\*.java
if errorlevel 1 (
    echo Erro ao compilar o projeto.
    pause
    exit /b 1
)
java -Dfile.encoding=UTF-8 -cp out simulador.Main
pause
