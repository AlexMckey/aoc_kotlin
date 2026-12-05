package puzzle

import org.junit.jupiter.api.Test
import puzzle.core.answersEqual
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnswersEqualTest {

    @Test
    fun `Int and Long with the same value match`() {
        assertTrue(answersEqual(11, 11L))
        assertTrue(answersEqual(11L, 11))
        assertTrue(answersEqual(11, 11))
    }

    @Test
    fun `different numbers do not match`() {
        assertFalse(answersEqual(11, 31))
        assertFalse(answersEqual(11L, 31))
    }

    @Test
    fun `non-numeric equality is unchanged`() {
        assertTrue(answersEqual("ab", "ab"))
        assertFalse(answersEqual("ab", "cd"))
        assertFalse(answersEqual(1, "1"))
    }
}
