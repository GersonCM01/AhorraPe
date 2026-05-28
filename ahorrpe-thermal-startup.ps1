$workspace = Split-Path -Parent $MyInvocation.MyCommand.Path
$permanentPlan = 'adafdfb6-d7ba-4c83-b580-291936496c38'
$lolConfig = 'C:\Riot Games\League of Legends\Config\game.cfg'
$pubgConfig = Join-Path $env:LOCALAPPDATA 'TslGame\Saved\Config\WindowsNoEditor\GameUserSettings.ini'
$pubgEngine = Join-Path $env:LOCALAPPDATA 'TslGame\Saved\Config\WindowsNoEditor\Engine.ini'

powercfg /setactive $permanentPlan | Out-Null

$proc = '54533251-82be-4824-96c1-47b60b740d00'
$boost = 'be337238-0d82-4146-a960-4f3749d470c7'
$epp = '36687f9e-e3a5-4dbf-b1dc-15eb381c6863'
$cooling = '94d3a615-a899-4ac5-ae2b-e4d8f634367f'
powercfg /setacvalueindex $permanentPlan $proc PROCTHROTTLEMIN 5 | Out-Null
powercfg /setdcvalueindex $permanentPlan $proc PROCTHROTTLEMIN 5 | Out-Null
powercfg /setacvalueindex $permanentPlan $proc PROCTHROTTLEMAX 60 | Out-Null
powercfg /setdcvalueindex $permanentPlan $proc PROCTHROTTLEMAX 50 | Out-Null
powercfg /setacvalueindex $permanentPlan $proc $boost 0 | Out-Null
powercfg /setdcvalueindex $permanentPlan $proc $boost 0 | Out-Null
powercfg /setacvalueindex $permanentPlan $proc $epp 100 | Out-Null
powercfg /setdcvalueindex $permanentPlan $proc $epp 100 | Out-Null
powercfg /setacvalueindex $permanentPlan $proc $cooling 1 | Out-Null
powercfg /setdcvalueindex $permanentPlan $proc $cooling 1 | Out-Null
powercfg /setactive $permanentPlan | Out-Null

New-Item -Path 'HKCU:\Software\Microsoft\GameBar' -Force | Out-Null
New-ItemProperty -Path 'HKCU:\Software\Microsoft\GameBar' -Name 'AutoGameModeEnabled' -PropertyType DWord -Value 1 -Force | Out-Null
New-ItemProperty -Path 'HKCU:\Software\Microsoft\GameBar' -Name 'ShowStartupPanel' -PropertyType DWord -Value 0 -Force | Out-Null
New-ItemProperty -Path 'HKCU:\Software\Microsoft\GameBar' -Name 'UseNexusForGameBarEnabled' -PropertyType DWord -Value 0 -Force | Out-Null
New-Item -Path 'HKCU:\System\GameConfigStore' -Force | Out-Null
New-ItemProperty -Path 'HKCU:\System\GameConfigStore' -Name 'GameDVR_Enabled' -PropertyType DWord -Value 0 -Force | Out-Null
New-Item -Path 'HKCU:\Software\Microsoft\Windows\CurrentVersion\GameDVR' -Force | Out-Null
New-ItemProperty -Path 'HKCU:\Software\Microsoft\Windows\CurrentVersion\GameDVR' -Name 'AppCaptureEnabled' -PropertyType DWord -Value 0 -Force | Out-Null

$gpuKey = 'HKCU:\Software\Microsoft\DirectX\UserGpuPreferences'
New-Item -Path $gpuKey -Force | Out-Null
$highPerformanceApps = @(
  'C:\Riot Games\League of Legends\Game\League of Legends.exe',
  'C:\Program Files (x86)\Steam\steamapps\common\PUBG\TslGame\Binaries\Win64\TslGame.exe'
)
$powerSavingApps = @(
  'C:\Riot Games\League of Legends\LeagueClient.exe',
  'C:\Riot Games\League of Legends\LeagueClientUx.exe',
  'C:\Riot Games\League of Legends\LeagueClientUxRender.exe',
  'C:\Riot Games\Riot Client\RiotClientServices.exe',
  'C:\Program Files\BraveSoftware\Brave-Browser\Application\brave.exe',
  'C:\Program Files (x86)\Steam\steam.exe',
  'C:\Program Files (x86)\Steam\bin\cef\cef.win64\steamwebhelper.exe'
)

