@echo off
title Montador de PC
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
  echo Java nao encontrado. Instale o JDK 21 ou mais novo.
  pause
  exit /b 1
)
where npm >nul 2>nul
if errorlevel 1 (
  echo Node.js nao encontrado. Instale o Node 22 ou mais novo.
  pause
  exit /b 1
)
netstat -ano | findstr /r /c:":8080 .*:0 " >nul
if not errorlevel 1 (
  echo A porta 8080 ja esta em uso. Feche o outro projeto com Ctrl+C e tente de novo.
  pause
  exit /b 1
)
docker info >nul 2>nul
if errorlevel 1 (
  echo O Docker nao esta rodando. Abra o Docker Desktop, espere ele ligar e tente de novo.
  pause
  exit /b 1
)
echo Ligando o banco de dados e o correio de teste. Na primeira vez eles sao baixados e demora mais...
docker compose up -d --wait
if errorlevel 1 (
  echo O banco ou o correio de teste nao ligou. A mensagem do Docker esta logo acima.
  pause
  exit /b 1
)
set SPRING_PROFILES_ACTIVE=postgres
echo Conferindo as bibliotecas da tela...
pushd frontend
call npm install --no-audit --no-fund || (popd & pause & exit /b 1)
popd
echo Preparando a tela...
pushd frontend
call npm run build || (popd & pause & exit /b 1)
popd

echo Ligando o projeto. O navegador abre sozinho em http://localhost:8080
echo Os codigos por e-mail aparecem em http://localhost:8025
echo Para parar, aperte Ctrl+C nesta janela.
start "" /min powershell -NoProfile -Command "for ($i=0; $i -lt 180; $i++) { try { Invoke-WebRequest -UseBasicParsing http://localhost:8080/api/pecas | Out-Null; Start-Process http://localhost:8080; break } catch { Start-Sleep 1 } }"
call mvnw.cmd spring-boot:run
pause
