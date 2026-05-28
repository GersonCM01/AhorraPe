@echo off
powercfg /setactive 9fa856af-0421-4822-affd-6132f3507dd8
powershell -NoProfile -ExecutionPolicy Bypass -Command "Get-Process LeagueClient,LeagueClientUx,LeagueClientUxRender,RiotClientServices,RiotClientUx,RiotClientUxRender,Discord,steamwebhelper,Codex,msedgewebview2,HWiNFO64 -ErrorAction SilentlyContinue | ForEach-Object { try { $_.PriorityClass = 'BelowNormal' } catch {} }"
echo AhorraPe LoL 144 Controlado activado.
echo LoL: 144 Hz por VSync, CPU 65%%, boost apagado, graficos livianos.
echo Si HWiNFO pasa de 90C sostenido, avisa y lo bajo a modo 120/60 frio.
pause
