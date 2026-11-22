package com.example.travelbuddy.data.remote

/**
 * These classes mirror the JSON returned by
 * GET https://jsonplaceholder.typicode.com/users
 *
 * One element of the array looks like this:
 * {
 *   "id": 1,
 *   "name": "Leanne Graham",
 *   "username": "Bret",
 *   "email": "Sincere@april.biz",
 *   "address": {
 *     "street": "Kulas Light",
 *     "suite": "Apt. 556",
 *     "city": "Gwenborough",
 *     "zipcode": "92998-3874",
 *     "geo": { "lat": "-37.3159", "lng": "81.1496" }
 *   },
 *   "phone": "1-770-736-8031 x56442",
 *   "website": "hildegard.org",
 *   "company": {
 *     "name": "Romaguera-Crona",
 *     "catchPhrase": "Multi-layered client-server neural-net",
 *     "bs": "harness real-time e-markets"
 *   }
 * }
 *
 * Gson does not enforce Kotlin null-safety, so every field is nullable here.
 * GuideRepository turns these into a clean, non-null [com.example.travelbuddy.data.model.Guide].
 */
data class UserDto(
    val id: Int?,
    val name: String?,
    val username: String?,
    val email: String?,
    val address: AddressDto?,
    val phone: String?,
    val website: String?,
    val company: CompanyDto?
)

data class AddressDto(
    val street: String?,
    val suite: String?,
    val city: String?,
    val zipcode: String?,
    val geo: GeoDto?
)

// The API sends the coordinates as strings, e.g. "-37.3159"
data class GeoDto(
    val lat: String?,
    val lng: String?
)

data class CompanyDto(
    val name: String?,
    val catchPhrase: String?,
    val bs: String?
)
