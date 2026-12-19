# Consultar la API con Postman

La colección importable está en `postman/Trato-Hecho-API.postman_collection.json`.

## Preparar el servidor

Desde la carpeta raíz, inicia el backend y deja esa terminal abierta:

```powershell
.\gradlew.bat :backend:bootRun
```

Espera `Tomcat started on port 8080`. En el primer inicio se cargan los clientes `CLI-101` y `CLI-102`, tres cotizaciones (`COT-1001` a `COT-1003`), la orden `OC-DEMO-1` y la factura `FAC-DEMO-1` en la base H2 persistente.

## Importar y consultar

1. Abre Postman y selecciona **Import**.
2. Importa `postman/Trato-Hecho-API.postman_collection.json`.
3. En **Trato Hecho API > Variables**, deja `baseUrl` como `http://localhost:8080`; deja `apiUser` y `apiPassword` vacíos cuando el profesor ejecuta el backend localmente.
4. Abre las carpetas `Clientes`, `Cotizaciones`, `Órdenes de compra` y `Facturas`; ejecuta las solicitudes `Listar ...` y `Ver ...`.

Todas son consultas GET, no modifican datos. Se esperan respuestas HTTP `200`.

| Solicitud | Datos demo esperados |
| --- | --- |
| `GET /api/v1/clientes` | `CLI-101` y `CLI-102` |
| `GET /api/v1/cotizaciones` | `COT-1001` enviada, `COT-1002` aceptada, `COT-1003` facturada |
| `GET /api/v1/ordenes-compra` | `OC-DEMO-1`, relacionada con `COT-1002` |
| `GET /api/v1/facturas` | `FAC-DEMO-1`, relacionada con `COT-1003` |

Las respuestas de cotizaciones, órdenes y facturas son envoltorios con `id`, `tipoRecurso` y `contenidoJson`. `contenidoJson` contiene el objeto de negocio serializado como texto JSON; en Postman se puede copiar ese valor o usar **Visualize**/format JSON para inspeccionarlo.

## Ver cambios hechos desde la app

Mantén el backend ejecutándose, inicia la app con la cuenta demo y crea/edita una cotización, orden o factura. La app muestra el estado de sincronización con Spring Boot. Luego vuelve a ejecutar el GET correspondiente en Postman: el dato se consulta desde H2 y persiste tras reiniciar el backend.

La sincronización se hace cuando la app puede alcanzar el backend. Si el teléfono o emulador no puede conectarse, el registro permanece en DataStore local; un registro exclusivamente local no aparecerá en Postman hasta sincronizarlo.

## Consultar por ngrok

Si Postman se ejecuta en otra máquina, usa ngrok en la máquina del servidor:

```powershell
ngrok http --basic-auth 'USUARIO:CLAVE_TEMPORAL' 8080
```

En las variables de la colección cambia `baseUrl` por el dominio HTTPS entregado por ngrok, sin slash final. Configura `apiUser` y `apiPassword` con las credenciales temporales que acaba de mostrar ngrok. No uses credenciales de otro túnel: los túneles gratuitos cambian y se cierran al detener ngrok.

Basic Auth de ngrok solo protege la demostración temporal. No publicar credenciales ni datos reales; no es autenticación propia del microservicio.
