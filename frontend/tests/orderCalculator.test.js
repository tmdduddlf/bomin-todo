import assert from "node:assert/strict";
import { calculateOrders } from "../src/orderCalculator.js";

const runTests = () => {
  {
    const result = calculateOrders({
      symbol: "TQQQ",
      avgPrice: 100,
      basePrice: 90,
      basePriceType: "current",
      totalAmount: 1000,
      ratioA: 0.5,
      ratioB: 0.5,
      downsidePct: 0,
      addPct: 0.1,
      profitPct: 0.1,
      orderType: "LIMIT",
      validity: "DAY",
      rounding: "floor",
      sellQtyMode: "calculated",
    });

    assert.equal(result.errors.length, 0);
    assert.equal(result.orders.length, 3);
    assert.equal(result.orders[0].name, "평단이하 매수");
    assert.equal(result.orders[0].price, 100);
    assert.equal(result.orders[0].qty, 5);
    assert.equal(result.orders[1].name, "체결 유도용 매수");
    assert.equal(result.orders[1].price, 99);
    assert.equal(result.orders[1].qty, 5);
    assert.equal(result.orders[2].name, "익절 매도");
    assert.equal(result.orders[2].price, 110);
    assert.equal(result.orders[2].qty, 10);
  }

  {
    const result = calculateOrders({
      symbol: "",
      avgPrice: 0,
      basePrice: -10,
      basePriceType: "close",
      totalAmount: 0,
      ratioA: 0.6,
      ratioB: 0.4,
      downsidePct: 0,
      addPct: 0.1,
      profitPct: 0.1,
      orderType: "LIMIT",
      validity: "DAY",
      rounding: "floor",
      sellQtyMode: "calculated",
    });

    assert.ok(result.errors.length > 0);
  }

  {
    const result = calculateOrders({
      symbol: "SOXL",
      avgPrice: 25,
      basePrice: 25,
      basePriceType: "current",
      totalAmount: 100,
      ratioA: 0.7,
      ratioB: 0.4,
      downsidePct: 0,
      addPct: 0.1,
      profitPct: 0.1,
      orderType: "LIMIT",
      validity: "DAY",
      rounding: "floor",
      sellQtyMode: "calculated",
    });

    assert.ok(result.errors.some((error) => error.code === "ratio_sum"));
  }
};

try {
  runTests();
  console.log("orderCalculator tests passed");
} catch (error) {
  console.error("orderCalculator tests failed");
  console.error(error);
  process.exit(1);
}
