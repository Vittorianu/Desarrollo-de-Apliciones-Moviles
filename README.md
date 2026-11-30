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
- CRUD de clientes conectado al microservicio Spring Boot. Los cambios se guardan primero localmente; si el servicio no está disponible, la app conserva el trabajo local.

La copia local actual vive en memoria del proceso; no se debe presentar como persistencia durable después de cerrar la app.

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
- Consola H2 de desarrollo: `/h2-console`

La base H2 es de memoria y solo para evaluación/desarrollo. El servicio no incluye autenticación ni debe exponerse directamente a Internet.

## Requisitos Y Ejecución

- JDK 17.
- Android SDK con API 36 y un emulador/dispositivo para ejecutar la app.
- Android Studio o Gradle Wrapper.

Desde la raíz del repositorio:

```bash
./gradlew :backend:test :app:testDebugUnitTest
./gradlew :backend:bootRun
```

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

- Pruebas Android: `./gradlew :app:testDebugUnitTest`.
- Pruebas Spring Boot/CRUD/H2: `./gradlew :backend:test`.
- Antes de entregar, reemplazar el bloque del equipo, incluir evidencia real de Trello y commits por integrante, y adjuntar capturas del APK firmado generadas en el entorno del equipo.

El porcentaje de cobertura debe medirse con la configuración de cobertura exigida por el curso; la suite actual valida flujos críticos, pero no se declara un 80% sin un reporte medido.
