package org.kukro.eatwhat.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class OrderMessage {
    @Serializable
    @SerialName("AddDish")
    data class AddDish(val order: OrderItem) : OrderMessage()

    @Serializable
    @SerialName("RemoveDish")
    data class RemoveDish(val dishId: String) : OrderMessage()

    @Serializable
    @SerialName("OrderState")
    data class OrderState(val items: List<OrderItem>) : OrderMessage()
}