package com.lifetshine.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationDestinationsTest {
    @Test
    fun navigationHasFivePortugueseAreas() {
        assertEquals(5, NavigationDestinations.all.size)
        assertEquals(
            listOf("Início", "Descobrir", "Criar", "Alertas", "Perfil"),
            NavigationDestinations.all.map { it.label }
        )
    }

    @Test
    fun everyAreaHasVisibleText() {
        NavigationDestinations.all.forEach {
            assertTrue(it.headline.isNotBlank())
            assertTrue(it.description.isNotBlank())
        }
    }
}
