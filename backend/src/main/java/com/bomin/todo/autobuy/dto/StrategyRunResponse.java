package com.bomin.todo.autobuy.dto;

import com.bomin.todo.autobuy.model.Position;
import com.bomin.todo.autobuy.model.TradeOrder;
import java.util.List;

public class StrategyRunResponse {
    private List<TradeOrder> buyOrders;
    private TradeOrder sellOrder;
    private Position position;
    private PerformanceResponse performance;

    public List<TradeOrder> getBuyOrders() {
        return buyOrders;
    }

    public void setBuyOrders(List<TradeOrder> buyOrders) {
        this.buyOrders = buyOrders;
    }

    public TradeOrder getSellOrder() {
        return sellOrder;
    }

    public void setSellOrder(TradeOrder sellOrder) {
        this.sellOrder = sellOrder;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public PerformanceResponse getPerformance() {
        return performance;
    }

    public void setPerformance(PerformanceResponse performance) {
        this.performance = performance;
    }
}
