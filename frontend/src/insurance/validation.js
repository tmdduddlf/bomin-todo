export const normalizePeriodItems = (items) => {
  if (!Array.isArray(items)) return [];
  return items
    .map((item) => {
      const label = String(item?.label ?? "").trim();
      const value = String(item?.value ?? "").trim();
      return { label, value };
    })
    .filter((item) => item.label && item.value);
};

export const validatePeriodForm = (form, existingItems = []) => {
  const label = String(form?.label ?? "").trim();
  const value = String(form?.value ?? "").trim();
  const errors = { label: "", value: "" };

  if (!label) {
    errors.label = "표시 이름을 입력하세요.";
  }

  if (!value) {
    errors.value = "납입기간(년)을 입력하세요.";
  }

  const numeric = Number(value);
  if (value && (!Number.isFinite(numeric) || numeric <= 0)) {
    errors.value = "양수 숫자만 입력하세요.";
  }

  if (label && existingItems.some((item) => item.label === label)) {
    errors.label = "이미 등록된 이름입니다.";
  }

  if (value && existingItems.some((item) => item.value === value)) {
    errors.value = "이미 등록된 기간입니다.";
  }

  return {
    isValid: errors.label === "" && errors.value === "",
    errors,
    normalized: { label, value },
  };
};
