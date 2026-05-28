@echo off
powercfg /setactive 42ab2808-8dbe-4842-b802-98cec770610a
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0set-refresh-rate.ps1" 60
echo AhorraPe Trabajo Frio activado.
echo CPU limitado fuerte para bajar temperatura en trabajo.
pause
