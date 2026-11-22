package com.example.travelbuddy.data.remote

import retrofit2.http.GET

/**
 * The Retrofit interface. `suspend` means Retrofit runs the request on a background thread
 * and resumes the calling coroutine with the result, so it never blocks the main thread.
 */
interface GuidesApi {

    /** Returns the list of users, which this app presents as local guides. */
    @GET("users")
    suspend fun getGuides(): List<UserDto>

    companion object {
        const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    }
}
