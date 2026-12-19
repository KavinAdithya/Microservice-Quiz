
$ErrorActionPreference = "Stop"

# Force Maven to use JDK 21
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"

$env:Path = "$env:JAVA_HOME\bin;$env:Path"

Write-Host "Using Java:"
java -version

Write-Host "Maven Java:"
mvn -version

# Configuration
$ImageName = "api-gateway"
$ImageTag = "v2"
$JarName = "Api-Gateway-0.0.1-SNAPSHOT.jar"

$ProjectDir = $PSScriptRoot
$TargetJar = Join-Path $ProjectDir "target\$JarName"
$Dockerfile = Join-Path $ProjectDir "Dockerfile"
$BuildDir = "P:\Projects\Microservice\docker-build\Api-Gateway"

Write-Host "`n========== BUILDING SPRING BOOT JAR ==========" -ForegroundColor Cyan

# 1. Build Maven application
Push-Location $ProjectDir

Write-Host "Java version:"
java -version

Write-Host "Maven version:"
mvn -version

try {
    mvn clean package -DskipTests

    if ($LASTEXITCODE -ne 0) {
        throw "Maven build failed."
    }
}
finally {
    Pop-Location
}

# 2. Verify generated JAR
if (-not (Test-Path $TargetJar)) {
    throw "JAR not found: $TargetJar"
}

Write-Host "`n========== PREPARING DOCKER CONTEXT ==========" -ForegroundColor Cyan

# 3. Create a clean Docker build context
if (Test-Path $BuildDir) {
    Remove-Item $BuildDir -Recurse -Force
}

New-Item -ItemType Directory -Path $BuildDir -Force | Out-Null

Copy-Item $TargetJar (Join-Path $BuildDir "app.jar")
Copy-Item $Dockerfile (Join-Path $BuildDir "Dockerfile")

# 4. Calculate JAR hash before Docker build
$LocalHash = (Get-FileHash `
    (Join-Path $BuildDir "app.jar") -Algorithm SHA256).Hash

Write-Host "JAR SHA256: $LocalHash" -ForegroundColor Green

Write-Host "`n========== BUILDING DOCKER IMAGE ==========" -ForegroundColor Cyan


Write-Host "Actual Docker build context: $BuildDir"

Get-ChildItem $BuildDir -Force |
        Select-Object Name, Length

Get-FileHash (Join-Path $BuildDir "app.jar") -Algorithm SHA256

# 5. Build image
docker build --no-cache `
    -t "${ImageName}:${ImageTag}" `
    $BuildDir

if ($LASTEXITCODE -ne 0) {
    throw "Docker image build failed."
}

Write-Host "`n========== VERIFYING IMAGE ARTIFACT ==========" -ForegroundColor Cyan

# 6. Extract JAR from image into a temporary container
$TempContainer = "auth-verify-temp"

docker rm -f $TempContainer 2>$null | Out-Null

docker create --name $TempContainer "${ImageName}:${ImageTag}" | Out-Null

if ($LASTEXITCODE -ne 0) {
    throw "Could not create verification container."
}

try {
    $ExtractedJar = Join-Path $BuildDir "image-app.jar"

    docker cp "${TempContainer}:/app/app.jar" $ExtractedJar

    if ($LASTEXITCODE -ne 0) {
        throw "Could not extract JAR from Docker image."
    }

    $ImageHash = (Get-FileHash $ExtractedJar -Algorithm SHA256).Hash

    Write-Host "Local JAR hash : $LocalHash"
    Write-Host "Image JAR hash : $ImageHash"

    if ($LocalHash -ne $ImageHash) {
        throw "JAR hash mismatch! Image verification failed."
    }
}
finally {
    docker rm -f $TempContainer 2>$null | Out-Null
}

Write-Host "`n========== BUILD SUCCESSFUL ==========" -ForegroundColor Green
Write-Host "Image: ${ImageName}:${ImageTag}"
Write-Host "SHA256 verification: PASSED"
