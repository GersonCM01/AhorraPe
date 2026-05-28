$backgroundProcesses = @(
  'LeagueClient',
  'LeagueClientUx',
  'LeagueClientUxRender',
  'RiotClientServices',
  'RiotClientUx',
  'RiotClientUxRender',
  'Discord',
  'steamwebhelper',
  'Codex',
  'codex',
  'msedgewebview2',
  'HWiNFO64',
  'brave',
  'WhatsApp.Root',
  'Spotify',
  'SpotifyLauncher',
  'Zoom'
)

$gameProcesses = @(
  'League of Legends',
  'TslGame'
)

$fallbackPlan = 'adafdfb6-d7ba-4c83-b580-291936496c38'
$allowedPlans = @(
  'adafdfb6-d7ba-4c83-b580-291936496c38', # AhorraPe Permanente Estable
  '42ab2808-8dbe-4842-b802-98cec770610a', # AhorraPe Trabajo Frio
  '9fa856af-0421-4822-affd-6132f3507dd8', # AhorraPe LoL 144 Controlado
  '35b726a3-ce57-41c3-9180-0a576a96eb90', # AhorraPe LoL Frio Emergencia
  '3581e64a-c1dd-453a-b13d-a9c374b2393e', # AhorraPe PUBG 144 Fresco 85C
  '366b2c52-8703-457c-808f-d5994c5699d8', # AhorraPe PUBG 120 Seguro 85C
  '2421fc0e-8383-45f4-ad5f-b095e8efa914'  # AhorraPe Juegos Temperatura
)

while ($true) {
  try {
    $activePlanText = powercfg /getactivescheme
    $activePlan = ([regex]::Match(($activePlanText -join ' '), '[0-9a-fA-F-]{36}')).Value

    if ($activePlan -and ($allowedPlans -notcontains $activePlan)) {
      powercfg /setactive $fallbackPlan | Out-Null
    }
  } catch {}

  foreach ($name in $backgroundProcesses) {
    Get-Process -Name $name -ErrorAction SilentlyContinue | ForEach-Object {
      try {
        if ($_.PriorityClass -ne 'BelowNormal' -and $_.PriorityClass -ne 'Idle') {
          $_.PriorityClass = 'BelowNormal'
        }
      } catch {}
    }
  }

  foreach ($name in $gameProcesses) {
    Get-Process -Name $name -ErrorAction SilentlyContinue | ForEach-Object {
      try {
        if ($_.PriorityClass -ne 'AboveNormal') {
          $_.PriorityClass = 'AboveNormal'
        }
      } catch {}
    }
  }

  Start-Sleep -Seconds 20
}
