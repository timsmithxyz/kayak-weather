package com.fieldsboro.tides.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for the NOAA Tides & Currents API.
 * Base URL: https://api.tidesandcurrents.noaa.gov/api/prod/
 */
interface NoaaApi {

    @GET("datagetter")
    suspend fun getHiLoPredictions(
        @Query("begin_date") beginDate: String, // yyyyMMdd
        @Query("end_date") endDate: String,     // yyyyMMdd
        @Query("station") station: String = STATION_FIELDSBORO,
        @Query("product") product: String = "predictions",
        @Query("interval") interval: String = "hilo",
        @Query("datum") datum: String = "MLLW",
        @Query("time_zone") timeZone: String = "lst_ldt",
        @Query("units") units: String = "english",
        @Query("format") format: String = "json",
        @Query("application") application: String = "FieldsboroTidesAndroid",
    ): PredictionsResponse

    companion object {
        const val BASE_URL = "https://api.tidesandcurrents.noaa.gov/api/prod/"
        /** Fieldsboro, NJ (Delaware River). */
        const val STATION_FIELDSBORO = "8539487"

        fun create(): NoaaApi =
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(NoaaApi::class.java)
    }
}
