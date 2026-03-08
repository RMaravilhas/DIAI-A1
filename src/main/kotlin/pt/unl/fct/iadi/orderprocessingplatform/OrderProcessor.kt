package pt.unl.fct.iadi.orderprocessingplatform

import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import pt.unl.fct.iadi.orderprocessingplatform.domain.Order
import pt.unl.fct.iadi.orderprocessingplatform.domain.Order.OrderItem
import pt.unl.fct.iadi.orderprocessingplatform.domain.PaymentRequest
import pt.unl.fct.iadi.orderprocessingplatform.payment.PaymentGateway
import pt.unl.fct.iadi.orderprocessingplatform.pricing.PriceCalculator
import java.util.Locale
import kotlin.math.round

@Component
class OrderProcessor(
    private val priceCalculator: PriceCalculator,
    private val paymentGateway: PaymentGateway
) : CommandLineRunner {

    fun processOrder(order: Order): List<String> {
        val rawTotal = priceCalculator.calculateTotalPrice(order)
        val roundedTotal = round(rawTotal * 100) / 100.0

        val paymentRequest = PaymentRequest(order.id, roundedTotal)
        val receipt = paymentGateway.processPayment(paymentRequest)

        val output = mutableListOf<String>()

        output.add("Order ID: ${order.id}")
        output.add("User ID: ${order.userId}")
        output.add("Created at: ${order.createdAt}")
        output.add("")
        output.add("Items:")

        for (item in order.items) {
            val itemTotal = round(item.price * item.quantity * 100) / 100.0
            val itemTotalFormatted = String.format(Locale.US, "%.2f", itemTotal)
            val itemPriceFormatted = String.format(Locale.US, "%.2f", item.price)
            output.add("  - ${item.productId}: ${item.quantity} x $$itemPriceFormatted = $$itemTotalFormatted")
        }

        output.add("")
        val totalFormatted = String.format(Locale.US, "%.2f", roundedTotal)
        output.add("Total Price: $$totalFormatted")
        output.add("Calculator Used: ${priceCalculator::class.simpleName}")
        output.add("")
        output.add("Payment Status: ${receipt.status.name}")
        
        val gatewayStr = receipt.metadata["gateway"]?.toString() ?: "Unknown"
        output.add("Payment Gateway: $gatewayStr")
        
        val transactionId = receipt.metadata["transactionId"]?.toString()
        if (transactionId != null) {
            output.add("Transaction ID: $transactionId")
        }

        val reason = receipt.metadata["reason"]?.toString()
        if (reason != null) {
            output.add("Rejection/Flag Reason: $reason")
        }

        output.add("")
        output.add("=== Processing Complete ===")

        return output
    }

    override fun run(vararg args: String?) {
        val items = listOf(
            OrderItem("LAPTOP-001", 2, 999.99),
            OrderItem("MOUSE-042", 3, 29.99),
            OrderItem("KEYBOARD-123", 1, 149.99)
        )
        val sampleOrder = Order(
            id = "ORD-2026-001",
            userId = "user123",
            items = items
        )

        val resultLines = processOrder(sampleOrder)
        for (line in resultLines) {
            println(line)
        }
    }
}