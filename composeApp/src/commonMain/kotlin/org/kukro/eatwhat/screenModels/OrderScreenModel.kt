package org.kukro.eatwhat.screenModels

import cafe.adriel.voyager.core.model.ScreenModel
import org.kukro.eatwhat.websocket.OrderWebSocketClient

class OrderScreenModel : ScreenModel {
    val orders = OrderWebSocketClient.orders
    val isConnected = OrderWebSocketClient.isConnected

    suspend fun connect() {
        OrderWebSocketClient.connect()

    }

    suspend fun addDish(name: String) {
        OrderWebSocketClient.addDish(name)
    }

    suspend fun removeDish(id: String) {
        OrderWebSocketClient.removeDish(id)
    }

    suspend fun reconnect() {
        OrderWebSocketClient.reconnect()
    }
}