package its.reasoner.operators

import its.reasoner.ReasoningException
import kotlin.test.Test
import kotlin.test.assertEquals

class ArithmeticExpressionTest : OperatorTestBase() {

    /** Вычисленное целое значение выбирает связь с соответствующим числовым параметром. */
    @Test
    fun computedParameterSelectsMatchingRelationship() {
        // Arrange.
        val query = "obj:a->likes<obj:d.weight - 1>"

        // Act & Assert.
        assertEquals(obj("c"), eval(query))
    }

    /** Смешанные целые и дробные значения сохраняют дробную часть суммы и разности. */
    @Test
    fun mixedNumbersPreserveFraction() {
        // Act & Assert.
        assertEquals(2.5, eval("1 + 1.5"))
        assertEquals(-0.5, eval("1.5 - 2"))
    }

    /** Целая ветка выражения типа double допускает сумму за границей int; другая ветка не выполняется. */
    @Test
    fun selectedIntegerWeightIsPromotedToCommonPriceType() {
        // Arrange.
        situation.decisionTreeVariables["Reference"] = obj("b")
        eval("obj:a.weight = 2147483647")
        val query = $$"(true ? $item.weight : { Reference.weight = 0; Reference.price }) + 1"

        // Act.
        val sum = eval(query, mapOf("item" to obj("a")))

        // Assert.
        assertEquals(2147483648.0, sum)
        assertEquals(2, eval("Reference.weight"))
    }

    /** Смещение за пределы целого числа прерывает вычисление. */
    @Test
    fun outOfRangeOffsetsFail() {
        // Act & Assert.
        evalFails<ReasoningException>("2147483647 + 1")
        evalFails<ReasoningException>("-2147483648 - 1")
    }
}
