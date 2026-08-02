# Script para ejecutar el proyecto ClashChecker
# Este script configura JAVA_HOME temporalmente y ejecuta el proyecto

$javaPath = "C:\Users\diego\.jdks\ms-21.0.9"

Write-Host "Configurando JAVA_HOME temporalmente..." -ForegroundColor Cyan
$env:JAVA_HOME = $javaPath
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

Write-Host "JAVA_HOME: $env:JAVA_HOME" -ForegroundColor Green
Write-Host "Verificando Java..." -ForegroundColor Cyan
java -version

Write-Host "`nEjecutando proyecto ClashChecker..." -ForegroundColor Cyan
Write-Host "Presiona Ctrl+C para detener el servidor`n" -ForegroundColor Yellow

.\mvnw.cmd spring-boot:run