foreach ($path in $highPerformanceApps) {
  if (Test-Path -LiteralPath $path) {
    New-ItemProperty -Path $gpuKey -Name $path -PropertyType String -Value 'GpuPreference=2;' -Force | Out-Null
  }
}

foreach ($path in $powerSavingApps) {
  if (Test-Path -LiteralPath $path) {
    New-ItemProperty -Path $gpuKey -Name $path -PropertyType String -Value 'GpuPreference=1;' -Force | Out-Null
  }
}

if (Test-Path -LiteralPath $lolConfig) {
  attrib -R $lolConfig
  $text = Get-Content -Raw -LiteralPath $lolConfig
  $replacements = @{
    'WaitForVerticalSync=\d+' = 'WaitForVerticalSync=1'
    'ShowGodray=\d+' = 'ShowGodray=0'
    'HideEyeCandy=\d+' = 'HideEyeCandy=1'
    'EnableHUDAnimations=\d+' = 'EnableHUDAnimations=0'
    'GraphicsSlider=\d+' = 'GraphicsSlider=0'
    'CharacterQuality=\d+' = 'CharacterQuality=1'
    'EnvironmentQuality=\d+' = 'EnvironmentQuality=0'
    'EffectsQuality=\d+' = 'EffectsQuality=0'
    'ShadowQuality=\d+' = 'ShadowQuality=0'
    'ShadowsEnabled=\d+' = 'ShadowsEnabled=0'
    'EnableParticleOptimizations=\d+' = 'EnableParticleOptimizations=1'
    'FrameCapType=\d+' = 'FrameCapType=6'
  }
  foreach ($pattern in $replacements.Keys) {
    if ($text -match $pattern) {
      $text = $text -replace $pattern, $replacements[$pattern]
    }
  }
  Set-Content -LiteralPath $lolConfig -Value $text -Encoding ASCII
  attrib +R $lolConfig
}

if (Test-Path -LiteralPath $pubgConfig) {
  attrib -R $pubgConfig
  $text = Get-Content -Raw -LiteralPath $pubgConfig
  $text = $text -replace 'LobbyFrameRateLimitType=\w+', 'LobbyFrameRateLimitType=Customizable'
  $text = $text -replace 'InGameFrameRateLimitType=\w+', 'InGameFrameRateLimitType=Customizable'
  $text = $text -replace 'InGameCustomFrameRateLimit=\d+(\.\d+)?', 'InGameCustomFrameRateLimit=144.000000'
  $text = $text -replace 'FrameRateLimit=\d+(\.\d+)?', 'FrameRateLimit=144.000000'
  $text = $text -replace 'sg\.ResolutionQuality=\d+(\.\d+)?', 'sg.ResolutionQuality=80.000000'
  $text = $text -replace 'sg\.ViewDistanceQuality=\d+', 'sg.ViewDistanceQuality=0'
  $text = $text -replace 'sg\.TextureQuality=\d+', 'sg.TextureQuality=0'
  $text = $text -replace 'sg\.EffectsQuality=\d+', 'sg.EffectsQuality=0'
  $text = $text -replace 'sg\.FoliageQuality=\d+', 'sg.FoliageQuality=0'
  Set-Content -LiteralPath $pubgConfig -Value $text -Encoding ASCII
  attrib +R $pubgConfig
}

if (Test-Path -LiteralPath $pubgEngine) {
  attrib -R $pubgEngine
  $text = Get-Content -Raw -LiteralPath $pubgEngine
  if ($text -match 't\.MaxFPS=\d+') {
    $text = $text -replace 't\.MaxFPS=\d+', 't.MaxFPS=144'
  } elseif ($text -match '\[SystemSettings\]') {
    $text = $text -replace '\[SystemSettings\]', "[SystemSettings]`r`nt.MaxFPS=144"
  }
  Set-Content -LiteralPath $pubgEngine -Value $text -Encoding ASCII
  attrib +R $pubgEngine
}

$watcher = Join-Path $workspace 'ahorrpe-priority-watcher.ps1'
if (Test-Path -LiteralPath $watcher) {
  $watcherPattern = [regex]::Escape($watcher)
  $alreadyRunning = Get-CimInstance Win32_Process -Filter "Name = 'powershell.exe'" -ErrorAction SilentlyContinue |
    Where-Object { $_.CommandLine -match $watcherPattern }

  if (-not $alreadyRunning) {
    Start-Process powershell.exe -WindowStyle Hidden -ArgumentList @('-NoProfile','-ExecutionPolicy','Bypass','-File',"`"$watcher`"")
  }
}
