package com.example.android_16.data

import com.example.android_16.BuildConfig
import com.example.android_16.model.Cliente
import okhttp3.Credentials
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class ClienteDto(
    val id: String,
    val razonSocial: String,
    val rut: String,
    val direccion: String = "",
    val activo: Boolean = true
)

interface ClientesApi {
    @GET("api/v1/clientes")
    suspend fun listar(): List<ClienteDto>

    @POST("api/v1/clientes")
    suspend fun crear(@Body cliente: ClienteDto): ClienteDto

    @PUT("api/v1/clientes/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body cliente: ClienteDto): ClienteDto

    @DELETE("api/v1/clientes/{id}")
    suspend fun desactivar(@Path("id") id: String)
}

object ClientesApiProvider {
    val servicio: ClientesApi by lazy {
        val basicAuth = BuildConfig.BACKEND_BASIC_AUTH
        val httpClient = OkHttpClient.Builder().apply {
            if (basicAuth.contains(':')) {
                addInterceptor { chain ->
                    val credential = Credentials.basic(
                        basicAuth.substringBefore(':'),
                        basicAuth.substringAfter(':')
                    )
                    val request = chain.request().newBuilder()
                        .header("Authorization", credential)
                        .build()
                    chain.proceed(request)
                }
            }
        }.build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.BACKEND_BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClientesApi::class.java)
    }
}

fun Cliente.toDto(): ClienteDto = ClienteDto(
    id = id,
    razonSocial = razonSocial,
    rut = rut,
    direccion = direccion,
    activo = activo
)