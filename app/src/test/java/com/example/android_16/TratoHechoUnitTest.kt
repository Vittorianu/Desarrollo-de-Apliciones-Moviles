package com.example.android_16

import com.example.android_16.data.LocalDatabaseRepository
import com.example.android_16.data.ClienteDto
import com.example.android_16.data.ClientesApi
import com.example.android_16.data.MindicadorValue
import com.example.android_16.data.mapearIndicador
import com.example.android_16.model.Cliente
import com.example.android_16.model.Contacto
import com.example.android_16.model.Cotizacion
import com.example.android_16.model.EstadoCotizacion
import com.example.android_16.model.Empresa
import com.example.android_16.model.Factura
import com.example.android_16.model.ItemCotizacion
import com.example.android_16.model.Moneda
import com.example.android_16.model.OrdenCompra
import com.example.android_16.model.RolUsuario
import com.example.android_16.model.Resultado
import com.example.android_16.model.Usuario
import com.example.android_16.viewmodel.ClienteViewModel
import com.example.android_16.viewmodel.AdminViewModel
import com.example.android_16.viewmodel.CotizacionViewModel
import com.example.android_16.viewmodel.FacturacionViewModel
import com.example.android_16.viewmodel.IndicadoresViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

class TratoHechoUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun testCalculoNetoImpuestoYTotalItemCLP() {
        // Item: qty 2, price 100,000 CLP, discount 10%, IVA 19%
        val item = ItemCotizacion(
            id = "1",
            descripcion = "Servicio Test",
            unidad = "UN",
            cantidad = 2.0,
            precioUnitario = 100000.0,
            porcentajeDescuento = 10.0,
            porcentajeImpuesto = 19.0,
            esExento = false
        )

        // Net = 2 * 100000 * 0.9 = 180000 CLP
        val neto = item.calcularNeto(Moneda.CLP.decimales)
        assertEquals(BigDecimal("180000"), neto)

        // Tax = 180000 * 0.19 = 34200 CLP
        val impuesto = item.calcularImpuesto(Moneda.CLP.decimales)
        assertEquals(BigDecimal("34200"), impuesto)

