import { API_BASE } from "../api";

// [PATCH:insurance-premium-period-sheet] patchbook API helpers for closed-network handoff UI

export type PatchListItem = {
  slug: string;
  displayTitle: string;
  title: string;
  request: string;
  date: string;
  tags: string[];
  demoRoute: string;
};

export type PatchFileEntry = {
  path: string;
  content: string;
};

export type PatchDetail = {
  manifest: Record<string, unknown>;
  summary: string;
  applyGuide: string;
  fileList: string;
  diff: string;
  files: PatchFileEntry[];
  analysis: PatchFileEntry[];
};

type PatchbookDebug = {
  at: string;
  primaryUrl: string;
  fallbackUrl: string;
  primaryStatus?: number;
  fallbackStatus?: number;
  primaryError?: string;
  fallbackError?: string;
  usedFallback: boolean;
};

let lastDebug: PatchbookDebug | null = null;

export const getPatchbookDebug = () => lastDebug;

const ensureOk = async (res: Response, url: string) => {
  if (!res.ok) {
    const body = await res.text();
    throw new Error(`HTTP ${res.status} ${res.statusText} url=${url} body=${body}`);
  }
  return res.json();
};

const buildUrl = (base: string, path: string) => {
  if (!base) return path;
  return `${base}${path}`;
};

const fetchJson = async (path: string) => {
  const primaryUrl = buildUrl(API_BASE, path);
  const fallbackBase = `${window.location.protocol}//${window.location.hostname}:8081`;
  const fallbackUrl = buildUrl(fallbackBase, path);
  const debug: PatchbookDebug = {
    at: new Date().toISOString(),
    primaryUrl,
    fallbackUrl,
    usedFallback: false,
  };
  try {
    const res = await fetch(primaryUrl, {
      cache: "no-store",
      headers: { Accept: "application/json" },
    });
    debug.primaryStatus = res.status;
    const data = await ensureOk(res, primaryUrl);
    lastDebug = debug;
    return data;
  } catch (error) {
    debug.primaryError = error instanceof Error ? error.message : String(error);
    try {
      const res = await fetch(fallbackUrl, {
        cache: "no-store",
        headers: { Accept: "application/json" },
      });
      debug.fallbackStatus = res.status;
      debug.usedFallback = true;
      const data = await ensureOk(res, fallbackUrl);
      lastDebug = debug;
      return data;
    } catch (fallbackError) {
      debug.usedFallback = true;
      debug.fallbackError =
        fallbackError instanceof Error ? fallbackError.message : String(fallbackError);
      lastDebug = debug;
      throw fallbackError;
    }
  }
};

export const fetchPatchList = async (): Promise<PatchListItem[]> => {
  return fetchJson("/__patchbook/patches");
};

export const fetchPatchDetail = async (slug: string): Promise<PatchDetail> => {
  return fetchJson(`/__patchbook/patches/${slug}`);
};
