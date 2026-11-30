# Estado del proyecto y guía de evaluación en Windows

## Estado de finalización

El proyecto Trato Hecho se completó y verificó en Ubuntu. La aplicación Android está desarrollada con Kotlin y Jetpack Compose; se añadió un microservicio Spring Boot con H2 persistente y CRUD de clientes, cotizaciones, órdenes y facturas; y se integró Mindicador.cl mediante Retrofit.

La validación realizada en Ubuntu fue satisfactoria para:

- `:backend:test`: pruebas del CRUD REST con H2 y registros demo.
- `:app:jacocoTestCoverageVerification`: pruebas unitarias Android y gate JaCoCo >= 80% en lógica de datos, modelo y ViewModels.
- `:app:assembleDebug`: generación del APK debug.
- Prueba del endpoint expuesto por ngrok: sin credenciales respondió `401`; con Basic Auth respondió `200` y devolvió los clientes demo.

JaCoCo reportó 80.96% de líneas cubiertas en el alcance configurado. El reporte se puede regenerar en cada máquina; el HTML no se versiona porque se produce bajo `build/`.

El proyecto está funcional para demostración y evaluación técnica de esos flujos. No se debe declarar que toda la pauta está cerrada al 100%: todavía falta generar y entregar un APK `release` firmado con el keystore oficial del equipo, completar integrantes y evidencia real de Trello/colaboración. La llave privada no se incluye en el repositorio.

H2 persiste en un archivo del backend y DataStore conserva el snapshot comercial en el dispositivo. Ambos son datos de demostración y pueden borrarse manualmente al eliminar el archivo H2 o limpiar los datos de la app.

## Requisitos para Windows

Instalar antes de evaluar:

- Windows 10/11 de 64 bits.
- Android Studio compatible con Android SDK Platform 36 y un emulador Android API 36, o dispositivo Android con API 36 o superior.
- JDK 17. Puede utilizarse el JBR incluido en Android Studio.
- Git para Windows, si se clonará el repositorio.
- Conexión a Internet la primera vez para descargar dependencias Gradle y consultar Mindicador.cl.

En Android Studio, verificar en **Settings > Languages & Frameworks > Android SDK** que esté instalado Android API 36 y aceptar sus licencias.

## Abrir el proyecto

1. Clonar el repositorio o descomprimir la copia entregada.
2. En Android Studio elegir **Open** y seleccionar la carpeta raíz que contiene `settings.gradle.kts`.
3. Esperar a que termine la sincronización de Gradle. Si Android Studio solicita una ubicación de SDK, elegir el SDK instalado, normalmente `%LOCALAPPDATA%\Android\Sdk`.
4. Seleccionar o crear un emulador con API 36 y arrancarlo.

No abrir solamente la carpeta `app`: el backend está incluido como subproyecto Gradle `backend` en la raíz.

## Ejecutar pruebas en Windows

Abrir PowerShell en la carpeta raíz del proyecto y ejecutar:

```powershell
.\gradlew.bat :backend:test :app:jacocoTestCoverageVerification
```

El gate falla si JaCoCo mide menos del 80% de líneas cubiertas. Para generar el reporte HTML:

```powershell
.\gradlew.bat :app:jacocoTestReport
```

Reporte: `app\build\reports\jacoco\jacocoTestReport\html\index.html`.

Para confirmar que compila el APK debug:

```powershell
.\gradlew.bat :app:assembleDebug
```

