package com.omnipad.data.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ControllerLayoutSerializationTest {

    @Test
    fun defaultLayoutCanBeSerializedAndRestored() {
        val original = BuiltInLayouts.DEFAULT_GAMEPAD

        val json = Json.encodeToString(original)

        val restored = Json.decodeFromString<ControllerLayout>(json)

        assertEquals(original, restored)
    }
}