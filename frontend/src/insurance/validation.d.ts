export type PaymentPeriodItem = {
  label: string;
  value: string;
};

export type PaymentPeriodForm = {
  label: string;
  value: string;
};

export type PeriodFormValidation = {
  isValid: boolean;
  errors: {
    label: string;
    value: string;
  };
  normalized: PaymentPeriodItem;
};

export function normalizePeriodItems(
  items: Array<{ label?: unknown; value?: unknown }>
): PaymentPeriodItem[];

export function validatePeriodForm(
  form: PaymentPeriodForm,
  existingItems?: PaymentPeriodItem[]
): PeriodFormValidation;
