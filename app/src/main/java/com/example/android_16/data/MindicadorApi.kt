package com.example.android_16.data

import com.example.android_16.model.IndicadorEconomico
import com.example.android_16.model.Moneda
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.time.LocalDate

data class MindicadorValue(
    @SerializedName("fecha") val fecha: String,
    @SerializedName("valor") val valor: Double
)

data class MindicadorResponse(
    @SerializedName("serie") val serie: List<MindicadorValue> = emptyList()
)

interface MindicadorApi {
    @GET("{codigo}")
    suspend fun indicador(@Path("codigo") codigo: String): MindicadorResponse
}

class MindicadorRepository(
    private val api: MindicadorApi = Retrofit.Builder()
        .baseUrl("https://mindicador.cl/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(MindicadorApi::class.java)
) {
    suspend fun obtenerIndicadores(): List<IndicadorEconomico> = listOfNotNull(
        api.indicador("dolar").serie.firstOrNull()?.let { mapearIndicador(Moneda.USD, it) },
        api.indicador("uf").serie.firstOrNull()?.let { mapearIndicador(Moneda.UF, it) }
    )
}

fun mapearIndicador(moneda: Moneda, dato: MindicadorValue): IndicadorEconomico? {
    val fecha = runCatching { LocalDate.parse(dato.fecha.substringBefore('T')) }.getOrNull()
    if (fecha == null || !dato.valor.isFinite() || dato.valor <= 0.0) return null

    return IndicadorEconomico(
        moneda = moneda,
        valorCLP = dato.valor,
        fecha = fecha,
        fuente = "Mindicador.cl"
    )
}