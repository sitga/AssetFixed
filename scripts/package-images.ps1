param(
  [string]$ComposeFile = "docker-compose.yml",
  [string]$Output = "assetfixed-multi-images.tar"
)

$ErrorActionPreference = "Stop"

Write-Host "Building images from $ComposeFile ..."
docker compose -f $ComposeFile build
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Saving images to $Output ..."
docker save -o $Output assetfixed-backend assetfixed-frontend postgres:15 redis:7
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Done: $Output"
