package com.wanttoseeyourreality.cocai.vision

import org.junit.Assert.assertEquals
import org.junit.Test

class LootValueParserTest {
    @Test
    fun parsesResourceValuesOnTheSameLine() {
        val result = LootValueParser.parse(
            listOf("Gold 1,234,567", "Elixir 2.5M", "Dark Elixir 12.4K")
        )

        assertEquals(1_234_567L, result.gold)
        assertEquals(2_500_000L, result.elixir)
        assertEquals(12_400L, result.darkElixir)
    }

    @Test
    fun parsesNumberOnTheLineImmediatelyAfterItsLabel() {
        val result = LootValueParser.parse(
            listOf("Gold", "987,654", "Elixir", "1.2M", "Dark Elixir", "8,765")
        )

        assertEquals(987_654L, result.gold)
        assertEquals(1_200_000L, result.elixir)
        assertEquals(8_765L, result.darkElixir)
    }

    @Test
    fun doesNotConfuseDarkElixirWithElixir() {
        val result = LootValueParser.parse(listOf("Dark Elixir 7,500", "Elixir 90,000"))

        assertEquals(7_500L, result.darkElixir)
        assertEquals(90_000L, result.elixir)
    }

    @Test
    fun leavesMissingResourcesAsNull() {
        val result = LootValueParser.parse(listOf("Gold 12,345"))

        assertEquals(12_345L, result.gold)
        assertEquals(null, result.elixir)
        assertEquals(null, result.darkElixir)
    }
}
