# Guía de Instalación y Configuración de Java 21 para Windows

## ✅ Si ya tienes Java instalado en IntelliJ

Si IntelliJ IDEA ya descargó un JDK para ti, puedes usarlo directamente:

### Ubicación común del JDK de IntelliJ:
- `C:\Users\<tu-usuario>\.jdks\`

### Configuración rápida (Temporal - solo para esta sesión):

```powershell
# Para Java 21 (Microsoft JDK)
$env:JAVA_HOME = "C:\Users\diego\.jdks\ms-21.0.9"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

# Verificar
java -version
```

### Scripts incluidos en el proyecto:

1. **`ejecutar-proyecto.ps1`** - Ejecuta el proyecto configurando JAVA_HOME automáticamente
   ```powershell
   .\ejecutar-proyecto.ps1
   ```

2. **`configurar-java.ps1`** - Configura JAVA_HOME permanentemente (ejecutar como Administrador)
   ```powershell
   # Ejecutar PowerShell como Administrador, luego:
   .\configurar-java.ps1
   ```

---

## Si necesitas instalar Java desde cero

## Paso 1: Descargar Java 21 (JDK)

Tienes dos opciones:

### Opción A: Oracle JDK 21 (Recomendado)
1. Ve a: https://www.oracle.com/java/technologies/downloads/#java21
2. Descarga **Windows x64 Installer** (archivo `.msi`)
3. Ejecuta el instalador

### Opción B: OpenJDK 21 (Gratis, sin cuenta)
1. Ve a: https://adoptium.net/temurin/releases/?version=21
2. Selecciona:
   - **Operating System**: Windows
   - **Architecture**: x64
   - **Package Type**: JDK
3. Descarga el instalador `.msi`

## Paso 2: Instalar Java

1. Ejecuta el archivo `.msi` descargado
2. **IMPORTANTE**: Durante la instalación, marca la opción **"Add to PATH"** o **"Set JAVA_HOME variable"** si está disponible
3. Completa la instalación

## Paso 3: Configurar JAVA_HOME (si no se configuró automáticamente)

### Método 1: Desde PowerShell (Temporal - solo para esta sesión)

```powershell
# Reemplaza esta ruta con la ubicación real de tu instalación de Java
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

### Método 2: Permanente (Recomendado)

1. **Buscar la ubicación de Java:**
   ```powershell
   # Ejecuta esto para encontrar dónde se instaló Java
   Get-ChildItem "C:\Program Files\Java" -Recurse -Filter "java.exe" | Select-Object FullName
   ```

2. **Configurar JAVA_HOME permanentemente:**
   - Presiona `Win + R`, escribe `sysdm.cpl` y presiona Enter
   - Ve a la pestaña **"Opciones avanzadas"**
   - Haz clic en **"Variables de entorno"**
   - En **"Variables del sistema"**, haz clic en **"Nueva"**
   - **Nombre de variable**: `JAVA_HOME`
   - **Valor de variable**: La ruta donde está instalado Java (ejemplo: `C:\Program Files\Java\jdk-21`)
   - Haz clic en **"Aceptar"**

3. **Agregar Java al PATH:**
   - En la misma ventana de "Variables de entorno"
   - Busca la variable **"Path"** en "Variables del sistema"
   - Selecciónala y haz clic en **"Editar"**
   - Haz clic en **"Nuevo"** y agrega: `%JAVA_HOME%\bin`
   - Haz clic en **"Aceptar"** en todas las ventanas

4. **Cerrar y reabrir PowerShell/Terminal** para que los cambios surtan efecto

## Paso 4: Verificar la instalación

Abre una **nueva** ventana de PowerShell y ejecuta:

```powershell
java -version
```

Deberías ver algo como:
```
java version "21.0.x" ...
```

También verifica JAVA_HOME:
```powershell
echo $env:JAVA_HOME
```

## Paso 5: Ejecutar el proyecto

Una vez configurado Java, ejecuta:

```powershell
.\mvnw.cmd spring-boot:run
```

## Solución de problemas

### Si Java no se encuentra después de instalarlo:
1. Cierra completamente PowerShell/Terminal
2. Ábrelo de nuevo (como administrador si es necesario)
3. Verifica con `java -version`

### Si JAVA_HOME sigue sin funcionar:
1. Verifica que la ruta sea correcta (debe apuntar a la carpeta del JDK, no a `bin`)
2. Asegúrate de haber cerrado y reabierto la terminal
3. Prueba configurándolo temporalmente en PowerShell primero

### Ubicaciones comunes de Java en Windows:
- `C:\Program Files\Java\jdk-21`
- `C:\Program Files\Eclipse Adoptium\jdk-21.x.x-hotspot`
- `C:\Program Files\Microsoft\jdk-21.x.x`

