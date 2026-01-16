package com.bomin.todo.manualorder.dto;

import com.bomin.todo.manualorder.OrderType;
import com.bomin.todo.manualorder.Validity;

import java.math.BigDecimal;

public class ManualOrderItem {
    private final String id;
    private final String name;
    private final BigDecimal price;
    private final BigDecimal qty;
    private final BigDecimal amount;
    private final OrderType orderType;
    private final Validity validity;

    private ManualOrderItem(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.price = builder.price;
        this.qty = builder.qty;
        this.amount = builder.amount;
        this.orderType = builder.orderType;
        this.validity = builder.validity;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getQty() {
        return qty;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public Validity getValidity() {
        return validity;
    }

    public static class Builder {
        private String id;
        private String name;
        private BigDecimal price;
        private BigDecimal qty;
        private BigDecimal amount;
        private OrderType orderType;
        private Validity validity;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public Builder qty(BigDecimal qty) {
            this.qty = qty;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder orderType(OrderType orderType) {
            this.orderType = orderType;
            return this;
        }

        public Builder validity(Validity validity) {
            this.validity = validity;
            return this;
        }

        public ManualOrderItem build() {
            return new ManualOrderItem(this);
        }
    }
}