        // Total Item = 180000 + 34200 = 214200 CLP
        val totalItem = item.calcularTotalItem(Moneda.CLP.decimales)
        assertEquals(BigDecimal("214200"), totalItem)
    }

    @Test
    fun testCalculoDecimalUSD() {
        // USD uses 2 decimals with HALF_UP rounding
        val item = ItemCotizacion(
            id = "2",
            descripcion = "Software SaaS",
            unidad = "LIC",
            cantidad = 3.0,
            precioUnitario = 125.55,
            porcentajeDescuento = 5.0,
            porcentajeImpuesto = 0.0,
            esExento = true
        )

        // Net = 3 * 125.55 * 0.95 = 357.8175 -> rounded to 2 decimals HALF_UP = 357.82 USD
        val neto = item.calcularNeto(Moneda.USD.decimales)
        assertEquals(BigDecimal("357.82"), neto)
    }

    @Test
    fun testFórmulaTasaAceptacionIndicadores() {
        val repo = LocalDatabaseRepository
        val viewModel = IndicadoresViewModel()

        val list = repo.cotizaciones.value
        val resumen = viewModel.calcularIndicadores(list)

        assertNotNull(resumen)
        assertTrue(resumen.tasaAceptacionPorcentaje >= 0.0)
    }

    @Test
    fun testDuplicarCotizacion() {
        val repo = LocalDatabaseRepository
        val original = repo.cotizaciones.value.first()

        // Authenticate user first
        repo.autenticar("juan@prismatec.cl", "1234")

        val copia = repo.duplicarCotizacion(original.id)
        assertNotNull(copia)
        assertEquals(EstadoCotizacion.BORRADOR, copia?.estadoComercial)
        assertTrue(copia?.id != original.id)
    }

    @Test
    fun mapeaIndicadorExternoConFechaYFuente() {
        val indicador = mapearIndicador(
            Moneda.USD,
            MindicadorValue("2026-11-30T03:00:00.000Z", 945.25)
        )

        assertNotNull(indicador)
        assertEquals(Moneda.USD, indicador?.moneda)
        assertEquals(945.25, indicador?.valorCLP ?: 0.0, 0.0)
        assertEquals("2026-11-30", indicador?.fecha.toString())
        assertEquals("Mindicador.cl", indicador?.fuente)
    }

    @Test
    fun rechazaIndicadorExternoSinFechaOVolumenValido() {
        assertEquals(
            null,
            mapearIndicador(Moneda.UF, MindicadorValue("fecha-invalida", 38420.0))
        )
        assertEquals(
            null,
            mapearIndicador(Moneda.UF, MindicadorValue("2026-11-30", 0.0))
        )
    }

    @Test
    fun datosDemoIncluyenOrdenYFacturaRelacionadas() {
        val repo = LocalDatabaseRepository

        assertTrue(repo.ordenesCompra.value.any { it.cotizacionId == "COT-1002" })
        assertTrue(repo.facturas.value.any { it.cotizacionId == "COT-1003" })
        assertEquals(
            EstadoCotizacion.FACTURADA,
            repo.cotizaciones.value.first { it.id == "COT-1003" }.estadoComercial
        )

        val cotizacionRemota = repo.cotizaciones.value.first()
        repo.aplicarCotizacionesDesdeServidor(listOf(cotizacionRemota))
        assertEquals(listOf(cotizacionRemota), repo.cotizaciones.value)
    }

    @Test
    fun snapshotNegocioSeSerializaYSeRestauraConFechas() {
        val repo = LocalDatabaseRepository
        val snapshot = repo.serializarSnapshotNegocio()

        assertTrue(snapshot.contains("COT-1003"))
        assertTrue(repo.restaurarSnapshotNegocio(snapshot))
        assertEquals(LocalDate.now().minusDays(8), repo.cotizaciones.value.first { it.id == "COT-1003" }.fechaCreacion)
        assertTrue(repo.facturas.value.any { it.id == "FAC-DEMO-1" })
        assertTrue(!repo.restaurarSnapshotNegocio("{json-invalido"))
    }

    @Test
    fun repositorioRechazaClienteDuplicadoYDesactivaCliente() {
        val repo = LocalDatabaseRepository
        assertTrue(repo.autenticar("juan@prismatec.cl", "1234") is com.example.android_16.model.ResultadoLogin.Exito)
        val duplicate = Cliente(
            id = "CLI-DUP-TEST",
            empresaId = "",
            usuarioPropietarioId = "",
            razonSocial = "Duplicado de prueba",
            rut = "77.123.456-7"
        )

        assertTrue(repo.agregarOActualizarCliente(duplicate)!!.contains("Ya existe"))
        repo.desactivarCliente("CLI-102")
        assertTrue(repo.clientes.value.first { it.id == "CLI-102" }.activo.not())
        repo.aplicarClienteDesdeServidor(repo.clientes.value.first { it.id == "CLI-102" }.copy(activo = true))
    }

    @Test
    fun envioCotizacionValidaEstadoItemsYCorreo() {
        val repo = LocalDatabaseRepository
        repo.autenticar("juan@prismatec.cl", "1234")
        val cotizacion = Cotizacion(
            id = "COT-UNIT-${System.nanoTime()}",
            folio = "COT-UNIT",
            empresaId = "EMP-001",
            usuarioPropietarioId = "USR-03",
            clienteId = "CLI-101",
            clienteNombre = "Constructora El Roble SpA",
            contactoEmail = "test@example.com",
            items = listOf(ItemCotizacion("ITM-TEST", "Servicio", "UN", 1.0, 100.0))
        )
        repo.guardarBorradorCotizacion(cotizacion)

        assertTrue(repo.enviarCotizacion(cotizacion.id, "sin-correo") is Resultado.Error)
        assertTrue(repo.enviarCotizacion(cotizacion.id, "test@example.com") is Resultado.Exito)
        assertTrue(repo.enviarCotizacion(cotizacion.id, "test@example.com") is Resultado.Error)
    }

    @Test
    fun facturacionRechazaOrdenYFacturaSinCamposRequeridos() {
        val viewModel = FacturacionViewModel()
        val aceptada = LocalDatabaseRepository.cotizaciones.value.first { it.id == "COT-1002" }
        viewModel.seleccionarCotizacion(aceptada)

        assertTrue(!viewModel.registrarOrdenCompra())
        assertTrue(viewModel.formState.value.errorOrden!!.contains("obligatorio"))
        assertTrue(!viewModel.registrarFactura())
        assertTrue(viewModel.formState.value.errorFactura!!.contains("obligatorio"))
    }

    @Test
    fun clienteViewModelValidaNombreRutYEmail() {
        val viewModel = ClienteViewModel()
        viewModel.prepararNuevoCliente()
        assertTrue(!viewModel.guardarCliente())
        assertNotNull(viewModel.formState.value.errorRazonSocial)
        assertNotNull(viewModel.formState.value.errorRut)

        viewModel.onRazonSocialChanged("Cliente de prueba")
        viewModel.onRutChanged("12.345.678-5")
        viewModel.onContactoEmailChanged(0, "correo-invalido")
        assertTrue(!viewModel.guardarCliente())
        assertNotNull(viewModel.formState.value.errorContactoEmail)
    }

    @Test
    fun cotizacionViewModelValidaClienteCorreoEItems() {
        val viewModel = CotizacionViewModel()
        viewModel.prepararNuevoBorrador()
        assertTrue(viewModel.enviarCotizacion() is Resultado.Error)
        assertNotNull(viewModel.formState.value.errorCliente)

        val cliente = LocalDatabaseRepository.clientes.value.first()
        viewModel.seleccionarCliente(cliente)
        viewModel.onContactoEmailChanged("invalido")
        assertTrue(viewModel.enviarCotizacion() is Resultado.Error)
        assertNotNull(viewModel.formState.value.errorEmail)

        viewModel.onContactoEmailChanged("demo@example.com")
        viewModel.eliminarItem(0)
        assertTrue(viewModel.enviarCotizacion() is Resultado.Error)
        assertNotNull(viewModel.formState.value.errorItems)
    }

    @Test
    fun cotizacionViewModelAdministraItemsMonedaDuplicadoYDescarte() {
        val repository = LocalDatabaseRepository
        repository.autenticar("juan@prismatec.cl", "1234")
        val viewModel = CotizacionViewModel()
        viewModel.prepararNuevoBorrador(repository.clientes.value.first())
        viewModel.agregarItem()
        viewModel.actualizarItem(1, "Servicio", "UN", -2.0, -50.0, 120.0, false)
        assertEquals(0.0, viewModel.formState.value.items[1].cantidad, 0.0)
        assertEquals(0.0, viewModel.formState.value.items[1].precioUnitario, 0.0)
        assertEquals(100.0, viewModel.formState.value.items[1].porcentajeDescuento, 0.0)

        viewModel.seleccionarMoneda(Moneda.USD)
        assertTrue(viewModel.formState.value.valorConversionCLP > 0)
        assertTrue(viewModel.guardarBorrador(modoOffline = true))
        val id = viewModel.formState.value.id
        assertTrue(viewModel.descartarBorrador(id))
        assertTrue(!viewModel.descartarBorrador(id))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun viewModelsManejanApiDesconectadaConFallbackLocal() = runTest {
        val clientes = ClienteViewModel()
        clientes.sincronizarClientes()
        val quotes = CotizacionViewModel()
        quotes.prepararNuevoBorrador(LocalDatabaseRepository.clientes.value.first())
        quotes.guardarBorrador()
        val billing = FacturacionViewModel()
        LocalDatabaseRepository.actualizarEstadoWebPlataforma("COT-1002", EstadoCotizacion.ACEPTADA)
        billing.seleccionarCotizacion(LocalDatabaseRepository.cotizaciones.value.first { it.id == "COT-1002" })
        billing.onNumeroOrdenChanged("OC-OFFLINE-${System.nanoTime()}")
        assertTrue(billing.registrarOrdenCompra())
        billing.onFolioFacturaChanged("FAC-OFFLINE-${System.nanoTime()}")
        assertTrue(billing.registrarFactura())
        advanceUntilIdle()

        assertTrue(LocalDatabaseRepository.ordenesCompra.value.any { it.numeroOrden.startsWith("OC-OFFLINE-") })
        assertTrue(LocalDatabaseRepository.facturas.value.any { it.folioFactura.startsWith("FAC-OFFLINE-") })
        assertTrue(LocalDatabaseRepository.cotizaciones.value.any { it.estadoComercial == EstadoCotizacion.FACTURADA })
        assertTrue(LocalDatabaseRepository.clientes.value.isNotEmpty())
        assertTrue(LocalDatabaseRepository.cotizaciones.value.isNotEmpty())
    }

    @Test
    fun indicadoresViewModelManejaExitoListaVaciaYError() = runTest {
        val dato = com.example.android_16.model.IndicadorEconomico(
            Moneda.USD, 950.0, LocalDate.now(), "test"
        )
        val exito = IndicadoresViewModel { listOf(dato) }
        exito.actualizarIndicadores()
        runCurrent()
        assertEquals(950.0, exito.indicadores.value.first { it.moneda == Moneda.USD }.valorCLP, 0.0)
        assertEquals(null, exito.errorIndicadores.value)

        val vacio = IndicadoresViewModel { emptyList() }
        vacio.actualizarIndicadores()
        runCurrent()
        assertNotNull(vacio.errorIndicadores.value)
        assertTrue(vacio.indicadores.value.isNotEmpty())

        val error = IndicadoresViewModel { throw IllegalStateException("sin red") }
        error.actualizarIndicadores()
        runCurrent()
        assertTrue(error.errorIndicadores.value!!.contains("No fue posible"))
        assertTrue(!error.cargandoIndicadores.value)
    }

    @Test
    fun indicadoresCalculaEstadosTasaYMontosSeparadosPorMoneda() {
        val viewModel = IndicadoresViewModel { emptyList() }
        val base = LocalDatabaseRepository.cotizaciones.value.first()
        val lista = listOf(
            base.copy(id = "IND-DRAFT", estadoComercial = EstadoCotizacion.BORRADOR),
            base.copy(id = "IND-SENT", estadoComercial = EstadoCotizacion.ENVIADA),
            base.copy(id = "IND-ACCEPT-CLP", estadoComercial = EstadoCotizacion.ACEPTADA, moneda = Moneda.CLP),
            base.copy(id = "IND-REJECT", estadoComercial = EstadoCotizacion.RECHAZADA),
            base.copy(id = "IND-BILLED-USD", estadoComercial = EstadoCotizacion.FACTURADA, moneda = Moneda.USD),
            base.copy(id = "IND-ACCEPT-UF", estadoComercial = EstadoCotizacion.ACEPTADA, moneda = Moneda.UF)
        )
        val resumen = viewModel.calcularIndicadores(lista)

        assertEquals(1, resumen.totalBorradores)
        assertEquals(1, resumen.totalEnviadas)
        assertEquals(2, resumen.totalAceptadas)
        assertEquals(1, resumen.totalRechazadas)
        assertEquals(1, resumen.totalFacturadas)
        assertEquals(75.0, resumen.tasaAceptacionPorcentaje, 0.0)
        assertTrue(resumen.montoAceptadoFacturadoCLP > BigDecimal.ZERO)
        assertTrue(resumen.montoAceptadoFacturadoUSD > BigDecimal.ZERO)
        assertTrue(resumen.montoAceptadoFacturadoUF > BigDecimal.ZERO)
        assertEquals(0.0, viewModel.calcularIndicadores(emptyList()).tasaAceptacionPorcentaje, 0.0)
    }

    @Test
    fun modelosDeDominioExponenLosCamposDeIntegracion() {
        val empresa = Empresa("EMP-T", "Empresa Test", "12-3", "Centro", "+5600", "test@example.com")
        assertEquals("EMP-T", empresa.id)
        assertEquals("Empresa Test", empresa.razonSocial)
        assertEquals("12-3", empresa.rut)
        assertEquals("Centro", empresa.direccion)
        assertEquals("+5600", empresa.telefono)
        assertEquals("test@example.com", empresa.emailEmisor)

        val usuario = Usuario("USR-T", empresa.id, "Test", "user@example.com", RolUsuario.ADMINISTRADOR, "EQ-1", false)
        assertEquals("USR-T", usuario.id)
        assertEquals(empresa.id, usuario.empresaId)
        assertEquals("Test", usuario.nombre)
        assertEquals("user@example.com", usuario.email)
        assertEquals(RolUsuario.ADMINISTRADOR, usuario.rol)
        assertEquals("EQ-1", usuario.equipoId)
        assertTrue(!usuario.activo)

        val contacto = Contacto("CON-T", "Contacto", "contacto@example.com", "+569")
        assertEquals("CON-T", contacto.id)
        assertEquals("Contacto", contacto.nombre)
        assertEquals("contacto@example.com", contacto.email)
        assertEquals("+569", contacto.telefono)

        val item = ItemCotizacion("ITM-T", "Servicio", "SER", 1.0, 10.0)
        assertEquals("ITM-T", item.id)
        assertEquals("Servicio", item.descripcion)
        assertEquals("SER", item.unidad)
        assertEquals(1.0, item.cantidad, 0.0)
        assertEquals(10.0, item.precioUnitario, 0.0)
    }

    @Test
    fun clienteViewModelSincronizaCreaActualizaYDesactivaConApiFalsa() = runTest {
        var remoto = listOf(
            ClienteDto("CLI-REMOTE", "Cliente remoto", "10.111.111-1", "Centro", true),
            ClienteDto("CLI-101", "Cliente inicial", "77.123.456-7", "Concepción", true)
        )
        var creado: ClienteDto? = null
        var actualizado: ClienteDto? = null
        var desactivado: String? = null
        val api = object : ClientesApi {
            override suspend fun listar() = remoto
            override suspend fun crear(cliente: ClienteDto): ClienteDto {
                creado = cliente
                remoto = remoto + cliente
                return cliente
            }
            override suspend fun actualizar(id: String, cliente: ClienteDto): ClienteDto {
                actualizado = cliente
                return cliente
            }
            override suspend fun desactivar(id: String) {
                desactivado = id
            }
        }
        val viewModel = ClienteViewModel(api)
        viewModel.sincronizarClientes()
        runCurrent()
        assertTrue(LocalDatabaseRepository.clientes.value.any { it.id == "CLI-REMOTE" })

        viewModel.prepararNuevoCliente()
        viewModel.onRazonSocialChanged("Alta remota")
        viewModel.onRutChanged("10.222.222-2")
        assertTrue(viewModel.guardarCliente())
        runCurrent()
        assertEquals("Alta remota", creado?.razonSocial)

        val existente = LocalDatabaseRepository.clientes.value.first { it.id == "CLI-101" }
        viewModel.cargarClienteParaEdicion(existente)
        viewModel.onDireccionChanged("Dirección actualizada")
        assertTrue(viewModel.guardarCliente())
        runCurrent()
        assertEquals("Dirección actualizada", actualizado?.direccion)

        viewModel.desactivarCliente("CLI-REMOTE")
        runCurrent()
        assertEquals("CLI-REMOTE", desactivado)
    }

    @Test
    fun clienteViewModelCubreEdicionContactosYGuardadoOffline() = runTest {
        val api = object : ClientesApi {
            override suspend fun listar() = emptyList<ClienteDto>()
            override suspend fun crear(cliente: ClienteDto) = cliente
            override suspend fun actualizar(id: String, cliente: ClienteDto) = cliente
            override suspend fun desactivar(id: String) = Unit
        }
        LocalDatabaseRepository.autenticar("juan@prismatec.cl", "1234")
        val viewModel = ClienteViewModel(api)
        viewModel.prepararNuevoCliente()
        viewModel.onContactoNombreChanged(-1, "Fuera de rango")
        viewModel.onContactoEmailChanged(0, "primero@example.com")
        viewModel.onContactoTelefonoChanged(0, "+56912345678")
        viewModel.agregarContacto()
        viewModel.onContactoNombreChanged(1, "Contacto adicional")
        viewModel.onContactoEmailChanged(1, "contacto@example.com")
        viewModel.onUbicacionCapturada(-33.4, -70.6)
        viewModel.onImagenCapturadaOSeleccionada("content://demo/image")
        viewModel.onRazonSocialChanged("Cliente nuevo persistente")
        viewModel.onRutChanged("10.333.333-3")
        assertTrue(viewModel.guardarCliente(modoOffline = true))
        runCurrent()

        val guardado = LocalDatabaseRepository.clientes.value.first { it.rut == "10.333.333-3" }
        assertEquals(-33.4, guardado.latitud!!, 0.0)
        assertEquals(-70.6, guardado.longitud!!, 0.0)
        assertEquals("content://demo/image", guardado.imagenUri)
        assertEquals("contacto@example.com", guardado.contactos.last().email)
        assertTrue(viewModel.estadoMicroservicio.value!!.contains("localmente"))
    }

    @Test
    fun adminViewModelValidaYRegistraFormularioDeUsuario() {
        val viewModel = AdminViewModel()
        assertTrue(!viewModel.crearUsuario())
        assertNotNull(viewModel.uiState.value.errorNombre)
        assertNotNull(viewModel.uiState.value.errorEmail)

        viewModel.onNombreChanged("Matías Demo")
        viewModel.onEmailChanged("correo-invalido")
        assertTrue(!viewModel.crearUsuario())
        assertNotNull(viewModel.uiState.value.errorEmail)

        viewModel.onEmailChanged("matias@example.com")
        viewModel.onRolChanged(com.example.android_16.model.RolUsuario.SUPERVISOR)
        assertTrue(viewModel.crearUsuario())
        assertNotNull(viewModel.uiState.value.mensajeExito)
        assertEquals("", viewModel.uiState.value.nombreNuevoUsuario)
    }
}
