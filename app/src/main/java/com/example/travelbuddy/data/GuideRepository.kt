package com.example.travelbuddy.data

import com.example.travelbuddy.data.model.Guide
import com.example.travelbuddy.data.remote.GuidesApi
import com.example.travelbuddy.data.remote.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The single place the rest of the app asks for guide data. */
class GuideRepository(private val api: GuidesApi) {

    /**
     * Downloads the guides. The network request itself runs off the main thread
     * (Retrofit does that for suspend functions); the mapping is moved to a
     * background dispatcher as well.
     *
     * Throws IOException / HttpException / JsonParseException on failure,
     * which the ViewModel turns into a readable message.
     */
    suspend fun getGuides(): List<Guide> {
        val dtos = api.getGuides()
        return withContext(Dispatchers.Default) {
            dtos.mapNotNull { it.toGuide() }
        }
    }

    /** Converts the raw JSON model to the UI model. Items without an id or name are skipped. */
    private fun UserDto.toGuide(): Guide? {
        val guideId = id ?: return null
        val guideName = name ?: return null

        return Guide(
            id = guideId,
            name = guideName,
            username = username.orEmpty(),
            email = email.orEmpty(),
            phone = phone.orEmpty(),
            website = website.orEmpty(),
            street = address?.street.orEmpty(),
            suite = address?.suite.orEmpty(),
            city = address?.city.orEmpty(),
            zipcode = address?.zipcode.orEmpty(),
            lat = address?.geo?.lat?.toDoubleOrNull(),
            lng = address?.geo?.lng?.toDoubleOrNull(),
            companyName = company?.name.orEmpty(),
            catchPhrase = company?.catchPhrase.orEmpty()
        )
    }
}
