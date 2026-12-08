package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.util.IndianCurrencyFormatter
import com.example.domain.util.SafeExpressionParser
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("धनवर्षा 2.o", appName)
    }

    @Test
    fun `safe expression parser evaluates arithmetic without eval`() {
        assertEquals(19300.0, SafeExpressionParser.evaluate("12500 + 3400 × 2")!!, 0.001)
        assertEquals(250.0, SafeExpressionParser.evaluate("500 ÷ 2")!!, 0.001)
        assertEquals(-4500.0, SafeExpressionParser.evaluate("-4500")!!, 0.001)
    }

    @Test
    fun `indian currency formatter formats lakhs and overdraft`() {
        assertEquals("₹1,00,000", IndianCurrencyFormatter.format(100000.0))
        assertEquals("-₹45,250", IndianCurrencyFormatter.format(-45250.0))
        assertEquals("₹ ••••••", IndianCurrencyFormatter.format(100000.0, privacyHidden = true))
    }
}
