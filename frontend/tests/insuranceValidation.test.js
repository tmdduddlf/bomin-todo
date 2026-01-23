import assert from "node:assert/strict";
import {
  normalizePeriodItems,
  validatePeriodForm,
} from "../src/insurance/validation.js";

const runTests = () => {
  {
    const normalized = normalizePeriodItems([
      { label: "10년", value: 10 },
      { label: " ", value: "15" },
      { label: "20년", value: "20" },
    ]);
    assert.deepEqual(normalized, [
      { label: "10년", value: "10" },
      { label: "20년", value: "20" },
    ]);
  }

  {
    const result = validatePeriodForm(
      { label: "", value: "" },
      [{ label: "10년", value: "10" }]
    );
    assert.equal(result.isValid, false);
    assert.ok(result.errors.label);
    assert.ok(result.errors.value);
  }

  {
    const result = validatePeriodForm(
      { label: "10년", value: "10" },
      [{ label: "10년", value: "10" }]
    );
    assert.equal(result.isValid, false);
    assert.ok(result.errors.label || result.errors.value);
  }

  {
    const result = validatePeriodForm(
      { label: "30년", value: "30" },
      [{ label: "10년", value: "10" }]
    );
    assert.equal(result.isValid, true);
    assert.equal(result.errors.label, "");
    assert.equal(result.errors.value, "");
  }
};

try {
  runTests();
  console.log("insuranceValidation tests passed");
} catch (error) {
  console.error("insuranceValidation tests failed");
  console.error(error);
  process.exit(1);
}
