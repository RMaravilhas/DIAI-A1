package pt.unl.fct.iadi.orderprocessingplatform.pricing

import org.springframework.stereotype.Service
import pt.unl.fct.iadi.orderprocessingplatform.domain.Order

interface PriceCalculator {
    fun calculateTotalPrice(order: Order): Double
}