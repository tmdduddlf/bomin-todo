import { reactive } from "vue";

function createBoard(): Record<string, any> {
    return {
        shell: {
            pageTitle: "Instagram Front Lab",
            subtitle: "부모뷰는 조립만 하고, 자식뷰는 같은 상태판을 직접 읽습니다.",
            activeTab: "home",
            selectedStoryId: "story-1",
            composerOpen: false,
            composerText: "",
        },
        profile: {
            handle: "bominsta.lab",
            role: "frontend research",
            followers: "12.4K",
            following: "318",
            accent: "linear-gradient(135deg, #833ab4, #fd1d1d, #fcb045)",
        },
        stories: [
            { id: "story-1", name: "기획 메모", state: "active", emoji: "📝", note: "한 판 데이터로 여러 자식뷰를 동시에 움직입니다." },
            { id: "story-2", name: "상태판", state: "idle", emoji: "🧩", note: "타입은 최소만 두고 값은 빠르게 추가합니다." },
            { id: "story-3", name: "도구함", state: "idle", emoji: "🛠️", note: "svc.tools.selectTab() 같은 방식으로 어디서든 바로 호출합니다." },
            { id: "story-4", name: "컴포넌트", state: "idle", emoji: "🧱", note: "props 전달 대신 service 직접 접근으로 파일 길이를 줄입니다." },
        ],
        feed: [
            {
                id: "feed-1",
                userName: "bominsta.lab",
                place: "Design System Desk",
                imageLabel: "네온 카드 목업",
                body: "부모뷰는 섹션을 조립하고, 자식뷰들은 같은 상태판을 읽습니다.",
                tags: ["board", "service", "parent-child"],
                likes: 824,
                comments: 27,
                liked: false,
            },
            {
                id: "feed-2",
                userName: "ship.fast",
                place: "Solo Builder Mode",
                imageLabel: "짧은 코드와 빠른 실험",
                body: "타입을 과하게 늘리지 않고도 규칙만 잘 잡으면 수정 속도가 빨라집니다.",
                tags: ["ship", "short-code", "any-ok"],
                likes: 512,
                comments: 13,
                liked: true,
            },
        ],
        nav: [
            { key: "home", label: "홈", icon: "⌂" },
            { key: "search", label: "탐색", icon: "⌕" },
            { key: "reels", label: "릴스", icon: "▷" },
            { key: "shop", label: "샵", icon: "▣" },
            { key: "profile", label: "프로필", icon: "◉" },
        ],
    };
}

const board = reactive<Record<string, any>>(createBoard());

const view = reactive({
    get selectedStory() {
        return board.stories.find((item: Record<string, any>) => item.id === board.shell.selectedStoryId) || board.stories[0];
    },
    get totalLikes() {
        return board.feed.reduce((sum: number, item: Record<string, any>) => sum + Number(item.likes || 0), 0);
    },
    get activeNav() {
        return board.nav.find((item: Record<string, any>) => item.key === board.shell.activeTab) || board.nav[0];
    },
});

const tools = {
    hydrate() {
        Object.assign(board, createBoard());
    },
    selectStory(storyId: string) {
        board.shell.selectedStoryId = storyId;
        board.stories.forEach((item: Record<string, any>) => {
            item.state = item.id === storyId ? "active" : "idle";
        });
    },
    selectTab(tabKey: string) {
        board.shell.activeTab = tabKey;
    },
    toggleLike(feedId: string) {
        const target = board.feed.find((item: Record<string, any>) => item.id === feedId);
        if (!target) return;
        target.liked = !target.liked;
        target.likes = target.liked ? target.likes + 1 : Math.max(0, target.likes - 1);
    },
    openComposer() {
        board.shell.composerOpen = true;
    },
    closeComposer() {
        board.shell.composerOpen = false;
    },
    updateComposerText(value: string) {
        board.shell.composerText = value;
    },
    publishComposer() {
        const text = String(board.shell.composerText || "").trim();
        if (!text) return;
        board.feed.unshift({
            id: "feed-" + Date.now(),
            userName: board.profile.handle,
            place: "Fresh Draft",
            imageLabel: "새로 올린 연구 메모",
            body: text,
            tags: ["draft", "shared-board"],
            likes: 0,
            comments: 0,
            liked: false,
        });
        board.shell.composerText = "";
        board.shell.composerOpen = false;
    },
};

const data = {
    board,
    view,
    tools,
};

export const instaLabSvc = {
    getData() {
        return data;
    },
};
