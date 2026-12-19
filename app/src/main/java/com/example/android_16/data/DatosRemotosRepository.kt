package com.example.android_16.data

import com.example.android_16.model.Cliente
import com.example.android_16.model.EstadoSincronizacion
import com.example.android_16.model.Cotizacion

data class CatalogosDto(
    val monedas: List<MonedaCatalogoDto>,
    val estadosCotizacion: List<OpcionCatalogoDto>
)

data class MonedaCatalogoDto(
    val codigo: String,
    val simbolo: String,
    val decimales: Int
)

data class OpcionCatalogoDto(
    val codigo: String,
    val etiqueta: String
)

object DatosRemotosRepository {
    suspend fun cargarCatalogos(): CatalogosDto = RegistrosApiProvider.listarCatalogos()

    suspend fun sincronizarClientes() {
        val locales = LocalDatabaseRepository.clientes.value.associateBy { it.id }
        val remotos = ClientesApiProvider.servicio.listar().map { remoto ->
            val local = locales[remoto.id]
            Cliente(
                id = remoto.id,
                empresaId = local?.empresaId.orEmpty(),
                usuarioPropietarioId = local?.usuarioPropietarioId.orEmpty(),
                razonSocial = remoto.razonSocial,
                rut = remoto.rut,
                direccion = remoto.direccion,
                latitud = local?.latitud,
                longitud = local?.longitud,
                imagenUri = local?.imagenUri,
                contactos = local?.contactos.orEmpty(),
                activo = remoto.activo,
                estadoSync = EstadoSincronizacion.SINCRONIZADO
            )
        }
        LocalDatabaseRepository.reemplazarClientesDesdeServidor(remotos)
    }

    suspend fun sincronizarCotizaciones() {
        val remotas: List<Cotizacion> = RegistrosApiProvider.listarCotizaciones()
        LocalDatabaseRepository.aplicarCotizacionesDesdeServidor(remotas)
    }
}