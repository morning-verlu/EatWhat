package org.kukro.eatwhat

import io.ktor.websocket.DefaultWebSocketSession
import org.kukro.eatwhat.models.OrderItem
import java.util.concurrent.ConcurrentHashMap

object OrderStore {
    private val sessions = mutableSetOf<DefaultWebSocketSession>()
    private val orders = ConcurrentHashMap<String, OrderItem>()

    fun addSession(session: DefaultWebSocketSession) {
        sessions.add(session)
    }

    fun removeSession(session: DefaultWebSocketSession) {
        sessions.remove(session)
    }

    fun addDish(orderItem: OrderItem) {
        if (orderItem.name.isBlank()) return
        orders[orderItem.id] = orderItem
    }

    fun removeDish(id: String) {
        orders.remove(id)
    }

    fun getSessions(): Set<DefaultWebSocketSession> = sessions.toSet()
    fun getOrders(): List<OrderItem> = orders.values.toList()
}