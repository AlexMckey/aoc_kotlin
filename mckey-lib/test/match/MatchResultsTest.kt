package match

import kotlin.test.*
import org.junit.jupiter.api.Test

class MatchResultsTest {

    // ==================== int ====================
    @Test
    fun `int extracts named group as Int`() {
        val regex = Regex("""age=(?<age>\d+)""")
        val match = regex.find("age=25")!!
        assertEquals(25, match.int("age"))
    }

    @Test
    fun `int extracts negative number`() {
        val regex = Regex("""value=(?<val>-?\d+)""")
        val match = regex.find("value=-42")!!
        assertEquals(-42, match.int("val"))
    }

    @Test
    fun `int extracts zero`() {
        val regex = Regex("""num=(?<n>\d+)""")
        val match = regex.find("num=0")!!
        assertEquals(0, match.int("n"))
    }

    @Test
    fun `int extracts multiple named groups`() {
        val regex = Regex("""x=(?<x>\d+),y=(?<y>\d+)""")
        val match = regex.find("x=10,y=20")!!
        assertEquals(10, match.int("x"))
        assertEquals(20, match.int("y"))
    }

    // ==================== long ====================
    @Test
    fun `long extracts named group as Long`() {
        val regex = Regex("""big=(?<num>\d+)""")
        val match = regex.find("big=1000000000")!!
        assertEquals(1000000000L, match.long("num"))
    }

    @Test
    fun `long extracts large value`() {
        val regex = Regex("""huge=(?<num>\d+)""")
        val match = regex.find("huge=9999999999999")!!
        assertEquals(9999999999999L, match.long("num"))
    }

    @Test
    fun `long extracts negative value`() {
        val regex = Regex("""val=(?<num>-?\d+)""")
        val match = regex.find("val=-1234567890")!!
        assertEquals(-1234567890L, match.long("num"))
    }

    @Test
    fun `long extracts multiple named groups`() {
        val regex = Regex("""a=(?<a>\d+),b=(?<b>\d+)""")
        val match = regex.find("a=100,b=200")!!
        assertEquals(100L, match.long("a"))
        assertEquals(200L, match.long("b"))
    }

    // ==================== string ====================
    @Test
    fun `string extracts named group`() {
        val regex = Regex("""name=(?<name>\w+)""")
        val match = regex.find("name=John")!!
        assertEquals("John", match.string("name"))
    }

    @Test
    fun `string extracts empty value`() {
        val regex = Regex("""str=(?<s>[a-z]*)""")
        val match = regex.find("str=")!!
        assertEquals("", match.string("s"))
    }

    @Test
    fun `string extracts with spaces`() {
        val regex = Regex("""msg=(?<msg>[^,]+)""")
        val match = regex.find("msg=hello world,next")!!
        assertEquals("hello world", match.string("msg"))
    }

    @Test
    fun `string extracts multiple named groups`() {
        val regex = Regex("""first=(?<first>\w+),last=(?<last>\w+)""")
        val match = regex.find("first=John,last=Doe")!!
        assertEquals("John", match.string("first"))
        assertEquals("Doe", match.string("last"))
    }

    // ==================== mixed types ====================
    @Test
    fun `mixed types extraction`() {
        val regex = Regex("""id=(?<id>\d+),name=(?<name>\w+),score=(?<score>\d+)""")
        val match = regex.find("id=42,name=Alice,score=100")!!
        assertEquals(42, match.int("id"))
        assertEquals("Alice", match.string("name"))
        assertEquals(100L, match.long("score"))
    }
}