Si Gradle no encuentra Java, configurar JDK 17 en Android Studio (**Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK**) o definir `JAVA_HOME` para la sesión de PowerShell. Si no detecta el SDK, definirlo para la sesión:

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
```

## Iniciar backend y probar la app

Se necesitan dos terminales PowerShell abiertas en la raíz del proyecto.

Terminal 1, iniciar el backend:

```powershell
.\gradlew.bat :backend:bootRun
```

Esperar el mensaje `Tomcat started on port 8080`. Mantener esta terminal abierta durante la evaluación. H2 carga `CLI-101` y `CLI-102` la primera vez y conserva altas/cambios al reiniciar.

Terminal 2, compilar e instalar la app en el emulador arrancado:

```powershell
.\gradlew.bat :app:installDebug
```

También puede abrirse Android Studio y ejecutar la configuración `app` con la variante `debug`. En un emulador Android, `10.0.2.2` apunta al Windows anfitrión; esa es la URL predeterminada del backend para la app.

Credenciales demo de la app:

- Correo: `juan@prismatec.cl`
- Clave: `1234`

Flujo sugerido para observar la integración:

1. Iniciar sesión con las credenciales demo.
2. Abrir la lista de clientes y comprobar el mensaje de sincronización con Spring Boot.
3. Crear o editar un cliente y confirmar el resultado local y remoto.
4. Abrir cotizaciones y probar los registros demo en estados enviada, aceptada y facturada.
5. Abrir indicadores y observar dólar/UF de Mindicador.cl. Sin Internet se conservan los valores demo.
6. Crear o actualizar una cotización, orden de compra y factura; el estado de sincronización aparece en las pantallas. Los registros sobreviven reinicios del backend y de la app.

## Comprobar endpoints desde Windows

Con el backend iniciado, abrir otra PowerShell:

```powershell
Invoke-RestMethod http://localhost:8080/api/v1/clientes
Invoke-RestMethod http://localhost:8080/api/v1/clientes/CLI-101
```

Para probar creación manual:

```powershell
$cliente = @{
    id = 'CLI-WIN-01'
    razonSocial = 'Cliente de evaluación Windows'
    rut = '11.111.111-1'
    direccion = 'Santiago'
    activo = $true
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
    -Uri http://localhost:8080/api/v1/clientes `
    -ContentType 'application/json' `
    -Body $cliente
```

Endpoints disponibles:

- `GET http://localhost:8080/api/v1/clientes`
- `GET http://localhost:8080/api/v1/clientes/{id}`
- `POST http://localhost:8080/api/v1/clientes`
- `PUT http://localhost:8080/api/v1/clientes/{id}`
- `DELETE http://localhost:8080/api/v1/clientes/{id}` (desactivación lógica)
- `GET/POST/PUT/DELETE http://localhost:8080/api/v1/cotizaciones[/id]`
- `GET/POST/PUT/DELETE http://localhost:8080/api/v1/ordenes-compra[/id]`
- `GET/POST/PUT/DELETE http://localhost:8080/api/v1/facturas[/id]`

## Evaluación usando ngrok

Se recomienda que el profesor ejecute app y backend en el mismo Windows y use `10.0.2.2:8080`; así no depende de la disponibilidad de un túnel externo.

Si se evalúa desde otro dispositivo o red, el responsable del servidor puede iniciar ngrok en la máquina que ejecuta el backend:

```powershell
ngrok http --basic-auth 'USUARIO:CLAVE_TEMPORAL' 8080
```

Usar el dominio HTTPS que ngrok muestre. Para compilar la app contra ese dominio, pasar la URL pública y las mismas credenciales durante el build, sin guardarlas en Git:

```powershell
$env:TRATO_API_BASIC_AUTH = 'USUARIO:CLAVE_TEMPORAL'
.\gradlew.bat :app:assembleDebug -PbackendBaseUrl=https://TU-DOMINIO-NGROK/
Remove-Item Env:\TRATO_API_BASIC_AUTH
```

El dominio gratuito puede cambiar cuando ngrok se reinicia; el backend y ngrok deben seguir ejecutándose. Basic Auth compilada dentro de un APK puede extraerse y solo protege esta demostración temporal. No usar con información real ni como seguridad de producción. No se publican credenciales del túnel en esta documentación.

## APK y firma

El APK debug se firma automáticamente con la clave debug de Android; sirve para instalar y probar, pero no satisface el requisito de APK `release` firmado con el keystore del equipo.

Para generar un `release` firmado, el equipo debe crear o proporcionar su keystore fuera del repositorio y configurar las variables `TRATO_KEYSTORE_FILE`, `TRATO_KEYSTORE_PASSWORD`, `TRATO_KEY_ALIAS` y `TRATO_KEY_PASSWORD` en Windows antes de ejecutar:

```powershell
.\gradlew.bat :app:assembleRelease
```

El artefacto quedará en `app\build\outputs\apk\release\`. No subir el keystore ni contraseñas a GitHub.

## Notas de entrega académica

Completar antes de entregar la versión final:

- Nombres reales de integrantes.
- Evidencia real de Trello y distribución de tareas.
- Commits reales atribuibles a los integrantes.
- Adjuntar el reporte reproducible JaCoCo que verifica el umbral de cobertura solicitado por la pauta.
- APK release firmado con el keystore oficial, según las reglas de entrega del curso.

Esta guía describe el estado técnico comprobado del proyecto; no sustituye evidencias académicas que solo el equipo puede aportar.
