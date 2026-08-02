# Script para configurar JAVA_HOME permanentemente en Windows
# Ejecuta este script como Administrador

$javaPath = "C:\Users\diego\.jdks\ms-21.0.9"

Write-Host "Configurando JAVA_HOME a: $javaPath" -ForegroundColor Green

# Configurar JAVA_HOME en las variables de entorno del sistema
[System.Environment]::SetEnvironmentVariable("JAVA_HOME", $javaPath, [System.EnvironmentVariableTarget]::Machine)

# Agregar Java al PATH del sistema
$currentPath = [System.Environment]::GetEnvironmentVariable("Path", [System.EnvironmentVariableTarget]::Machine)
$javaBinPath = "$javaPath\bin"

if ($currentPath -notlike "*$javaBinPath*") {
    $newPath = "$currentPath;$javaBinPath"
    [System.Environment]::SetEnvironmentVariable("Path", $newPath, [System.EnvironmentVariableTarget]::Machine)
    Write-Host "Java agregado al PATH del sistema" -ForegroundColor Green
} else {
    Write-Host "Java ya está en el PATH" -ForegroundColor Yellow
}

# Configurar también para el usuario actual (por si acaso)
[System.Environment]::SetEnvironmentVariable("JAVA_HOME", $javaPath, [System.EnvironmentVariableTarget]::User)

Write-Host "`n¡Configuración completada!" -ForegroundColor Green
Write-Host "Por favor, cierra y vuelve a abrir PowerShell para que los cambios surtan efecto." -ForegroundColor Yellow
Write-Host "`nPara verificar, ejecuta:" -ForegroundColor Cyan
Write-Host "  java -version" -ForegroundColor White
Write-Host "  echo `$env:JAVA_HOME" -ForegroundColor White

