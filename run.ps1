# run.ps1
# Build and Run script for Online Quiz System
Clear-Host

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "     Advanced Online Quiz System - Compiler & Runner      " -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host ""

$binDir = Join-Path $PSScriptRoot "bin"
if (!(Test-Path $binDir)) {
    New-Item -ItemType Directory -Path $binDir | Out-Null
    Write-Host "Created build output directory: bin/..." -ForegroundColor Yellow
}

$libDir = Join-Path $PSScriptRoot "lib"
$libs = Get-ChildItem -Path $libDir -Filter "*.jar" | ForEach-Object { $_.FullName }
$classpath = ($libs + $binDir) -join ";"

Write-Host "Compiling Java source files..." -ForegroundColor Gray

# Get all Java source files recursively
$javaFiles = Get-ChildItem -Path $PSScriptRoot -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }

if ($javaFiles.Count -eq 0) {
    Write-Host "[ERROR] No Java source files found!" -ForegroundColor Red
    exit 1
}

Write-Host "Compiling $($javaFiles.Count) Java source files with classpath..." -ForegroundColor Gray

# Compile
& "C:\Users\Computer solution\.jdks\openjdk-26.0.1\bin\javac.exe" -encoding UTF-8 -cp $classpath -d bin $javaFiles

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[ERROR] Compilation failed! Please inspect compilation errors above." -ForegroundColor Red
    Read-Host "Press Enter to exit..."
    exit $LASTEXITCODE
}

Write-Host ""
Write-Host "==========================================================" -ForegroundColor Green
Write-Host "  Launch Successful! Running Online Quiz System..." -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green
Write-Host ""

& "C:\Users\Computer solution\.jdks\openjdk-26.0.1\bin\java.exe" -cp $classpath Main

Write-Host ""
Write-Host "Application closed." -ForegroundColor Gray
Read-Host "Press Enter to exit..."
