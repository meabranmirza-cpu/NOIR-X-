package com.example.visualsearch

import android.app.Application
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.compat.ApiCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "CircleSearchVM"

sealed interface CircleSearchUiState {
    data object Idle : CircleSearchUiState
    data object Analyzing : CircleSearchUiState
    data class Success(val result: CircleSearchResult) : CircleSearchUiState
    data class Error(val message: String) : CircleSearchUiState
}

class CircleSearchViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext ?: application
    private val repository by lazy { CircleToSearchRepository() }

    val sourceBitmap: StateFlow<Bitmap?> = ScreenCaptureBridge.capturedBitmap
    val captureError: StateFlow<String?> = ScreenCaptureBridge.captureError

    private val _uiState = MutableStateFlow<CircleSearchUiState>(CircleSearchUiState.Idle)
    val uiState: StateFlow<CircleSearchUiState> = _uiState.asStateFlow()

    fun loadPickedImage(uri: Uri) {
        viewModelScope.launch {
            try {
                val bmp = withContext(Dispatchers.IO) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(appContext.contentResolver, uri)
                        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                            decoder.isMutableRequired = true
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(appContext.contentResolver, uri)
                    }
                }
                ScreenCaptureBridge.setPickedBitmap(bmp)
                _uiState.value = CircleSearchUiState.Idle
            } catch (e: Exception) {
                Log.e(TAG, "Failed loading picked image", e)
                _uiState.value = CircleSearchUiState.Error("Unable to load selected image.")
            }
        }
    }

    fun analyzeNormalizedCrop(
        leftFraction: Float,
        topFraction: Float,
        rightFraction: Float,
        bottomFraction: Float,
        query: String
    ) {
        val full = sourceBitmap.value
        if (full == null) {
            _uiState.value = CircleSearchUiState.Error("Capture screen or pick an image first.")
            return
        }
        if (!ApiCompat.isNetworkConnected(appContext)) {
            _uiState.value = CircleSearchUiState.Error("Visual search requires an active internet connection.")
            return
        }

        viewModelScope.launch {
            _uiState.value = CircleSearchUiState.Analyzing
            try {
                val cropped = withContext(Dispatchers.Default) {
                    val l = (leftFraction.coerceIn(0f, 0.95f) * full.width).toInt()
                    val t = (topFraction.coerceIn(0f, 0.95f) * full.height).toInt()
                    val r = (rightFraction.coerceIn(0.05f, 1f) * full.width).toInt()
                    val b = (bottomFraction.coerceIn(0.05f, 1f) * full.height).toInt()
                    val w = (r - l).coerceAtLeast(32).coerceAtMost(full.width - l)
                    val h = (b - t).coerceAtLeast(32).coerceAtMost(full.height - t)
                    Bitmap.createBitmap(full, l, t, w, h)
                }
                val res = repository.analyzeSelection(cropped, query)
                _uiState.value = CircleSearchUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                _uiState.value = CircleSearchUiState.Error("Visual search timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Visual analysis failed", e)
                _uiState.value = CircleSearchUiState.Error(
                    e.localizedMessage ?: "Visual search failed."
                )
            }
        }
    }

    fun reset() {
        ScreenCaptureBridge.clear()
        _uiState.value = CircleSearchUiState.Idle
    }
}
