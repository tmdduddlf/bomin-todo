const defaultApiPort = "8081";
export const API_BASE =
  import.meta.env.VITE_API_BASE_URL ||
  `${window.location.protocol}//${window.location.hostname}:${defaultApiPort}`;
