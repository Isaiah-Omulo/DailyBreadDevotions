package com.nyandori.dailybreaddevotions.core.data.model

import com.google.firebase.firestore.PropertyName

/**
 * Represents the "Facts" object within a Novena.
 * It uses @PropertyName to map JSON keys with spaces to standard Kotlin property names.
 */
data class NovenaFacts(
    @get:PropertyName("Birth") @set:PropertyName("Birth")
    var birth: String = "",

    @get:PropertyName("Death") @set:PropertyName("Death")
    var death: String = "",

    @get:PropertyName("Feastday") @set:PropertyName("Feastday")
    var feastday: String = "",

    @get:PropertyName("Novena Starts") @set:PropertyName("Novena Starts")
    var novenaStarts: String = "",

    @get:PropertyName("Patron") @set:PropertyName("Patron")
    var patron: String = ""
)