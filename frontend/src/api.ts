// [PATCH:insurance-premium-period-sheet] prefer env base only when host matches current origin
const resolveApiBase = () => {
  const envBase = import.meta.env.VITE_API_BASE_URL as string | undefined;
  if (!envBase) {
    return "";
  }
  try {
    const envHost = new URL(envBase).host;
    if (envHost && envHost !== window.location.host) {
      return "";
    }
  } catch {
    return envBase;
  }
  return envBase;
};

export const API_BASE = resolveApiBase();
