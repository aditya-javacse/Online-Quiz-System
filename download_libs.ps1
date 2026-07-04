# download_libs.ps1
# Script to automate downloading of external dependencies for the Online Quiz System.

$ProgressPreference = 'SilentlyContinue'

$libDir = Join-Path $PSScriptRoot "lib"
if (!(Test-Path $libDir)) {
    New-Item -ItemType Directory -Path $libDir | Out-Null
    Write-Host "Created lib directory: $libDir" -ForegroundColor Green
}

$dependencies = @(
    @{
        Name = "flatlaf-3.4.1.jar"
        Url  = "https://repo1.maven.org/maven2/com/formdev/flatlaf/3.4.1/flatlaf-3.4.1.jar"
    },
    @{
        Name = "mysql-connector-j-8.2.0.jar"
        Url  = "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.2.0/mysql-connector-j-8.2.0.jar"
    },
    @{
        Name = "h2-2.2.224.jar"
        Url  = "https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar"
    },
    @{
        Name = "gson-2.10.1.jar"
        Url  = "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"
    },
    @{
        Name = "itextpdf-5.5.13.3.jar"
        Url  = "https://repo1.maven.org/maven2/com/itextpdf/itextpdf/5.5.13.3/itextpdf-5.5.13.3.jar"
    }
)

foreach ($dep in $dependencies) {
    $targetPath = Join-Path $libDir $dep.Name
    if (Test-Path $targetPath) {
        Write-Host "Already exists: $($dep.Name)" -ForegroundColor Gray
    } else {
        Write-Host "Downloading $($dep.Name) from Maven Central..." -ForegroundColor Yellow
        try {
            Invoke-WebRequest -Uri $dep.Url -OutFile $targetPath -TimeoutSec 60
            Write-Host "Successfully downloaded $($dep.Name)!" -ForegroundColor Green
        } catch {
            Write-Host "Error downloading $($dep.Name): $_" -ForegroundColor Red
        }
    }
}

Write-Host "All libraries checked." -ForegroundColor Cyan
