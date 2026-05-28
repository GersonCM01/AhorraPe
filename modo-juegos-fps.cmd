@echo off
powercfg /setactive 9a46e892-d2d6-4834-b306-dd6a2a2bc226
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0set-refresh-rate.ps1" 144
echo AhorraPe Juegos FPS activado.
echo CPU al 100%% y boost permitido para jugar.
pause
