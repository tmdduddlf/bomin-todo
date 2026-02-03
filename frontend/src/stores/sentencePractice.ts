import { defineStore } from "pinia";
import { API_BASE } from "../api";
import { addLocalClientError } from "../logStore";

export interface Sentence {
  id: number;
  text: string;
  createdAt: string;
  updatedAt: string;
}

export interface SentencePracticeRecord {
  date: string;
  done: boolean;
}

export interface SentenceImage {
  sentenceId: number;
  panelIndex: number;
  imageUrl: string;
  createdAt?: string;
  updatedAt?: string;
}

const logClientError = async (action: string, error: unknown) => {
  const payload = {
    message: error instanceof Error ? error.message : String(error),
    stack: error instanceof Error ? error.stack ?? null : null,
    url: window.location.href,
    userAgent: navigator.userAgent,
    context: JSON.stringify({ action }),
  };
  addLocalClientError(payload);
  try {
    await fetch(`${API_BASE}/api/client-errors`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
  } catch {
    // Ignore logging failures to avoid cascading errors.
  }
};

export const useSentencePracticeStore = defineStore("sentencePractice", {
  state: () => ({
    sentences: [] as Sentence[],
    practiceDates: [] as string[],
    images: [] as SentenceImage[],
    imageMap: {} as Record<number, SentenceImage[]>,
    imageLoadingMap: {} as Record<number, boolean>,
    loading: false,
    practiceLoading: false,
    imageLoading: false,
    error: null as string | null,
  }),
  actions: {
    async fetchSentences() {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/sentences`);
        if (!res.ok) {
          this.error = "문장 목록을 불러오지 못했습니다.";
          return;
        }
        this.sentences = await res.json();
      } catch (error) {
        console.error("fetchSentences failed", error);
        void logClientError("fetchSentences", error);
        this.error = "네트워크 오류가 발생했습니다.";
      } finally {
        this.loading = false;
      }
    },
    async createSentence(text: string) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/sentences`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ text }),
        });
        if (!res.ok) {
          this.error = "문장을 추가하지 못했습니다.";
          return null;
        }
        const created = await res.json();
        this.sentences = [created, ...this.sentences];
        return created as Sentence;
      } catch (error) {
        console.error("createSentence failed", error);
        void logClientError("createSentence", error);
        this.error = "네트워크 오류가 발생했습니다.";
        return null;
      }
    },
    async updateSentence(id: number, text: string) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/sentences/${id}`, {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ text }),
        });
        if (!res.ok) {
          this.error = "문장을 수정하지 못했습니다.";
          return null;
        }
        const updated = await res.json();
        this.sentences = this.sentences.map((item) => (item.id === id ? updated : item));
        return updated as Sentence;
      } catch (error) {
        console.error("updateSentence failed", error);
        void logClientError("updateSentence", error);
        this.error = "네트워크 오류가 발생했습니다.";
        return null;
      }
    },
    async deleteSentence(id: number) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/sentences/${id}`, { method: "DELETE" });
        if (!res.ok) {
          this.error = "문장을 삭제하지 못했습니다.";
          return false;
        }
        this.sentences = this.sentences.filter((item) => item.id !== id);
        if (this.imageMap[id]) {
          delete this.imageMap[id];
        }
        return true;
      } catch (error) {
        console.error("deleteSentence failed", error);
        void logClientError("deleteSentence", error);
        this.error = "네트워크 오류가 발생했습니다.";
        return false;
      }
    },
    async fetchPracticeRecords(sentenceId: number, month: string) {
      this.practiceLoading = true;
      this.error = null;
      try {
        const res = await fetch(
          `${API_BASE}/api/sentences/${sentenceId}/practice?month=${month}`
        );
        if (!res.ok) {
          this.error = "실천 기록을 불러오지 못했습니다.";
          this.practiceDates = [];
          return;
        }
        const records = (await res.json()) as SentencePracticeRecord[];
        this.practiceDates = records.filter((record) => record.done).map((record) => record.date);
      } catch (error) {
        console.error("fetchPracticeRecords failed", error);
        void logClientError("fetchPracticeRecords", error);
        this.error = "네트워크 오류가 발생했습니다.";
        this.practiceDates = [];
      } finally {
        this.practiceLoading = false;
      }
    },
    async togglePractice(sentenceId: number, date: string) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/practice/toggle`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ date }),
        });
        if (!res.ok) {
          this.error = "실천 기록을 저장하지 못했습니다.";
          return;
        }
        const record = (await res.json()) as SentencePracticeRecord;
        const dates = new Set(this.practiceDates);
        if (record.done) {
          dates.add(record.date);
        } else {
          dates.delete(record.date);
        }
        this.practiceDates = Array.from(dates).sort();
      } catch (error) {
        console.error("togglePractice failed", error);
        void logClientError("togglePractice", error);
        this.error = "네트워크 오류가 발생했습니다.";
      }
    },
    async fetchImages(sentenceId: number) {
      this.imageLoading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/images`);
        if (!res.ok) {
          this.error = "이미지를 불러오지 못했습니다.";
          this.images = [];
          return;
        }
        const data = (await res.json()) as SentenceImage[];
        const sorted = data.sort((a, b) => a.panelIndex - b.panelIndex);
        this.images = sorted;
        this.imageMap[sentenceId] = sorted;
      } catch (error) {
        console.error("fetchImages failed", error);
        void logClientError("fetchImages", error);
        this.error = "네트워크 오류가 발생했습니다.";
        this.images = [];
      } finally {
        this.imageLoading = false;
      }
    },
    async fetchImagesFor(sentenceId: number) {
      if (this.imageMap[sentenceId] || this.imageLoadingMap[sentenceId]) {
        return;
      }
      this.imageLoadingMap[sentenceId] = true;
      try {
        const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/images`);
        if (!res.ok) {
          return;
        }
        const data = (await res.json()) as SentenceImage[];
        this.imageMap[sentenceId] = data.sort((a, b) => a.panelIndex - b.panelIndex);
      } catch (error) {
        console.error("fetchImagesFor failed", error);
        void logClientError("fetchImagesFor", error);
      } finally {
        this.imageLoadingMap[sentenceId] = false;
      }
    },
    async uploadImages(sentenceId: number, files: File[]) {
      this.error = null;
      if (files.length === 0) return null;
      this.imageLoading = true;
      try {
        const formData = new FormData();
        files.forEach((file) => formData.append("files", file));
        const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/images`, {
          method: "POST",
          body: formData,
        });
        if (!res.ok) {
          this.error = "이미지를 저장하지 못했습니다.";
          return null;
        }
        const saved = (await res.json()) as SentenceImage[];
        const sorted = saved.sort((a, b) => a.panelIndex - b.panelIndex);
        this.images = sorted;
        this.imageMap[sentenceId] = sorted;
        return saved;
      } catch (error) {
        console.error("uploadImages failed", error);
        void logClientError("uploadImages", error);
        this.error = "네트워크 오류가 발생했습니다.";
        return null;
      } finally {
        this.imageLoading = false;
      }
    },
    async deleteImage(sentenceId: number, panelIndex: number) {
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/images/${panelIndex}`, {
          method: "DELETE",
        });
        if (!res.ok) {
          this.error = "이미지를 삭제하지 못했습니다.";
          return false;
        }
        this.images = this.images.filter((image) => image.panelIndex !== panelIndex);
        if (this.imageMap[sentenceId]) {
          this.imageMap[sentenceId] = this.imageMap[sentenceId].filter(
            (image) => image.panelIndex !== panelIndex
          );
        }
        return true;
      } catch (error) {
        console.error("deleteImage failed", error);
        void logClientError("deleteImage", error);
        this.error = "네트워크 오류가 발생했습니다.";
        return false;
      }
    },
  },
});
