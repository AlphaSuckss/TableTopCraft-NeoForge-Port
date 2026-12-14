# Drives one of this project's dev clients without taking focus.
#   game.ps1 -Run client  -Do "down:57,wait3000,up:57"   hold W for 3 s
#   game.ps1 -Run client2 -Do "56"                        tap V (hex virtual-key codes)
#   game.ps1 -Run client  -Do "chat:/afterimage status"   type a chat line and send it
#   game.ps1 -Run client  -Do "71"                         F2 screenshot
#   game.ps1 -Run client  -Do "click,rclick"               left / right mouse click
#   game.ps1 -Run client  -Do "rdown,wait5000,rup"         hold the right mouse button 5 s
#   game.ps1 -Run client  -Do "clickat:327:173"            left click at window pixel x,y
#   game.ps1 -Run client  -Do "wheelat:213:300:-3"         scroll 3 notches down with the mouse at x,y
# The window is found through the java process started for that run (clientRunVmArgs.txt or client2RunVmArgs.txt),
# so other Minecraft windows on this PC are never touched.
param([string]$Run = "client", [string]$Do = "")
Add-Type @"
using System; using System.Runtime.InteropServices; using System.Text;
public class G { public delegate bool E(IntPtr h, IntPtr l);
[DllImport("user32.dll")] public static extern bool EnumWindows(E e, IntPtr l);
[DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint p);
[DllImport("user32.dll")] public static extern int GetClassName(IntPtr h, StringBuilder s, int n);
[DllImport("user32.dll")] public static extern int GetWindowText(IntPtr h, StringBuilder s, int n);
[DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr h);
[DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
[DllImport("user32.dll")] public static extern uint MapVirtualKey(uint c, uint t);
public static IntPtr Find(uint pid){ IntPtr r=IntPtr.Zero; EnumWindows((h,l)=>{ uint p; GetWindowThreadProcessId(h, out p); var c=new StringBuilder(64); GetClassName(h,c,64); var t=new StringBuilder(128); GetWindowText(h,t,128); if(p==pid && c.ToString().StartsWith("GLFW") && IsWindowVisible(h) && t.ToString().Contains("Minecraft")) r=h; return true;}, IntPtr.Zero); return r; }
public static void Down(IntPtr h, uint vk){ uint sc=MapVirtualKey(vk,0); PostMessage(h,0x100,(IntPtr)vk,(IntPtr)(1|(sc<<16))); }
public static void Up(IntPtr h, uint vk){ uint sc=MapVirtualKey(vk,0); long l=(1|(sc<<16)|0xC0000000L); PostMessage(h,0x101,(IntPtr)vk,(IntPtr)l); }
public static void Char(IntPtr h, char c){ PostMessage(h,0x102,(IntPtr)c,(IntPtr)1); }
public static void At(IntPtr h, int x, int y, uint down, uint up, int key){ IntPtr l=(IntPtr)((y<<16)|(x&0xFFFF)); PostMessage(h,0x200,IntPtr.Zero,l); System.Threading.Thread.Sleep(80); PostMessage(h,down,(IntPtr)key,l); System.Threading.Thread.Sleep(60); PostMessage(h,up,IntPtr.Zero,l); }
public static void Wheel(IntPtr h, int x, int y, int notches){ IntPtr l=(IntPtr)((y<<16)|(x&0xFFFF)); PostMessage(h,0x200,IntPtr.Zero,l); System.Threading.Thread.Sleep(80); PostMessage(h,0x20A,(IntPtr)((notches*120)<<16),l); }
public static void Mouse(IntPtr h, uint down, uint up, int key){ PostMessage(h,down,(IntPtr)key,IntPtr.Zero); System.Threading.Thread.Sleep(60); PostMessage(h,up,IntPtr.Zero,IntPtr.Zero); } }
"@
$pattern = "\\" + $Run + "RunVmArgs\.txt"
$proc = Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object { $_.CommandLine -match "ttc-neoforge" -and $_.CommandLine -match $pattern } | Select-Object -First 1
if (-not $proc) { Write-Output "no $Run process"; exit 1 }
$h = [G]::Find([uint32]$proc.ProcessId)
if ($h -eq [IntPtr]::Zero) { Write-Output "no window for $Run"; exit 1 }
foreach ($k in ($Do -split ",")) {
  if ($k -eq "") { continue }
  if ($k -match '^wait(\d+)$') { Start-Sleep -Milliseconds ([int]$Matches[1]); continue }
  if ($k -match '^down:([0-9A-Fa-f]+)$') { [G]::Down($h, [uint32][Convert]::ToInt32($Matches[1], 16)); continue }
  if ($k -match '^up:([0-9A-Fa-f]+)$') { [G]::Up($h, [uint32][Convert]::ToInt32($Matches[1], 16)); continue }
  if ($k -match '^clickat:(\d+):(\d+)$') { [G]::At($h, [int]$Matches[1], [int]$Matches[2], 0x201, 0x202, 1); Start-Sleep -Milliseconds 150; continue }
  if ($k -match '^wheelat:(\d+):(\d+):(-?\d+)$') { [G]::Wheel($h, [int]$Matches[1], [int]$Matches[2], [int]$Matches[3]); Start-Sleep -Milliseconds 150; continue }
  if ($k -eq "click") { [G]::Mouse($h, 0x201, 0x202, 1); Start-Sleep -Milliseconds 80; continue }
  if ($k -eq "rdown") { [G]::PostMessage($h, 0x204, [IntPtr]2, [IntPtr]::Zero) | Out-Null; continue }
  if ($k -eq "rup") { [G]::PostMessage($h, 0x205, [IntPtr]::Zero, [IntPtr]::Zero) | Out-Null; continue }
  if ($k -eq "rclick") { [G]::Mouse($h, 0x204, 0x205, 2); Start-Sleep -Milliseconds 80; continue }
  if ($k -match '^type:(.*)$') {
    # Types the text into whatever is focused, without pressing Enter.
    foreach ($c in $Matches[1].ToCharArray()) { [G]::Char($h, $c); Start-Sleep -Milliseconds 15 }
    continue
  }
  if ($k -match '^chat:(.*)$') {
    # T opens chat; give the screen a moment, then type the line and press Enter.
    [G]::Down($h, 0x54); Start-Sleep -Milliseconds 80; [G]::Up($h, 0x54); Start-Sleep -Milliseconds 400
    foreach ($c in $Matches[1].ToCharArray()) { [G]::Char($h, $c); Start-Sleep -Milliseconds 15 }
    Start-Sleep -Milliseconds 100; [G]::Down($h, 0x0D); Start-Sleep -Milliseconds 60; [G]::Up($h, 0x0D); Start-Sleep -Milliseconds 200
    continue
  }
  $vk = [uint32][Convert]::ToInt32($k, 16); [G]::Down($h, $vk); Start-Sleep -Milliseconds 100; [G]::Up($h, $vk); Start-Sleep -Milliseconds 120
}
Write-Output "ok $Run"
