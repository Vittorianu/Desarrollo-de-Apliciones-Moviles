package com.example.android_16.data

import com.example.android_16.BuildConfig
import com.example.android_16.model.Cotizacion
import com.example.android_16.model.Factura
import com.example.android_16.model.OrdenCompra
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonDeserializer
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializer
import okhttp3.Credentials
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.time.LocalDate

data class RegistroRemotoDto(
    val id: String,
    val tipoRecurso: String,
    val contenidoJson: String
)

interface RegistrosApi {
    @GET("api/v1/cotizaciones")
    suspend fun listarCotizaciones(): List<RegistroRemotoDto>

    @GET("api/v1/catalogos")
    suspend fun listarCatalogos(): CatalogosDto

    @GET("api/v1/cotizaciones/{id}")
    suspend fun obtenerCotizacion(@Path("id") id: String): RegistroRemotoDto

    @POST("api/v1/cotizaciones")
    suspend fun crearCotizacion(@Body payload: JsonElement): RegistroRemotoDto

    @PUT("api/v1/cotizaciones/{id}")
    suspend fun actualizarCotizacion(@Path("id") id: String, @Body payload: JsonElement): RegistroRemotoDto

    @DELETE("api/v1/cotizaciones/{id}")
    suspend fun eliminarCotizacion(@Path("id") id: String)

    @GET("api/v1/ordenes-compra/{id}")
    suspend fun obtenerOrden(@Path("id") id: String): RegistroRemotoDto

    @POST("api/v1/ordenes-compra")
    suspend fun crearOrden(@Body payload: JsonElement): RegistroRemotoDto

    @PUT("api/v1/ordenes-compra/{id}")
    suspend fun actualizarOrden(@Path("id") id: String, @Body payload: JsonElement): RegistroRemotoDto

    @GET("api/v1/facturas/{id}")
    suspend fun obtenerFactura(@Path("id") id: String): RegistroRemotoDto

    @POST("api/v1/facturas")
    suspend fun crearFactura(@Body payload: JsonElement): RegistroRemotoDto

    @PUT("api/v1/facturas/{id}")
    suspend fun actualizarFactura(@Path("id") id: String, @Body payload: JsonElement): RegistroRemotoDto
}

object RegistrosApiProvider {
    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(LocalDate::class.java, JsonSerializer<LocalDate> { value, _, _ -> JsonPrimitive(value.toString()) })
        .registerTypeAdapter(LocalDate::class.java, JsonDeserializer<LocalDate> { json, _, _ -> LocalDate.parse(json.asString) })
        .create()

    val servicio: RegistrosApi by lazy {
        val basicAuth = BuildConfig.BACKEND_BASIC_AUTH
        val httpClient = OkHttpClient.Builder().apply {
            if (basicAuth.contains(':')) {
                addInterceptor { chain ->
                    val authorization = Credentials.basic(
                        basicAuth.substringBefore(':'),
                        basicAuth.substringAfter(':')
                    )
                    chain.proceed(chain.request().newBuilder().header("Authorization", authorization).build())
                }
            }
        }.build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.BACKEND_BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(RegistrosApi::class.java)
    }

    suspend fun listarCotizaciones(): List<Cotizacion> = servicio.listarCotizaciones().mapNotNull { registro ->
        runCatching { gson.fromJson(registro.contenidoJson, Cotizacion::class.java) }.getOrNull()
    }

    suspend fun listarCatalogos(): CatalogosDto = servicio.listarCatalogos()

    suspend fun guardarCotizacion(cotizacion: Cotizacion) {
        val payload = gson.toJsonTree(cotizacion)
        try {
            servicio.obtenerCotizacion(cotizacion.id)
            servicio.actualizarCotizacion(cotizacion.id, payload)
        } catch (error: HttpException) {
            if (error.code() != 404) throw error
            servicio.crearCotizacion(payload)
        }
    }

    suspend fun eliminarCotizacion(id: String) = servicio.eliminarCotizacion(id)

    suspend fun guardarOrden(orden: OrdenCompra) {
        val payload = gson.toJsonTree(orden)
        try {
            servicio.obtenerOrden(orden.id)
            servicio.actualizarOrden(orden.id, payload)
        } catch (error: HttpException) {
            if (error.code() != 404) throw error
            servicio.crearOrden(payload)
        }
    }

    suspend fun guardarFactura(factura: Factura) {
        val payload = gson.toJsonTree(factura)
        try {
            servicio.obtenerFactura(factura.id)
            servicio.actualizarFactura(factura.id, payload)
        } catch (error: HttpException) {
            if (error.code() != 404) throw error
            servicio.crearFactura(payload)
        }
    }
}