package com.nuvio.tv.ui.screens.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeResumeRefreshCapTest {
    private val order = listOf("c", "a", "b", "d")

    @Test
    fun `keeps top rows in home order`() {
        assertEquals(listOf("c", "a"), takeInHomeOrder(listOf("a", "b", "c", "d"), order, 2) { it })
    }

    @Test
    fun `unknown keys go last`() {
        assertEquals("c", takeInHomeOrder(listOf("z", "y", "c"), order, 2) { it }.first())
        assertEquals("c", takeInHomeOrder(listOf("z", "c"), order, 1) { it }.single())
    }

    @Test
    fun `under the limit returns everything`() {
        assertEquals(listOf("b", "a"), takeInHomeOrder(listOf("b", "a"), order, 5) { it })
    }
}
