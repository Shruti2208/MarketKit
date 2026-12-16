package dev.marketkit.store.order

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import org.junit.Assert.assertEquals
import org.junit.Test

class DemoReceiptTest {
    @Test
    fun preservesTheReviewedSummaryWhenSavedAndRestored() {
        val receipt = DemoReceipt(
            reference = "MK-7F42DA01",
            summary = OrderSummary(listOf(OrderLine("Organic avocados", 2, 350), OrderLine("Vine tomatoes", 1, 180)), 650),
            deliveryLabel = "Express",
            deliveryEstimate = "1–2 working days",
        )

        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { it.writeObject(receipt) }
        val restored = ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).use { it.readObject() as DemoReceipt }

        assertEquals(receipt, restored)
        assertEquals(880, restored.summary.subtotal)
        assertEquals(1_530, restored.summary.total)
    }
}
