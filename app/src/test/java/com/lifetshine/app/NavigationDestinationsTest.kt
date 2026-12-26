package com.lifetshine.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationDestinationsTest {
    @Test
    fun navigationHasFacebookStyleVerticalSectionsInPortuguese() {
        assertEquals(
            listOf("Início", "Amigos", "Vídeos", "Marketplace", "Grupos", "Memórias", "Eventos", "Páginas", "Feeds", "Menu"),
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
