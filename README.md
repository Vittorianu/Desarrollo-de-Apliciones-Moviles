[readme.md](https://github.com/user-attachments/files/33981636/readme.md)
# Trato Hecho

Aplicación Android para gestionar clientes, cotizaciones, órdenes de compra y facturación de una empresa comercial.

## Equipo

- Integrantes: completar con los nombres oficiales del equipo antes de entregar.
- Planificación: agregar el enlace/captura del tablero Trello del equipo.

No se inventan integrantes, actividad de Trello ni contribuciones Git; esos antecedentes deben corresponder al trabajo real del equipo.

## Funcionalidades

- Inicio de sesión demo por roles, gestión de clientes y contactos.
- Creación y seguimiento de cotizaciones con impuestos, descuentos y monedas CLP, USD y UF.
- Registro de órdenes de compra y facturas.
- Indicadores comerciales calculados desde las cotizaciones.
- Indicadores externos dólar/UF desde Mindicador.cl vía Retrofit. Los valores incluidos permiten usar la pantalla sin conexión.
- CRUD de clientes, cotizaciones, órdenes de compra y facturas conectado al microservicio Spring Boot. Los cambios se guardan localmente y se sincronizan con el backend cuando está disponible.

La copia local del dispositivo se persiste con DataStore y se restaura al iniciar la app. El backend usa H2 en archivo para conservar sus registros después de reiniciar el servidor.

## Datos De Prueba

Acceso demo: `juan@prismatec.cl` / `1234`.

La app inicia con usuarios por rol, dos clientes, cotizaciones de ejemplo en estados enviada/aceptada/facturada, una orden de compra, una factura y valores fallback de dólar/UF. El backend H2 se inicia con los clientes `CLI-101` y `CLI-102`.

## Endpoints

API externa, sin clave:

- `GET https://mindicador.cl/api/dolar`
- `GET https://mindicador.cl/api/uf`

Microservicio propio (`http://localhost:8080`):

- `GET /api/v1/clientes`
- `GET /api/v1/clientes/{id}`
- `POST /api/v1/clientes`
- `PUT /api/v1/clientes/{id}`
- `DELETE /api/v1/clientes/{id}` (desactivación lógica)
- `GET/POST/PUT/DELETE /api/v1/cotizaciones[/{id}]`
- `GET/POST/PUT/DELETE /api/v1/ordenes-compra[/{id}]`
- `GET/POST/PUT/DELETE /api/v1/facturas[/{id}]`
- Consola H2 de desarrollo: `/h2-console`

H2 se guarda en `backend/tratohecho-db*`, solo para evaluación/desarrollo. El servicio no incluye autenticación propia; usar ngrok Basic Auth solo como protección temporal de la demo, nunca exponerlo con datos reales.

## Requisitos Y Ejecución

- JDK 17.
- Android SDK con API 36 y un emulador/dispositivo para ejecutar la app.
- Android Studio o Gradle Wrapper.

Desde la raíz del repositorio:

```bash
./gradlew :backend:test :app:jacocoTestCoverageVerification
./gradlew :backend:bootRun
```

El gate falla si la cobertura JaCoCo de líneas de `data`, `model` y `viewmodel` baja del 80%. Para abrir el reporte HTML, ejecutar `./gradlew :app:jacocoTestReport`; queda en `app/build/reports/jacoco/jacocoTestReport/html/index.html`.

En otra terminal, abrir el proyecto Android en Android Studio y ejecutar la variante `debug`. En el emulador Android, la app usa `10.0.2.2:8080` para alcanzar el backend de la máquina anfitriona. Para otro host, indicar `-PbackendBaseUrl=https://HOST/` al compilar `debug`.

Para exponer el backend con un túnel HTTPS temporal protegido por ngrok, con ngrok instalado y autenticado en la máquina anfitriona:

```bash
ngrok http --basic-auth 'USUARIO:CLAVE_TEMPORAL' 8080
```

Usar la URL `https://...` que ngrok muestre como `backendBaseUrl`. Para compilar la app que consumirá ese túnel, pasarle las mismas credenciales por entorno; no se deben guardar en Git:

```bash
TRATO_API_BASIC_AUTH='USUARIO:CLAVE_TEMPORAL' ./gradlew :app:assembleDebug -PbackendBaseUrl=https://TU-DOMINIO-NGROK/
```

La autenticación Basic de ngrok es solo una protección temporal de la demo. Las credenciales compiladas en un APK se pueden extraer; no usar este método ni el backend H2 para datos reales o producción. El túnel deja de funcionar al cerrar ngrok y su dominio puede cambiar al reiniciarlo. HTTP sin cifrar queda permitido solo en `debug`; para `release` se requiere un endpoint HTTPS.

## APK Firmado

La llave privada no se versiona. Generar un almacén local fuera del repositorio, por ejemplo:

```bash
keytool -genkeypair -v -keystore "$HOME/.config/tratohecho/release.jks" -alias trato-hecho -keyalg RSA -keysize 2048 -validity 10000
```

Configurar las variables de entorno `TRATO_KEYSTORE_FILE`, `TRATO_KEYSTORE_PASSWORD`, `TRATO_KEY_ALIAS` y `TRATO_KEY_PASSWORD` en la sesión local, sin guardarlas en Git ni compartirlas. Luego ejecutar:

```bash
./gradlew :app:assembleRelease
```

El APK se genera en `app/build/outputs/apk/release/`. Guardar la llave y sus contraseñas de forma segura; la llave de firma no debe adjuntarse al repositorio público. La configuración Gradle de release usa esas variables y bloquea cleartext.

## Pruebas Y Entrega

- Pruebas Android y gate de cobertura >= 80%: `./gradlew :app:jacocoTestCoverageVerification`.
- Reporte HTML/XML de cobertura: `./gradlew :app:jacocoTestReport`.
- Pruebas Spring Boot/CRUD/H2: `./gradlew :backend:test`.
- Antes de entregar, reemplazar el bloque del equipo, incluir evidencia real de Trello y commits por integrante, y adjuntar capturas del APK firmado generadas en el entorno del equipo.

El reporte JaCoCo más reciente midió 80.96% de cobertura de líneas en el alcance configurado (`data`, `model` y `viewmodel`). El gate automatizado reproduce el cálculo y falla si baja del 80%.
