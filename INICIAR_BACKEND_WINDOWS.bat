@echo off
setlocal
if not "%~2"=="" goto usage
if not "%~1"=="" if not "%~1"=="--demo" goto usage
cd /d "%~dp0backend"
if not exist .venv\Scripts\python.exe (
    where py >nul 2>&1
    if errorlevel 1 (python -m venv .venv) else (py -3 -m venv .venv)
    if errorlevel 1 goto fail
)
set "PY=.venv\Scripts\python.exe"
fc /b requirements.txt .venv\installed.txt >nul 2>&1
if errorlevel 1 (
    "%PY%" -m pip install -r requirements.txt
    if errorlevel 1 goto fail
    copy /y requirements.txt .venv\installed.txt >nul
)
if not exist .env (
    "%PY%" configure.py
    if errorlevel 1 goto fail
)
if "%~1"=="--demo" (
    "%PY%" setup_db.py --demo
) else (
    "%PY%" setup_db.py
)
if errorlevel 1 goto fail
"%PY%" main.py
if not errorlevel 1 exit /b 0
:fail
echo Comprueba Python, MariaDB, backend\.env y el README.
pause
exit /b 1

:usage
echo Uso: INICIAR_BACKEND_WINDOWS.bat [--demo]
exit /b 2
