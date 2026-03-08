package pt.unl.fct.iadi.orderprocessingplatform.payment

import org.springframework.stereotype.Service
import pt.unl.fct.iadi.orderprocessingplatform.domain.PaymentRequest
import pt.unl.fct.iadi.orderprocessingplatform.domain.Receipt

interface PaymentGateway {
    fun processPayment(paymentRequest: PaymentRequest): Receipt
}