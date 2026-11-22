package com.example.travelbuddy.ui.state

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelbuddy.R
import com.example.travelbuddy.data.GuideRepository
import com.example.travelbuddy.data.model.Guide
import com.example.travelbuddy.data.remote.NetworkModule
import com.google.gson.JsonParseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** Every state the list (and detail) screen can be in. */
sealed interface GuidesUiState {
    data object Loading : GuidesUiState
    data class Success(val guides: List<Guide>) : GuidesUiState

    /**
     * @param messageRes the text to show
     * @param httpCode filled in for server errors, used in the message
     */
    data class Error(@StringRes val messageRes: Int, val httpCode: Int? = null) : GuidesUiState
}

/**
 * Holds the screen state. It survives screen rotation, so the data is not downloaded again
 * every time the device is rotated.
 */
class GuidesViewModel : ViewModel() {

    private val repository = GuideRepository(NetworkModule.guidesApi)

    private val _uiState = MutableStateFlow<GuidesUiState>(GuidesUiState.Loading)
    val uiState: StateFlow<GuidesUiState> = _uiState.asStateFlow()

    init {
        loadGuides()
    }

    /** Fetches the data. Also used by the "Try again" button. */
    fun loadGuides() {
        _uiState.value = GuidesUiState.Loading

        // viewModelScope runs on the main thread, but the suspend call inside does not block it
        viewModelScope.launch {
            _uiState.value = try {
                val guides = repository.getGuides()
                if (guides.isEmpty()) {
                    GuidesUiState.Error(R.string.error_empty)
                } else {
                    GuidesUiState.Success(guides)
                }
            } catch (e: IOException) {
                // No connection, airplane mode, timeout, DNS failure...
                Log.e(TAG, "Network error", e)
                GuidesUiState.Error(R.string.error_no_internet)
            } catch (e: HttpException) {
                // The server answered with an error code such as 404 or 500
                Log.e(TAG, "HTTP error ${e.code()}", e)
                GuidesUiState.Error(R.string.error_server, e.code())
            } catch (e: JsonParseException) {
                // The JSON did not match our data classes
                Log.e(TAG, "Could not parse JSON", e)
                GuidesUiState.Error(R.string.error_unexpected_data)
            } catch (e: IllegalStateException) {
                Log.e(TAG, "Unexpected data", e)
                GuidesUiState.Error(R.string.error_unexpected_data)
            }
        }
    }

    private companion object {
        const val TAG = "GuidesViewModel"
    }
}
