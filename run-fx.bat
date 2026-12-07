// Criado inteiramente por IA para apresentação rapida.

@echo off
cd /d "%~dp0"

echo Compilando Deck Dungeons...

if not exist out-fx mkdir out-fx

powershell -NoProfile -Command "$arquivos = Get-ChildItem -Path core,jogo,ui -Recurse -Filter *.java; javac --module-path 'javafx-sdk/lib' --add-modules javafx.controls,javafx.graphics -encoding UTF-8 -d out-fx $arquivos.FullName; exit $LASTEXITCODE"

if errorlevel 1 (
    echo Erro durante a compilacao.
    pause
    exit /b 1
)

echo Iniciando Deck Dungeons...

java --module-path "javafx-sdk/lib" --add-modules javafx.controls,javafx.graphics -cp "out-fx;." ui.MainFX

pause