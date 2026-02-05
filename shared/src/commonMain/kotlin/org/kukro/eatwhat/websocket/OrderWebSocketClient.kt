package org.kukro.eatwhat.websocket

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.websocket.DefaultWebSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.kukro.eatwhat.BaseWSUrl
import org.kukro.eatwhat.jsonConfig
import org.kukro.eatwhat.models.OrderItem
import org.kukro.eatwhat.models.OrderMessage
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

object OrderWebSocketClient {

    private val _orders = MutableStateFlow(emptyList<OrderItem>())
    val orders = _orders.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    private var session: DefaultWebSocketSession? = null

    val client = HttpClient {
        install(WebSockets) {
            contentConverter = KotlinxWebsocketSerializationConverter(jsonConfig)
        }
    }

    suspend fun connect() {
        try {
            client.webSocket("$BaseWSUrl/orders") {
                session = this
                _isConnected.value = true

                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val text = frame.readText()
                        handleText(text)
                    }
                }
            }
        } catch (e: Exception) {
            println("connect error: ${e.message}")
        } finally {
            session = null
            _isConnected.value = false
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun addDish(name: String) {
        val json: OrderMessage =
            OrderMessage.AddDish(OrderItem(id = Uuid.generateV7().toString(), name = name))
        val msg = jsonConfig.encodeToString(json)
        session?.send(Frame.Text(msg))
    }

    suspend fun removeDish(id: String) {
        val json: OrderMessage = OrderMessage.RemoveDish(
            dishId = id
        )
        val msg = jsonConfig.encodeToString(json)
        session?.send(Frame.Text(msg))
    }

    private fun handleText(text: String) {
        val msg = jsonConfig.decodeFromString<OrderMessage>(text)

        when (msg) {
            is OrderMessage.OrderState -> {
                _orders.value = msg.items
            }

            else -> {

            }
        }
    }

    suspend fun reconnect() {
        connect()
    }
}