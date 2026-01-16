export interface LocalClientErrorLog {
  id: number;
  message: string;
  stack?: string | null;
  url?: string | null;
  userAgent?: string | null;
  context?: string | null;
  createdAt: string;
  source: "local";
}

const STORAGE_KEY = "clientErrorLogs";
const MAX_LOGS = 200;

const readLogs = (): LocalClientErrorLog[] => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed)) return [];
    return parsed as LocalClientErrorLog[];
  } catch {
    return [];
  }
};

const writeLogs = (logs: LocalClientErrorLog[]) => {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(logs));
  } catch {
    // Ignore storage errors to avoid blocking the app.
  }
};

export const addLocalClientError = (payload: Omit<LocalClientErrorLog, "id" | "createdAt" | "source">) => {
  const logs = readLogs();
  const entry: LocalClientErrorLog = {
    id: Date.now(),
    createdAt: new Date().toISOString(),
    source: "local",
    ...payload
  };
  const updated = [entry, ...logs].slice(0, MAX_LOGS);
  writeLogs(updated);
};

export const getLocalClientErrors = () => readLogs();
