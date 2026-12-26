# Shows which tools of Guide\0-set-up work on this computer.
#   powershell -ExecutionPolicy Bypass -File check.ps1          only looks
#   powershell -ExecutionPolicy Bypass -File check.ps1 -Run     also runs the tests of the guides, a few minutes
# It changes nothing here. The compiled programs go to a temporary folder, which is removed at the end.
param([switch]$Run)
Set-Location $PSScriptRoot
$out = Join-Path $env:TEMP 'interview-check'
$ready = @{}

function Look([string]$name, [string]$command, [string]$install, [string]$for) {
    $lines = @(cmd /c "$command 2>&1")
    $works = $LASTEXITCODE -eq 0
    $text = $lines | Where-Object { "$_".Trim() } | Select-Object -First 1
    $script:ready[$name] = $works
    if ($works) { Write-Host ('  OK       {0,-12} {1}' -f $name, "$text".Trim()) -ForegroundColor Green }
    else { Write-Host ('  MISSING  {0,-12} for {1}.  Install: {2}' -f $name, $for, $install) -ForegroundColor Yellow }
}

function Try-Tests([string]$name, [scriptblock]$work, [string]$good) {
    Write-Host "  running  $name ..." -NoNewline
    $lines = @(& $work)
    $last = $lines | Where-Object { "$_".Trim() } | Select-Object -Last 1
    if ("$last" -like "*$good*") { Write-Host "`r  PASSED   $name   $("$last".Trim())" -ForegroundColor Green }
    else { Write-Host "`r  FAILED   $name   $("$last".Trim())" -ForegroundColor Red }
}

Write-Host "`nTools:"
Look 'Java' 'java -version' 'winget install Microsoft.OpenJDK.21' 'the LLD guide'
Look 'javac' 'javac -version' 'the same as Java' 'the LLD guide'
Look 'C++' 'g++ --version' 'winget install BrechtSanders.WinLibs.POSIX.UCRT' 'the DSA guide'
Look 'Python' 'python --version' 'winget install Python.Python.3.13' 'the AI guide'
Look 'numpy' 'python -c "import numpy; print(numpy.__version__)"' 'python -m pip install numpy pytest' 'the AI guide'
Look 'Node.js' 'node --version' 'winget install OpenJS.NodeJS.LTS' 'guide 13'
Look 'Git' 'git --version' 'winget install Git.Git' 'guide 1'
Look 'Docker' 'docker version --format "server {{.Server.Version}}"' 'winget install Docker.DockerDesktop, then start Docker Desktop' 'guides 2, 6 and 12'
Look '.NET' 'dotnet --version' 'winget install Microsoft.DotNet.SDK.10' 'guide 14 only'

if ($Run) {
    Write-Host "`nTests:"
    New-Item -ItemType Directory -Force $out | Out-Null
    if ($ready['C++']) {
        Try-Tests 'DSA guide in C++' {
            cmd /c "g++ -std=c++17 -O1 cpp\test_dsa_guide.cpp -o ""$out\dsa.exe"" 2>&1"
            if ($LASTEXITCODE -eq 0) { & "$out\dsa.exe" }
        } 'checks passed'
    }
    if ($ready['javac']) {
        Try-Tests 'LLD guide in Java' {
            $files = Get-ChildItem java\src -Recurse -Filter *.java | ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' }
            [IO.File]::WriteAllLines("$out\files.txt", $files)
            cmd /c "javac -d ""$out\java"" ""@$out\files.txt"" 2>&1"
            if ($LASTEXITCODE -eq 0) { cmd /c "java -cp ""$out\java"" run.Main 2>&1" }
        } 'All tests passed'
    }
    if ($ready['numpy']) { Try-Tests 'AI guide in Python' { cmd /c 'python -B python\test_ai_guide.py 2>&1' } 'checks passed' }
    Remove-Item -LiteralPath $out -Recurse -Force -ErrorAction SilentlyContinue
}
$missing = @($ready.Keys | Where-Object { -not $ready[$_] -and $_ -ne '.NET' })
if ($missing.Count) { Write-Host "`nStill missing: $($missing -join ', '). After installing, open a new terminal.`n" } else { Write-Host "`nEverything you need works. Good luck!`n" }
