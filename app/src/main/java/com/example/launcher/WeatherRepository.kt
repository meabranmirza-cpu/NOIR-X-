package com.example.launcher

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.core.compat.ApiCompat
import com.example.core.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "WeatherRepository"

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data object Loading : WeatherUiState
    data object Offline : WeatherUiState
    data object NeedsLocationPermission : WeatherUiState
    data class Available(val info: WeatherInfo) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherRepository(private val context: Context) {

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    suspend fun fetchLiveWeather(): WeatherUiState = withContext(Dispatchers.IO) {
        if (!ApiCompat.isNetworkConnected(context)) {
            return@withContext WeatherUiState.Offline
        }
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasCoarse) {
            return@withContext WeatherUiState.NeedsLocationPermission
        }

        val location = getBestLastKnownLocation()
            ?: return@withContext WeatherUiState.Error("Location unavailable. Enable device location.")

        return@withContext try {
            val url =
                "https://api.open-meteo.com/v1/forecast?latitude=${location.latitude}&longitude=${location.longitude}&current=temperature_2m,weather_code&timezone=auto"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext WeatherUiState.Error("Weather service error (${response.code})")
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val current = json.getJSONObject("current")
                val temp = current.getDouble("temperature_2m")
                val code = current.optInt("weather_code", 0)
                val tz = json.optString("timezone", "Local")
                    .substringAfterLast('/')
                    .replace('_', ' ')
                WeatherUiState.Available(
                    WeatherInfo(
                        temperatureC = temp,
                        conditionLabel = decodeWmoCode(code),
                        locationLabel = tz,
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Weather fetch failed", e)
            WeatherUiState.Error(e.localizedMessage ?: "Unable to fetch weather")
        }
    }

    @Suppress("MissingPermission")
    private fun getBestLastKnownLocation(): Location? {
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
            val providers = lm.getProviders(true)
            var best: Location? = null
            for (provider in providers) {
                val loc = lm.getLastKnownLocation(provider) ?: continue
                if (best == null || loc.accuracy < best.accuracy) {
                    best = loc
                }
            }
            best
        } catch (e: Exception) {
            null
        }
    }

    private fun decodeWmoCode(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55, 61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair"
    }
}
