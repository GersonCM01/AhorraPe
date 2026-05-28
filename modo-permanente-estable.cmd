@echo off
powercfg /setactive adafdfb6-d7ba-4c83-b580-291936496c38
powershell -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File "%~dp0ahorrpe-thermal-startup.ps1"
echo AhorraPe Permanente Estable activado.
echo CPU 60%%, boost apagado, Game Mode y prioridades de juegos.
pause
