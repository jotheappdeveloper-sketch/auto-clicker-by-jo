package com.jo.autoclicker

import com.jo.autoclicker.data.local.db.entity.ClickTargetEntity
import com.jo.autoclicker.data.local.db.entity.ProfileEntity
import com.jo.autoclicker.data.mapper.toDomain
import com.jo.autoclicker.data.mapper.toEntity
import com.jo.autoclicker.domain.model.TargetMode
import com.jo.autoclicker.domain.model.StopMode
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    @Test
    fun testProfileMapper() {
        val entity = ProfileEntity(
            id = 12L,
            name = "Test Profile",
            mode = "MULTI",
            clickDelayMs = 500L,
            swipeDelayMs = 600L,
            swipeDurationMs = 700L,
            stopMode = "CYCLE_COUNT",
            stopCycles = 15,
            stopTimeMinutes = 20,
            isActive = true
        )

        val domain = entity.toDomain()

        assertEquals(12L, domain.id)
        assertEquals("Test Profile", domain.name)
        assertEquals(TargetMode.MULTI, domain.mode)
        assertEquals(500L, domain.clickDelayMs)
        assertEquals(StopMode.CYCLE_COUNT, domain.stopMode)
        assertEquals(15, domain.stopCycles)

        val backToEntity = domain.toEntity(isActive = true)
        assertEquals(entity, backToEntity)
    }

    @Test
    fun testClickTargetMapper() {
        val entity = ClickTargetEntity(
            id = 5L,
            profileId = 12L,
            x = 100f,
            y = 200f,
            delayMs = 10L,
            label = "Tap 1",
            orderIndex = 2
        )

        val domain = entity.toDomain()

        assertEquals(5L, domain.id)
        assertEquals(12L, domain.profileId)
        assertEquals(100f, domain.x)
        assertEquals(200f, domain.y)
        assertEquals(10L, domain.delayMs)
        assertEquals("Tap 1", domain.label)
        assertEquals(2, domain.order)

        val backToEntity = domain.toEntity()
        assertEquals(entity, backToEntity)
    }
}
