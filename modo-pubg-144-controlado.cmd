@echo off
powercfg /setactive a75d822b-95eb-473f-8eea-8a86c54c4a7f
powershell -NoProfile -ExecutionPolicy Bypass -Command "Get-Process Discord,Zoom,Spotify,SpotifyLauncher,RiotClientServices,brave,'WhatsApp.Root',steamwebhelper,Codex,msedgewebview2,HWiNFO64 -ErrorAction SilentlyContinue | ForEach-Object { try { $_.PriorityClass = 'BelowNormal' } catch {} }"
echo AhorraPe PUBG 144 Controlado activado.
echo PUBG cap: 144 FPS. CPU 85%% con boost eficiente.
echo Si HWiNFO pasa de 90C sostenido, usa modo-juegos-temperatura.cmd.
pause
