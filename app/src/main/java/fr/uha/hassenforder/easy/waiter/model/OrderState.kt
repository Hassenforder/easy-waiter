package fr.uha.hassenforder.easy.waiter.model

enum class OrderState {
    TAKEN,
    PROCESSING,
    DELIVERED,
    BILLING,
    PAYED,
    CANCELED,
    ;

    fun nextState () : OrderState? {
        val nextState = when (this) {
            TAKEN -> PROCESSING
            PROCESSING -> DELIVERED
            DELIVERED -> BILLING
            BILLING -> PAYED
            PAYED -> null
            CANCELED -> null
        }
        return nextState
    }
}