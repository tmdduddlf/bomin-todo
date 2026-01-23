## Segment 1 (L1-L18)

```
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
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 2 (L24-L36)

```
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
```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.

## Segment 3 (L38-L49)

```
  usedFallback: boolean;
};

let lastDebug: PatchbookDebug | null = null;

export const getPatchbookDebug = () => lastDebug;

const ensureOk = async (res: Response, url: string) => {
  if (!res.ok) {
    const body = await res.text();
    throw new Error(`HTTP ${res.status} ${res.statusText} url=${url} body=${body}`);
  }
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 4 (L55-L75)

```
  return `${base}${path}`;
};

const fetchJson = async (path: string) => {
  const primaryUrl = buildUrl(API_BASE, path);
  const fallbackBase = `${window.location.protocol}//${window.location.hostname}:8080`;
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
```

설명: 외부 API 호출 또는 토큰 교환 처리 구간입니다.

## Segment 5 (L77-L86)

```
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
```

설명: 외부 API 호출 또는 토큰 교환 처리 구간입니다.

## Segment 6 (L96-L106)

```
  }
};

export const fetchPatchList = async (): Promise<PatchListItem[]> => {
  return fetchJson("/__patchbook/patches");
};

export const fetchPatchDetail = async (slug: string): Promise<PatchDetail> => {
  return fetchJson(`/__patchbook/patches/${slug}`);
};

```

설명: 외부 API 호출 또는 토큰 교환 처리 구간입니다.
