package org.kukro.eatwhat

import kotlinx.serialization.json.Json

val jsonConfig = Json {
    prettyPrint = true
    isLenient = true
    ignoreUnknownKeys = true
}
