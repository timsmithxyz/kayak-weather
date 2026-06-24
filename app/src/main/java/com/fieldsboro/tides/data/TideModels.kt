package com.fieldsboro.tides.data

import com.google.gson.annotations.SerializedName

/**
 * Raw response from the NOAA Tides & Currents "datagetter" endpoint when called
 * with product=predictions and interval=hilo.
 *
 * Example payload:
 * {
 *   "predictions": [
 *     {"t":"2026-06-24 06:04", "v":"0.858", "type":"L"},
 *     {"t":"2026-06-24 11:06", "v":"7.085", "type":"H"}
 *   ]
 * }
 *
 * On error the API instead returns {"error": {"message": "..."}}.
 */
data class PredictionsResponse(
    @SerializedName("predictions") val predictions: List<TidePrediction>? = null,
    @SerializedName("error") val error: ApiError? = null,
)

data class TidePrediction(
    /** Local time of the tide event, formatted "yyyy-MM-dd HH:mm". */
    @SerializedName("t") val time: String,
    /** Predicted water level. */
    @SerializedName("v") val value: String,
    /** "H" for high tide, "L" for low tide. */
    @SerializedName("type") val type: String,
)

data class ApiError(
    @SerializedName("message") val message: String? = null,
)
