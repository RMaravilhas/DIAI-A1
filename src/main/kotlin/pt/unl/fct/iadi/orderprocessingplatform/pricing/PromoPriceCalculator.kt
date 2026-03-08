package pt.unl.fct.iadi.orderprocessingplatform.pricing

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import pt.unl.fct.iadi.orderprocessingplatform.domain.Order

@ConditionalOnProperty(name = ["pricing.promo.enabled"], havingValue = "true")
@Component
class PromoPriceCalculator : PriceCalculator {
    override fun calculateTotalPrice(order: Order): Double {
        var totalPrice = 0.0
        order.items.forEach { item ->
            totalPrice += if (item.quantity <= 5){
                item.quantity * item.price
            } else{
                item.quantity * item.price * 0.8
            }
        }
        return totalPrice
    }
}