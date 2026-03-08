package pt.unl.fct.iadi.orderprocessingplatform.payment

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import pt.unl.fct.iadi.orderprocessingplatform.domain.PaymentRequest
import pt.unl.fct.iadi.orderprocessingplatform.domain.Receipt
import pt.unl.fct.iadi.orderprocessingplatform.domain.ReceiptStatus
import java.util.UUID

@Component
@Profile("prod")
class StripeLikePaymentGateway : PaymentGateway {
    override fun processPayment(paymentRequest: PaymentRequest): Receipt {
        val map = mutableMapOf<String, Any>()
        var status: ReceiptStatus? = null
        if (paymentRequest.amount <= 0){
            map["gateway"] = "stripe-like"
            map["reason"] = "Invalid amount"
            map["amount"] = paymentRequest.amount
            status = ReceiptStatus.REJECTED
        }
        else if (paymentRequest.amount >= 10000){
            map["gateway"] = "stripe-like"
            map["reason"] = "High value transaction requires review"
            map["amount"] = paymentRequest.amount
            status = ReceiptStatus.FLAGGED_FOR_REVIEW
        }
        else {
            map["gateway"] = "stripe-like"
            map["transactionId"] = UUID.randomUUID()
            map["amount"] = paymentRequest.amount
            status = ReceiptStatus.PAID
        }

        return Receipt(paymentRequest.orderId, status, map)
    }
}