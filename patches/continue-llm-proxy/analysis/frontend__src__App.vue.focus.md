## Segment 1 (L18-L32)

```
      <EntryPage v-if="normalizedPath === '/'" @select="onSelect" />
      <ManualOrderView v-else-if="isManual" />
      <TodoView v-else-if="normalizedPath === '/todo'" />
      <InsurancePremiumDemo v-else-if="normalizedPath === demoRoute" />
      <SocialLoginDemo v-else-if="normalizedPath === socialDemoRoute" />
      <ContinueProxyDemo v-else-if="normalizedPath === llmDemoRoute" />
      <PatchbookList v-else-if="normalizedPath === '/patchbook'" />
      <PatchbookDetail
        v-else-if="normalizedPath.startsWith('/patchbook/')"
        :slug="patchSlug"
      />
      <EntryPage v-else @select="onSelect" />
    </main>
  </div>
</template>
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 2 (L38-L59)

```
import ManualOrderView from "./components/ManualOrderView.vue";
import TodoView from "./components/TodoView.vue";
import InsurancePremiumDemo from "./components/insurance/InsurancePremiumDemo.vue";
import SocialLoginDemo from "./components/auth/SocialLoginDemo.vue";
import ContinueProxyDemo from "./components/llm/ContinueProxyDemo.vue";
import PatchbookList from "./components/patchbook/PatchbookList.vue";
import PatchbookDetail from "./components/patchbook/PatchbookDetail.vue";
import { currentPath, setPath } from "./router";

const manualStore = useManualOrderStore();
// [PATCH:insurance-premium-period-sheet] demo route for new insurance flow
const demoRoute = "/demo/insurance-premium-period";
// [PATCH:social-login-oauth] demo route for social login flow
const socialDemoRoute = "/demo/social-login";
// [PATCH:continue-llm-proxy] demo route for Continue streaming proxy
const llmDemoRoute = "/demo/continue-proxy";

const normalizedPath = computed(() => {
  if (currentPath.value === "/") return "/";
  return currentPath.value.endsWith("/")
    ? currentPath.value.slice(0, -1)
    : currentPath.value;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 3 (L106-L122)

```
    return;
  }
  if (view === "llm") {
    setPath(llmDemoRoute);
    return;
  }
  setPath("/patchbook");
};

const isManual = computed(() => normalizedPath.value === "/manual");
const patchSlug = computed(() => normalizedPath.value.replace("/patchbook/", ""));
</script>

<style>
:global(:root) {
  --ink: #1d1d1f;
  --muted: #6e6e73;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 4 (L294-L304)

```
  min-width: 0;
}

.panel.patchbook,
.panel.patchbook-detail {
  background: #ffffff;
  border: 1px solid var(--border);
  box-shadow: 0 18px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: none;
  max-width: 1080px;
  margin: 0 auto;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 5 (L739-L749)

```
  font-family: var(--font-sans);
}

/* [PATCH:social-login-oauth] social login demo styles */
.social-login {
  display: grid;
  gap: 18px;
}

.social-hero {
  display: grid;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 6 (L807-L848)

```
  font-size: 13px;
}

.patchbook-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.patchbook-header h2 {
  font-size: 28px;
  letter-spacing: -0.01em;
}

.patchbook-header .panel-sub {
  font-size: 14px;
  color: var(--muted);
}

.patchbook-search {
  min-width: 240px;
  border-radius: 999px;
  border: 1px solid rgba(210, 210, 215, 0.9);
  background: #ffffff;
  padding: 10px 16px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
}

.patchbook-list {
  display: grid;
  gap: 18px;
}

.patchbook-card {
  padding: 20px 22px;
  border-radius: 20px;
  background: #ffffff;
  border: 1px solid var(--border);
  box-shadow: 0 14px 32px rgba(0, 0, 0, 0.1);
  cursor: pointer;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 7 (L851-L931)

```
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.patchbook-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 18px 36px rgba(0, 0, 0, 0.14);
}

.patchbook-title {
  font-weight: 600;
  font-size: 16px;
}

.patchbook-meta {
  display: flex;
  gap: 12px;
  color: var(--muted);
  font-size: 11px;
  text-transform: none;
  letter-spacing: 0.02em;
}

.patchbook-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  margin-bottom: 16px;
}

.patchbook-detail-header .btn.primary {
  background: var(--accent);
  color: #fff;
  border-color: var(--accent);
  box-shadow: 0 10px 20px rgba(0, 113, 227, 0.3);
}

.patchbook-detail-header .demo-btn {
  background: #ffffff !important;
  color: #1d1d1f !important;
  -webkit-text-fill-color: #1d1d1f !important;
  border-color: rgba(0, 0, 0, 0.18) !important;
  background-color: #ffffff !important;
  box-shadow: 0 10px 18px rgba(0, 0, 0, 0.12) !important;
}

.patchbook-detail-header h2 {
  font-size: 26px;
  letter-spacing: -0.01em;
}

.patchbook-tabs {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
  margin-bottom: 16px;
  width: 100%;
  max-width: 100%;
}

.patchbook-tabs.tabs-scroll {
  display: flex;
  flex-wrap: nowrap;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 4px;
}

.patchbook-tabs.tabs-scroll .tab {
  flex: 0 0 auto;
  width: auto;
  min-width: 94px;
}

.patchbook-tabs.tabs-scroll .tab-label {
  white-space: nowrap;
}

.tab {
  border: 1px solid rgba(210, 210, 215, 0.9);
  padding: 8px 10px;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 8 (L959-L968)

```
  border-color: #1d1d1f;
}

.patchbook-body pre {
  white-space: pre;
  background: #f5f5f7;
  padding: 12px;
  border-radius: 12px;
  border: 1px solid rgba(210, 210, 215, 0.9);
  font-size: 12px;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 9 (L975-L1009)

```
  width: 100%;
}

.patchbook-body {
  overflow-x: auto;
}

.analysis {
  display: grid;
  gap: 16px;
}

.analysis-files {
  display: grid;
  gap: 16px;
}

.analysis-file-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 8px;
}

.analysis-section {
  display: grid;
  gap: 8px;
}

.analysis-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.

## Segment 10 (L1093-L1102)

```
  font-size: 0.85em;
}

.debug-panel .debug-copy {
  padding: 4px 10px;
  font-size: 11px;
  text-transform: none;
  letter-spacing: 0.02em;
}

```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 11 (L1105-L1124)

```
  margin: 0;
}

.patchbook-files-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.patchbook-file {
  margin-bottom: 16px;
}

.patchbook-file-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
  font-size: 12px;
  color: var(--muted);
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 12 (L1563-L1580)

```
    padding: 18px;
  }

  .panel.patchbook,
  .panel.patchbook-detail {
    padding: 22px 18px 24px;
    width: calc(100% - 16px);
    max-width: calc(100% - 16px);
    margin: 0 auto;
  }

  .patchbook-tabs {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    grid-auto-rows: minmax(32px, auto);
    margin-left: 0;
    margin-right: 0;
    padding-left: 0;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 13 (L1597-L1619)

```
    grid-template-columns: 1fr;
  }

  .patchbook-detail-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .patchbook-file-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }

  .patchbook-body pre,
  .highlight-code,
  .analysis pre {
    font-size: 9px;
    line-height: 1.6;
    padding: 10px;
  }

  .tab {
```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.

## Segment 14 (L1638-L1651)

```
    overflow: visible;
  }

  .analysis-file-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .patchbook-card {
    padding: 14px;
  }

  .app-toast {
    max-width: calc(100vw - 32px);
  }
```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.
