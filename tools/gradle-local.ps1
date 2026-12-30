param(
    [ValidateSet('Version','Clean','Build')]
    [string] $Action = 'Build'
)
# Use the same Windows download/extract/launch method as CyberLife's
# Forge build scripts. Never reuse the failed SpaceSoul Python extraction.
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$version = '8.10'
$cache = Join-Path $env:LOCALAPPDATA 'CyberMods\Gradle'
$homeDir = Join-Path $cache "gradle-$version"
$gradleExe = Join-Path $homeDir 'bin\gradle.bat'
$exitCode = 0

try {
    New-Item -ItemType Directory -Path $cache -Force | Out-Null
    if (-not (Test-Path -LiteralPath $gradleExe -PathType Leaf)) {
        if (Test-Path -LiteralPath $homeDir) {
            throw "Incomplete Gradle installation: $homeDir. Remove only that folder and retry."
        }
        $name = "gradle-$version-bin.zip"
        $url = "https://services.gradle.org/distributions/$name"
        $archive = Join-Path $cache $name
        $checksum = "$archive.sha256"
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Write-Host "Obtaining official Gradle $version and SHA-256..."
        Invoke-WebRequest -Uri ($url + '.sha256') -OutFile $checksum -UseBasicParsing
        $match = [regex]::Match((Get-Content -LiteralPath $checksum -Raw), '[a-fA-F0-9]{64}')
        if (-not $match.Success) { throw 'Invalid official Gradle checksum.' }
        if (-not (Test-Path -LiteralPath $archive -PathType Leaf)) {
            Write-Host 'Downloading Gradle into the shared CyberMods cache...'
            Invoke-WebRequest -Uri $url -OutFile $archive -UseBasicParsing
        }
        if ((Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash -ne $match.Value.ToUpperInvariant()) {
            Remove-Item -LiteralPath $archive -Force
            throw 'Gradle archive checksum mismatch. Download rejected; retry to fetch a fresh archive.'
        }
        $stage = Join-Path $cache ('.spacesoul-extract-' + [Guid]::NewGuid().ToString('N'))
        try {
            Write-Host 'Checksum verified. Extracting with Windows PowerShell...'
            Expand-Archive -LiteralPath $archive -DestinationPath $stage
            $extracted = Join-Path $stage "gradle-$version"
            if (-not (Test-Path -LiteralPath (Join-Path $extracted 'bin\gradle.bat') -PathType Leaf)) {
                throw 'Gradle extraction did not contain its official launcher.'
            }
            Move-Item -LiteralPath $extracted -Destination $homeDir
        } finally {
            if (Test-Path -LiteralPath $stage) { Remove-Item -LiteralPath $stage -Recurse -Force }
        }
    }
    Write-Host "Gradle launcher: $gradleExe"
    Push-Location $root
    try {
        # Native PowerShell invocation is the known working CyberLife pattern.
        switch ($Action) {
            'Version' { & $gradleExe --version }
            'Clean'   { & $gradleExe clean --no-daemon --console=plain --stacktrace }
            'Build'   { & $gradleExe build --no-daemon --console=plain --stacktrace }
        }
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle $Action exited with code $LASTEXITCODE. Check the output above. Installation: $homeDir"
        }
    } finally {
        Pop-Location
    }
} catch {
    Write-Host "GRADLE SETUP/BUILD FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $exitCode = 1
}
exit $exitCode
