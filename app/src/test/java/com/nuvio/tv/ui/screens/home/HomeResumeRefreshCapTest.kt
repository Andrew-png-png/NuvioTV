package com.nuvio.tv.ui.screens.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeResumeRefreshCapTest {
    private val order = listOf("c", "a", "b", "d")
    private val many = (1..20).map { "r$it" }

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

    @Test
    fun `focused row and the three after it are added`() {
        val result = takeInHomeOrder(many.shuffled(), many, 12, isFocused = { it == "r15" }) { it }
        assertEquals(many.take(12) + listOf("r15", "r16", "r17", "r18"), result)
    }

    @Test
    fun `focused row inside the top rows adds nothing extra`() {
        assertEquals(many.take(12), takeInHomeOrder(many, many, 12, isFocused = { it == "r3" }) { it })
    }

    @Test
    fun `focus near the end is clipped`() {
        assertEquals(many.take(12) + listOf("r19", "r20"), takeInHomeOrder(many, many, 12, isFocused = { it == "r19" }) { it })
    }
}
