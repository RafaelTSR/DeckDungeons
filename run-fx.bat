@rem Compila e executa a interface gráfica.

@echo off
cd /d "%~dp0"

echo Compilando Deck Dungeons...

if not exist "javafx-sdk\lib\javafx.controls.jar" (
    echo JavaFX SDK nao encontrado.
    pause
    exit /b 1
)

if not exist out-fx mkdir out-fx

powershell -NoProfile -Command "$arquivos = Get-ChildItem -Path core,jogo,ui -Recurse -Filter *.java; javac --module-path 'javafx-sdk/lib' --add-modules javafx.controls,javafx.graphics,javafx.media -encoding UTF-8 -d out-fx $arquivos.FullName; exit $LASTEXITCODE"

if errorlevel 1 (
    echo Erro durante a compilacao.
    pause
    exit /b 1
)

echo Iniciando Deck Dungeons...

java --enable-native-access=javafx.graphics,javafx.media --module-path "javafx-sdk/lib" --add-modules javafx.controls,javafx.graphics,javafx.media -cp "out-fx;." ui.MainFX

pause