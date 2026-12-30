@echo off
setlocal
cd /d "%~dp0"
where py >nul 2>&1
if errorlevel 1 goto python
py -3 tools\build_local.py %*
exit /b %errorlevel%
:python
where python >nul 2>&1
if errorlevel 1 (
    echo Python 3 is required. Install it and reopen PowerShell.
    exit /b 1
)
python tools\build_local.py %*
exit /b %errorlevel%
