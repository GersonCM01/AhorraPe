param(
  [Parameter(Mandatory = $true)]
  [int]$RefreshRate
)

$signature = @"
using System;
using System.Runtime.InteropServices;

public class DisplayRefreshRate {
  public const int ENUM_CURRENT_SETTINGS = -1;
  public const int DISPLAY_DEVICE_ACTIVE = 0x1;
  public const int DISPLAY_DEVICE_PRIMARY_DEVICE = 0x4;

  [StructLayout(LayoutKind.Sequential, CharSet = CharSet.Ansi)]
  public struct DISPLAY_DEVICE {
    public int cb;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 32)]
    public string DeviceName;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 128)]
    public string DeviceString;
    public int StateFlags;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 128)]
    public string DeviceID;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 128)]
    public string DeviceKey;
  }

  [StructLayout(LayoutKind.Sequential, CharSet = CharSet.Ansi)]
  public struct DEVMODE {
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 32)]
    public string dmDeviceName;
    public short dmSpecVersion;
    public short dmDriverVersion;
    public short dmSize;
    public short dmDriverExtra;
    public int dmFields;
    public int dmPositionX;
    public int dmPositionY;
    public int dmDisplayOrientation;
    public int dmDisplayFixedOutput;
    public short dmColor;
    public short dmDuplex;
    public short dmYResolution;
    public short dmTTOption;
    public short dmCollate;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 32)]
    public string dmFormName;
    public short dmLogPixels;
    public int dmBitsPerPel;
    public int dmPelsWidth;
    public int dmPelsHeight;
    public int dmDisplayFlags;
    public int dmDisplayFrequency;
    public int dmICMMethod;
    public int dmICMIntent;
    public int dmMediaType;
    public int dmDitherType;
    public int dmReserved1;
    public int dmReserved2;
    public int dmPanningWidth;
    public int dmPanningHeight;
  }

  [DllImport("user32.dll", CharSet = CharSet.Ansi)]
  public static extern bool EnumDisplayDevices(string lpDevice, uint iDevNum, ref DISPLAY_DEVICE lpDisplayDevice, uint dwFlags);

  [DllImport("user32.dll", CharSet = CharSet.Ansi)]
  public static extern int EnumDisplaySettings(string deviceName, int modeNum, ref DEVMODE devMode);

  [DllImport("user32.dll", CharSet = CharSet.Ansi)]
  public static extern int ChangeDisplaySettings(ref DEVMODE devMode, int flags);
}
"@

Add-Type -TypeDefinition $signature -ErrorAction SilentlyContinue

$deviceName = $null
for ($i = 0; $i -lt 16; $i++) {
  $device = New-Object DisplayRefreshRate+DISPLAY_DEVICE
  $device.cb = [Runtime.InteropServices.Marshal]::SizeOf($device)
  $found = [DisplayRefreshRate]::EnumDisplayDevices($null, [uint32]$i, [ref]$device, 0)

  if (-not $found) {
    break
  }

  $isActive = ($device.StateFlags -band [DisplayRefreshRate]::DISPLAY_DEVICE_ACTIVE) -ne 0
  $isPrimary = ($device.StateFlags -band [DisplayRefreshRate]::DISPLAY_DEVICE_PRIMARY_DEVICE) -ne 0

  if ($isActive -and $isPrimary) {
    $deviceName = $device.DeviceName
    break
  }
}

$currentMode = New-Object DisplayRefreshRate+DEVMODE
$currentMode.dmSize = [Runtime.InteropServices.Marshal]::SizeOf($currentMode)
$ok = [DisplayRefreshRate]::EnumDisplaySettings($deviceName, [DisplayRefreshRate]::ENUM_CURRENT_SETTINGS, [ref]$currentMode)

if ($ok -eq 0) {
  Write-Host "No se pudo leer el modo actual de pantalla."
  exit 1
}

$currentMode.dmFields = 0x400000
$currentMode.dmDisplayFrequency = $RefreshRate
$result = [DisplayRefreshRate]::ChangeDisplaySettings([ref]$currentMode, 0)

if ($result -eq 0) {
  Write-Host "Pantalla configurada a $RefreshRate Hz."
} else {
  Write-Host "No se pudo configurar $RefreshRate Hz. Codigo: $result"
  exit 1
}
