package com.example.travelbuddy.data.model

/** The clean model the UI works with (no nulls, ready to display). */
data class Guide(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val website: String,
    val street: String,
    val suite: String,
    val city: String,
    val zipcode: String,
    val lat: Double?,
    val lng: Double?,
    val companyName: String,
    val catchPhrase: String
) {
    /** Two letters shown in the round avatar, e.g. "LG" for "Leanne Graham". */
    val initials: String
        get() {
            val words = name.split(' ').filter { it.isNotBlank() }
            return when {
                words.isEmpty() -> "?"
                words.size == 1 -> words.first().take(1).uppercase()
                else -> (words.first().take(1) + words.last().take(1)).uppercase()
            }
        }

    /** The address as one line, e.g. "Kulas Light, Apt. 556, Gwenborough". */
    val addressLine: String
        get() = listOf(street, suite, city).filter { it.isNotBlank() }.joinToString(", ")

    /** Phone number reduced to what the dialer needs (digits and +), without the extension. */
    val dialNumber: String
        get() = phone.substringBefore('x').filter { it.isDigit() || it == '+' }

    /** Website with a scheme, because the API returns values like "hildegard.org". */
    val websiteUrl: String
        get() = if (website.startsWith("http")) website else "https://$website"
}
