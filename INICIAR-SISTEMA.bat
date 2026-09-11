@echo off
setlocal
chcp 65001 >nul
title Torrefacao 2026
cd /d "%~dp0"

echo.
echo ========================================
echo        TORREFACAO 2026 - INICIAR
echo ========================================
echo.

powershell -NoProfile -Command "try { $resposta = Invoke-WebRequest -UseBasicParsing 'http://localhost:8080/api/health' -TimeoutSec 2; if ($resposta.Content.Trim() -eq 'OK') { exit 0 } } catch {}; exit 1" >nul 2>&1
if not errorlevel 1 (
    echo O sistema ja esta funcionando.
    start "" "http://localhost:8080/"
    echo O painel foi aberto no navegador.
    timeout /t 3 >nul
    exit /b 0
)

if not exist ".env" (
    echo ERRO: o arquivo .env nao foi encontrado.
    echo Copie .env.example para .env e informe a senha do banco.
    echo.
    pause
    exit /b 1
)

if exist "C:\Program Files\Java\jdk-23\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-23"
) else if exist "C:\Program Files\Java\jdk-21\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-21"
)

where java >nul 2>&1
if errorlevel 1 (
    echo ERRO: Java nao foi encontrado.
    echo Instale o JDK 21 ou configure o JAVA_HOME.
    echo.
    pause
    exit /b 1
)

where docker >nul 2>&1
if errorlevel 1 (
    echo ERRO: Docker nao foi encontrado.
    echo Instale e abra o Docker Desktop antes de tentar novamente.
    echo.
    pause
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
    echo ERRO: o Docker Desktop nao esta iniciado.
    echo Abra o Docker Desktop, espere ele carregar e execute este arquivo novamente.
    echo.
    pause
    exit /b 1
)

echo [1/3] Preparando o PostgreSQL...
docker inspect torrefacao-db >nul 2>&1
if not errorlevel 1 (
    docker start torrefacao-db >nul 2>&1
) else (
    docker compose up -d
    if errorlevel 1 (
        echo.
        echo ERRO: nao foi possivel iniciar o PostgreSQL.
        echo Verifique se a porta 5432 esta livre e se a senha do .env esta correta.
        echo.
        pause
        exit /b 1
    )
)

echo [2/3] Iniciando a aplicacao...
echo [3/3] O navegador abrira automaticamente quando o sistema estiver pronto.
echo.
echo IMPORTANTE: mantenha esta janela aberta durante a apresentacao.
echo Para encerrar o sistema, pressione Ctrl+C.
echo.

start "" /b powershell -NoProfile -WindowStyle Hidden -Command "$ProgressPreference='SilentlyContinue'; for ($i = 0; $i -lt 90; $i++) { Start-Sleep -Seconds 1; try { $r = Invoke-WebRequest -UseBasicParsing 'http://localhost:8080/api/health' -TimeoutSec 2; if ($r.Content.Trim() -eq 'OK') { Start-Process 'http://localhost:8080/'; break } } catch {} }"

call .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"

echo.
echo A aplicacao foi encerrada.
pause
endlocal
