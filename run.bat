@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
(for /r core %%f in (*.java) do @echo "%%f"
 for /r jogo %%f in (*.java) do @echo "%%f"
 for /r testes %%f in (*.java) do @echo "%%f") > fontes.tmp
javac --release 17 -encoding UTF-8 -Xlint:all -d out @fontes.tmp
set RESULTADO=%ERRORLEVEL%
del fontes.tmp
if not "%RESULTADO%"=="0" exit /b %RESULTADO%
java -cp out core.Main %*
