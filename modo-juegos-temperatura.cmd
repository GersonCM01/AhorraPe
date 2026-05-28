@echo off
powercfg /setactive 2421fc0e-8383-45f4-ad5f-b095e8efa914
powershell -NoProfile -ExecutionPolicy Bypass -Command "Get-Process Discord,Zoom,Spotify,SpotifyLauncher,RiotClientServices,brave,'WhatsApp.Root' -ErrorAction SilentlyContinue | ForEach-Object { try { $_.PriorityClass = 'BelowNormal' } catch {} }; Get-Process steamwebhelper -ErrorAction SilentlyContinue | ForEach-Object { try { $_.PriorityClass = 'Idle' } catch {} }"
echo AhorraPe Juegos Temperatura activado.
echo FPS cap PUBG: 60. CPU al 55%% para evitar 90C+.
pause
