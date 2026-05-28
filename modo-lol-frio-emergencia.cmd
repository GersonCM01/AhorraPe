@echo off
powercfg /setactive 35b726a3-ce57-41c3-9180-0a576a96eb90
powershell -NoProfile -ExecutionPolicy Bypass -Command "$cfg='C:\Riot Games\League of Legends\Config\game.cfg'; attrib -R $cfg; $text=Get-Content -Raw -LiteralPath $cfg; $text=$text -replace 'WaitForVerticalSync=\d+','WaitForVerticalSync=1'; $text=$text -replace 'FrameCapType=\d+','FrameCapType=3'; $text=$text -replace 'GraphicsSlider=\d+','GraphicsSlider=0'; $text=$text -replace 'CharacterQuality=\d+','CharacterQuality=0'; $text=$text -replace 'EnvironmentQuality=\d+','EnvironmentQuality=0'; $text=$text -replace 'EffectsQuality=\d+','EffectsQuality=0'; $text=$text -replace 'ShadowQuality=\d+','ShadowQuality=0'; $text=$text -replace 'ShadowsEnabled=\d+','ShadowsEnabled=0'; Set-Content -LiteralPath $cfg -Value $text -Encoding ASCII; attrib +R $cfg; Get-Process LeagueClient,LeagueClientUx,LeagueClientUxRender,RiotClientServices,RiotClientUx,RiotClientUxRender,Discord,steamwebhelper,Codex,msedgewebview2,HWiNFO64 -ErrorAction SilentlyContinue | ForEach-Object { try { $_.PriorityClass = 'BelowNormal' } catch {} }"
echo AhorraPe LoL Frio Emergencia activado.
echo CPU 55%%, boost apagado, graficos LoL al minimo.
echo Usa esto solo si HWiNFO pasa de 90C sostenido.
echo Puede requerir reiniciar LoL para aplicar el cap.
pause
