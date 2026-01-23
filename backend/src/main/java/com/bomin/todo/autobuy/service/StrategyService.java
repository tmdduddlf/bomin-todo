package com.bomin.todo.autobuy.service;

import com.bomin.todo.autobuy.dto.PerformanceResponse;
import com.bomin.todo.autobuy.dto.StrategyRunRequest;
import com.bomin.todo.autobuy.dto.StrategyRunResponse;
import com.bomin.todo.autobuy.dto.StrategyStartRequest;
import com.bomin.todo.autobuy.mapper.OrderFillMapper;
import com.bomin.todo.autobuy.mapper.PositionMapper;
import com.bomin.todo.autobuy.mapper.StrategyMapper;
import com.bomin.todo.autobuy.mapper.TradeLogMapper;
import com.bomin.todo.autobuy.mapper.TradeOrderMapper;
import com.bomin.todo.autobuy.model.OrderFill;
import com.bomin.todo.autobuy.model.Position;
import com.bomin.todo.autobuy.model.StrategyConfig;
import com.bomin.todo.autobuy.model.TradeLog;
import com.bomin.todo.autobuy.model.TradeOrder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class StrategyService {
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal HALF = new BigDecimal("0.5");
    private static final int PRICE_SCALE = 6;

    private final StrategyMapper strategyMapper;
    private final TradeOrderMapper tradeOrderMapper;
    private final OrderFillMapper orderFillMapper;
    private final PositionMapper positionMapper;
    private final TradeLogMapper tradeLogMapper;

    public StrategyService(
            StrategyMapper strategyMapper,
            TradeOrderMapper tradeOrderMapper,
            OrderFillMapper orderFillMapper,
            PositionMapper positionMapper,
            TradeLogMapper tradeLogMapper
    ) {
        this.strategyMapper = strategyMapper;
        this.tradeOrderMapper = tradeOrderMapper;
        this.orderFillMapper = orderFillMapper;
        this.positionMapper = positionMapper;
        this.tradeLogMapper = tradeLogMapper;
    }

    @Transactional
    public StrategyConfig start(StrategyStartRequest request) {
        StrategyConfig config = new StrategyConfig();
        config.setSymbol(request.getSymbol());
        config.setSplitCount(request.getSplitCount());
        config.setUsedParts(0);
        config.setDailyAmount(request.getDailyAmount());
        config.setTargetProfitPct(request.getTargetProfitPct());
        config.setStatus("RUNNING");
        strategyMapper.insert(config);
        log("INFO", "Strategy started", "strategyId=" + config.getId());
        return strategyMapper.findById(config.getId());
    }

    @Transactional
    public StrategyConfig stopLatest() {
        StrategyConfig config = strategyMapper.findLatest();
        if (config == null) {
            return null;
        }
        strategyMapper.updateStatus(config.getId(), "STOPPED");
        log("INFO", "Strategy stopped", "strategyId=" + config.getId());
        return strategyMapper.findById(config.getId());
    }

    public StrategyConfig getLatest() {
        return strategyMapper.findLatest();
    }

    @Transactional
    public StrategyRunResponse runDaily(StrategyRunRequest request) {
        StrategyConfig config = strategyMapper.findLatest();
        if (config == null) {
            throw new IllegalStateException("No strategy configured.");
        }
        if (!"RUNNING".equalsIgnoreCase(config.getStatus())) {
            throw new IllegalStateException("Strategy is not running.");
        }
        if (config.getUsedParts() >= config.getSplitCount()) {
            throw new IllegalStateException("All parts have been used.");
        }

        BigDecimal price = request.getPrice();
        BigDecimal locPrice = request.getLocPrice() != null ? request.getLocPrice() : price;
        BigDecimal dailyAmount = config.getDailyAmount();

        List<TradeOrder> buyOrders = new ArrayList<>();
        TradeOrder firstBuy = createFilledBuy(config, "MKT", dailyAmount.multiply(HALF), price);
        TradeOrder secondBuy = createFilledBuy(config, "LOC", dailyAmount.multiply(HALF), locPrice);
        buyOrders.add(firstBuy);
        buyOrders.add(secondBuy);

        Position position = upsertPosition(config, price, firstBuy, secondBuy);
        strategyMapper.incrementUsedParts(config.getId());

        TradeOrder sellOrder = placeSellOrder(config, position, price);
        StrategyRunResponse response = new StrategyRunResponse();
        response.setBuyOrders(buyOrders);
        response.setSellOrder(sellOrder);
        response.setPosition(position);
        response.setPerformance(buildPerformance(position));
        log("INFO", "Daily run executed", "strategyId=" + config.getId());
        return response;
    }

    public List<TradeOrder> getOrders(Long strategyId) {
        if (strategyId == null) {
            return tradeOrderMapper.findAll();
        }
        return tradeOrderMapper.findByStrategyId(strategyId);
    }

    public List<OrderFill> getFills() {
        return orderFillMapper.findAll();
    }

    public Position getPosition(Long strategyId) {
        if (strategyId == null) {
            StrategyConfig config = strategyMapper.findLatest();
            if (config == null) {
                return null;
            }
            return positionMapper.findByStrategyId(config.getId());
        }
        return positionMapper.findByStrategyId(strategyId);
    }

    public PerformanceResponse getPerformance(Long strategyId) {
        Position position = getPosition(strategyId);
        if (position == null) {
            return emptyPerformance();
        }
        return buildPerformance(position);
    }

    public List<TradeLog> getLogs() {
        return tradeLogMapper.findAll();
    }

    private TradeOrder createFilledBuy(StrategyConfig config, String orderType, BigDecimal amount, BigDecimal price) {
        TradeOrder order = new TradeOrder();
        order.setStrategyId(config.getId());
        order.setSymbol(config.getSymbol());
        order.setSide("BUY");
        order.setOrderType(orderType);
        order.setQty(toQty(amount, price));
        order.setPrice(price);
        order.setStatus("FILLED");
        tradeOrderMapper.insert(order);

        OrderFill fill = new OrderFill();
        fill.setOrderId(order.getId());
        fill.setQty(order.getQty());
        fill.setPrice(price);
        orderFillMapper.insert(fill);
        return order;
    }

    private Position upsertPosition(StrategyConfig config, BigDecimal lastPrice, TradeOrder... fills) {
        Position position = positionMapper.findByStrategyId(config.getId());
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        for (TradeOrder fill : fills) {
            totalQty = totalQty.add(fill.getQty());
            totalCost = totalCost.add(fill.getQty().multiply(fill.getPrice()));
        }

        if (position == null) {
            Position newPosition = new Position();
            newPosition.setStrategyId(config.getId());
            newPosition.setSymbol(config.getSymbol());
            newPosition.setQty(totalQty);
            newPosition.setAvgPrice(totalCost.divide(totalQty, PRICE_SCALE, RoundingMode.HALF_UP));
            newPosition.setLastPrice(lastPrice);
            positionMapper.insert(newPosition);
            return newPosition;
        }

        BigDecimal updatedQty = position.getQty().add(totalQty);
        BigDecimal updatedCost = position.getAvgPrice().multiply(position.getQty()).add(totalCost);
        position.setQty(updatedQty);
        position.setAvgPrice(updatedCost.divide(updatedQty, PRICE_SCALE, RoundingMode.HALF_UP));
        position.setLastPrice(lastPrice);
        positionMapper.update(position);
        return position;
    }

    private TradeOrder placeSellOrder(StrategyConfig config, Position position, BigDecimal price) {
        BigDecimal targetPrice = position.getAvgPrice()
                .multiply(BigDecimal.ONE.add(config.getTargetProfitPct().divide(HUNDRED, PRICE_SCALE, RoundingMode.HALF_UP)))
                .setScale(PRICE_SCALE, RoundingMode.HALF_UP);

        TradeOrder sellOrder = new TradeOrder();
        sellOrder.setStrategyId(config.getId());
        sellOrder.setSymbol(config.getSymbol());
        sellOrder.setSide("SELL");
        sellOrder.setOrderType("LIMIT");
        sellOrder.setQty(position.getQty());
        sellOrder.setPrice(targetPrice);
        sellOrder.setStatus("OPEN");
        tradeOrderMapper.insert(sellOrder);

        if (price.compareTo(targetPrice) >= 0) {
            tradeOrderMapper.updateStatus(sellOrder.getId(), "FILLED");
            OrderFill fill = new OrderFill();
            fill.setOrderId(sellOrder.getId());
            fill.setQty(position.getQty());
            fill.setPrice(targetPrice);
            orderFillMapper.insert(fill);

            position.setQty(BigDecimal.ZERO);
            position.setAvgPrice(BigDecimal.ZERO);
            position.setLastPrice(price);
            positionMapper.update(position);
            sellOrder.setStatus("FILLED");
        }

        return sellOrder;
    }

    private BigDecimal toQty(BigDecimal amount, BigDecimal price) {
        return amount.divide(price, PRICE_SCALE, RoundingMode.HALF_UP);
    }

    private PerformanceResponse buildPerformance(Position position) {
        PerformanceResponse response = new PerformanceResponse();
        BigDecimal equity = position.getQty().multiply(position.getLastPrice());
        BigDecimal costBasis = position.getQty().multiply(position.getAvgPrice());
        BigDecimal pnl = equity.subtract(costBasis);
        BigDecimal returnPct = BigDecimal.ZERO;
        if (costBasis.compareTo(BigDecimal.ZERO) > 0) {
            returnPct = pnl.divide(costBasis, PRICE_SCALE, RoundingMode.HALF_UP).multiply(HUNDRED);
        }

        response.setEquity(equity);
        response.setCostBasis(costBasis);
        response.setPnl(pnl);
        response.setReturnPct(returnPct);
        response.setQty(position.getQty());
        response.setAvgPrice(position.getAvgPrice());
        response.setLastPrice(position.getLastPrice());
        return response;
    }

    private PerformanceResponse emptyPerformance() {
        PerformanceResponse response = new PerformanceResponse();
        response.setEquity(BigDecimal.ZERO);
        response.setCostBasis(BigDecimal.ZERO);
        response.setPnl(BigDecimal.ZERO);
        response.setReturnPct(BigDecimal.ZERO);
        response.setQty(BigDecimal.ZERO);
        response.setAvgPrice(BigDecimal.ZERO);
        response.setLastPrice(BigDecimal.ZERO);
        return response;
    }

    private void log(String level, String message, String context) {
        TradeLog log = new TradeLog();
        log.setLevel(level);
        log.setMessage(message);
        log.setContext(context);
        tradeLogMapper.insert(log);
    }
}
