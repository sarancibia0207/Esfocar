package com.example.esfocar.data

import com.example.esfocar.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Se configura en gradle.properties (ESFOCAR_API_URL)
    private const val URL_FERIADOS = "https://date.nager.at/"

    private val http: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(
                HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
            )
        }
        builder.build()
    }

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(http)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    /** Microservicio propio Spring Boot. */
    val esfocarApi: EsfocarApi by lazy { retrofit(BuildConfig.API_URL).create(EsfocarApi::class.java) }

    /** API externa de feriados. */
    val feriadosApi: FeriadosApi by lazy { retrofit(URL_FERIADOS).create(FeriadosApi::class.java) }
}
