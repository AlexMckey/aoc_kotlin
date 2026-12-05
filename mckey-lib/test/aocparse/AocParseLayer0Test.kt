package aocparse

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class AocParseLayer0Test {

    @Test
    fun `List Int lines 2019-01`() {
        assertEquals(listOf(12, 14, 1969), "12\n14\n1969".parse<List<Int>>())
        assertTrue(Parse.explain<List<Int>>("12\n14").contains("line"))
    }

    @Test
    fun `List and Array Int commas 2019-02`() {
        assertEquals(listOf(1, 9, 10, 3, 2, 3, 11, 0), "1,9,10,3,2,3,11,0".parse<List<Int>>())
        assertEquals(listOf(1, 2, 3), "1,2,3".parse<Array<Int>>().toList())
        assertEquals(intArrayOf(1, 2, 3).toList(), "1,2,3".parse<IntArray>().toList())
        assertTrue(Parse.explain<List<Int>>("1,2,3").contains("\",\""))
    }

    @Test
    fun `CSV with spaces still chooses comma`() {
        assertEquals(",", Parse.chooseSeparator("1, 2, 3"))
        assertEquals(listOf(1, 2, 3), "1, 2, 3".parse<List<Int>>())
    }

    @Test
    fun `trailing newline does not mask comma or whitespace`() {
        assertEquals(listOf(1, 2, 3), "1,2,3\n".parse<List<Int>>())
        assertEquals(listOf(1, 2, 3), "1,2,3\r\n".parse<List<Int>>())
        assertEquals(listOf(10, 20, 30), "10 20 30\n".parse<List<Int>>())
        assertEquals(listOf(12, 14), "12\n14\n".parse<List<Int>>())
    }

    @Test
    fun `whitespace list when no comma or newline`() {
        assertEquals(listOf(10, 20, 30), "10 20 30".parse<List<Int>>())
        assertTrue(Parse.explain<List<Int>>("10 20 30").contains("hws"))
    }

    @Test
    fun `List of pairs lines times spaces 2024-01`() {
        assertEquals(listOf(3 to 4, 1 to 2), "3   4\n1  2\n".parse<List<Pair<Int, Int>>>())
    }

    @Test
    fun `List of List Int lines times spaces`() {
        assertEquals(
            listOf(listOf(1, 2, 3), listOf(4, 5, 6)),
            "1 2 3\n4 5 6".parse<List<List<Int>>>()
        )
    }

    @Test
    fun `List of Digits banks 2025-03a`() {
        assertEquals(
            listOf(listOf(9, 8, 7), listOf(6, 5, 4)),
            "987\n654".parse<List<Digits>>().map { it.toList() }
        )
    }

    @Test
    fun `blocks combinator still explicit`() {
        val blocks = Parse.blocks(Parse.of<List<Int>>()).parse("1\n2\n\n3\n4")
        assertEquals(listOf(listOf(1, 2), listOf(3, 4)), blocks.getOrThrow())
    }

    @Test
    fun `Lines and Blocks wrappers force the break`() {
        assertEquals(listOf(1, 2, 3), "1\n2\n3".parse<Lines<Int>>().toList())
        val blocks = "1\n2\n\n3\n4".parse<Blocks<List<Int>>>()
        assertEquals(listOf(listOf(1, 2), listOf(3, 4)), blocks.toList())
    }

    @Test
    fun `Set via ladder`() {
        assertEquals(setOf(1, 2, 3), "1,2,1,3".parse<Set<Int>>())
    }

    @Test
    fun `Triple whitespace product`() {
        assertEquals(Triple(1, 2, 3), "1  2   3".parse<Triple<Int, Int, Int>>())
    }

    @Test
    fun `empty list`() {
        assertEquals(emptyList(), "".parse<List<Int>>())
    }

    @Test
    fun `double comma is not a missing int`() {
        val err = "1,,2".parseOrError<List<Int>>()
        assertTrue(err.isErr, err.toString())
        val text = err.errorOrNull()!!.toString()
        assertTrue(text.contains("^"), text)
    }

    @Test
    fun `no Parse String use Word Line Rest`() {
        val err = assertFailsWith<IllegalStateException> { "hello".parse<String>() }
        assertTrue(err.message!!.contains("No Parse"), err.message)
        assertEquals("hello", "hello".parse<Word>().value)
        assertTrue("hello world".parseOrError<Word>().isErr)
        assertEquals("hello world", "hello world".parse<Rest>().value)
    }

    @Test
    fun `unknown data class fails clearly`() {
        data class Point(val x: Int, val y: Int)
        val err = assertFailsWith<IllegalStateException> { "1 2".parse<Point>() }
        assertTrue(err.message!!.contains("No Parse"), err.message)
    }

    @Test
    fun `register custom type`() {
        data class Tag(val s: String)
        Parse.register(Parse.word.map { Tag(it.value) })
        assertEquals(Tag("COM"), "COM".parse<Tag>())
    }

    @Test
    fun `of parseAll via Parse of`() {
        assertEquals(listOf(12, 14), Parse.of<List<Int>>().parse("12\n14").getOrThrow())
    }

    @Test
    fun `nullable type is not auto derived`() {
        val err = assertFailsWith<IllegalStateException> { "".parse<Int?>() }
        assertTrue(err.message!!.contains("Parse<A?>") || err.message!!.contains("No Parse"), err.message)
    }
}
