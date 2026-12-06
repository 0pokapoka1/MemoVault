package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CalculatorExpressionTest {
    @Test
    fun respectsOperatorPrecedenceAndParentheses() {
        assertEquals(14.0, evaluateCalculatorExpression("2 + 3 × 4"), 0.0)
        assertEquals(50.0, evaluateCalculatorExpression("(2 + 3) × (8 + 2)"), 0.0)
    }

    @Test
    fun supportsDivisionUnarySignsAndDecimalSeparators() {
        assertEquals(2.5, evaluateCalculatorExpression("10 ÷ 4"), 0.0000001)
        assertEquals(-1.5, evaluateCalculatorExpression("-2 + 0,5"), 0.0000001)
        assertEquals(0.5, evaluateCalculatorExpression("1 / 2"), 0.0000001)
    }

    @Test
    fun rejectsMalformedExpressionsAndDivisionByZero() {
        assertThrows(IllegalArgumentException::class.java) {
            evaluateCalculatorExpression("(2 + 3")
        }
        assertThrows(IllegalArgumentException::class.java) {
            evaluateCalculatorExpression("8 ÷ 0")
        }
        assertThrows(IllegalArgumentException::class.java) {
            evaluateCalculatorExpression("2 +")
        }
    }
}
