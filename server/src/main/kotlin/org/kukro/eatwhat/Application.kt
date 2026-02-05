package org.kukro.eatwhat

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.pingPeriod
import io.ktor.server.websocket.timeout
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import org.kukro.eatwhat.models.OrderItem
import org.kukro.eatwhat.models.OrderMessage
import kotlin.time.Duration.Companion.seconds

fun main() {
    embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(WebSockets) {
        pingPeriod = 15.seconds
        timeout = 15.seconds
        maxFrameSize = Long.MAX_VALUE
        masking = false
    }

    install(ContentNegotiation) {
        json(jsonConfig)
    }

    routing {
        get("/") {
            call.respondText("Ktor: ${Greeting().greet()}")
        }

        webSocket("/orders") {
            OrderStore.addSession(this)

            try {
                val orders: List<OrderItem> = OrderStore.getOrders()
                val orderStateMessage: OrderMessage = OrderMessage.OrderState(orders)
                send(Frame.Text(jsonConfig.encodeToString(orderStateMessage)))

                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val text = frame.readText()
                        handleClientMessage(text)
                    }
                }

            } catch (e: Exception) {
                println("WebSocket error: ${e.localizedMessage}")
            } finally {
                OrderStore.removeSession(this)
            }

        }
    }
}

private suspend fun handleClientMessage(text: String) {
    val message = jsonConfig.decodeFromString<OrderMessage>(text)

    when (message) {
        is OrderMessage.AddDish -> {
            OrderStore.addDish(message.order)
            broadcastOrderState()
        }

        is OrderMessage.RemoveDish -> {
            OrderStore.removeDish(message.dishId)
            broadcastOrderState()
        }

        else -> {

        }

    }
}

private suspend fun broadcastOrderState() {
    val orders = OrderStore.getOrders()
    val sessions = OrderStore.getSessions()
    val msg: OrderMessage = OrderMessage.OrderState(items = orders)
    val json = jsonConfig.encodeToString(msg)

    sessions.forEach { session ->
        try {
            session.send(Frame.Text(json))
        } catch (e: Exception) {
            println("Failed to send: ${e.localizedMessage}")
        }
    }
}
