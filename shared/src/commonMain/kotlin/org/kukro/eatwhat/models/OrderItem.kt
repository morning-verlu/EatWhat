package org.kukro.eatwhat.models

import kotlinx.serialization.Serializable

@Serializable
data class OrderItem(
    val id: String,
    val name: String,
)
