package com.bomin.todo.manualorder;

class ManualOrderContext {
    private final OrderType orderType;
    private final Validity validity;

    ManualOrderContext(OrderType orderType, Validity validity) {
        this.orderType = orderType;
        this.validity = validity;
    }

    OrderType getOrderType() {
        return orderType;
    }

    Validity getValidity() {
        return validity;
    }
}
