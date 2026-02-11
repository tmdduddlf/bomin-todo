import { defineStore } from "pinia";
import { ref } from "vue";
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

export const useSentencePracticeStore = defineStore("sentencePractice", () => {
  const sentences = ref<Sentence[]>([]);
  const practiceDates = ref<string[]>([]);
  const images = ref<SentenceImage[]>([]);
  const imageMap = ref<Record<number, SentenceImage[]>>({});
  const imageLoadingMap = ref<Record<number, boolean>>({});
  const loading = ref(false);
  const practiceLoading = ref(false);
  const imageLoading = ref(false);
  const error = ref<string | null>(null);

  const fetchSentences = async () => {
    loading.value = true;
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/sentences`);
      if (!res.ok) {
        error.value = "문장 목록을 불러오지 못했습니다.";
        return;
      }
      sentences.value = await res.json();
    } catch (err) {
      console.error("fetchSentences failed", err);
      void logClientError("fetchSentences", err);
      error.value = "네트워크 오류가 발생했습니다.";
    } finally {
      loading.value = false;
    }
  };

  const createSentence = async (text: string) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/sentences`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ text }),
      });
      if (!res.ok) {
        error.value = "문장을 추가하지 못했습니다.";
        return null;
      }
      const created = (await res.json()) as Sentence;
      sentences.value = [created, ...sentences.value];
      return created;
    } catch (err) {
      console.error("createSentence failed", err);
      void logClientError("createSentence", err);
      error.value = "네트워크 오류가 발생했습니다.";
      return null;
    }
  };

  const updateSentence = async (id: number, text: string) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/sentences/${id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ text }),
      });
      if (!res.ok) {
        error.value = "문장을 수정하지 못했습니다.";
        return null;
      }
      const updated = (await res.json()) as Sentence;
      sentences.value = sentences.value.map((item) => (item.id === id ? updated : item));
      return updated;
    } catch (err) {
      console.error("updateSentence failed", err);
      void logClientError("updateSentence", err);
      error.value = "네트워크 오류가 발생했습니다.";
      return null;
    }
  };

  const deleteSentence = async (id: number) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/sentences/${id}`, { method: "DELETE" });
      if (!res.ok) {
        error.value = "문장을 삭제하지 못했습니다.";
        return false;
      }
      sentences.value = sentences.value.filter((item) => item.id !== id);
      if (imageMap.value[id]) {
        delete imageMap.value[id];
      }
      return true;
    } catch (err) {
      console.error("deleteSentence failed", err);
      void logClientError("deleteSentence", err);
      error.value = "네트워크 오류가 발생했습니다.";
      return false;
    }
  };

  const fetchPracticeRecords = async (sentenceId: number, month: string) => {
    practiceLoading.value = true;
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/practice?month=${month}`);
      if (!res.ok) {
        error.value = "실천 기록을 불러오지 못했습니다.";
        practiceDates.value = [];
        return;
      }
      const records = (await res.json()) as SentencePracticeRecord[];
      practiceDates.value = records.filter((record) => record.done).map((record) => record.date);
    } catch (err) {
      console.error("fetchPracticeRecords failed", err);
      void logClientError("fetchPracticeRecords", err);
      error.value = "네트워크 오류가 발생했습니다.";
      practiceDates.value = [];
    } finally {
      practiceLoading.value = false;
    }
  };

  const togglePractice = async (sentenceId: number, date: string) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/practice/toggle`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ date }),
      });
      if (!res.ok) {
        error.value = "실천 기록을 저장하지 못했습니다.";
        return;
      }
      const record = (await res.json()) as SentencePracticeRecord;
      const dates = new Set(practiceDates.value);
      if (record.done) {
        dates.add(record.date);
      } else {
        dates.delete(record.date);
      }
      practiceDates.value = Array.from(dates).sort();
    } catch (err) {
      console.error("togglePractice failed", err);
      void logClientError("togglePractice", err);
      error.value = "네트워크 오류가 발생했습니다.";
    }
  };

  const fetchImages = async (sentenceId: number) => {
    imageLoading.value = true;
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/images`);
      if (!res.ok) {
        error.value = "이미지를 불러오지 못했습니다.";
        images.value = [];
        return;
      }
      const data = (await res.json()) as SentenceImage[];
      const sorted = data.sort((a, b) => a.panelIndex - b.panelIndex);
      images.value = sorted;
      imageMap.value[sentenceId] = sorted;
    } catch (err) {
      console.error("fetchImages failed", err);
      void logClientError("fetchImages", err);
      error.value = "네트워크 오류가 발생했습니다.";
      images.value = [];
    } finally {
      imageLoading.value = false;
    }
  };

  const fetchImagesFor = async (sentenceId: number) => {
    if (imageMap.value[sentenceId] || imageLoadingMap.value[sentenceId]) {
      return;
    }
    imageLoadingMap.value[sentenceId] = true;
    try {
      const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/images`);
      if (!res.ok) {
        return;
      }
      const data = (await res.json()) as SentenceImage[];
      imageMap.value[sentenceId] = data.sort((a, b) => a.panelIndex - b.panelIndex);
    } catch (err) {
      console.error("fetchImagesFor failed", err);
      void logClientError("fetchImagesFor", err);
    } finally {
      imageLoadingMap.value[sentenceId] = false;
    }
  };

  const uploadImages = async (sentenceId: number, files: File[]) => {
    error.value = null;
    if (files.length === 0) return null;
    imageLoading.value = true;
    try {
      const formData = new FormData();
      files.forEach((file) => formData.append("files", file));
      const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/images`, {
        method: "POST",
        body: formData,
      });
      if (!res.ok) {
        error.value = "이미지를 저장하지 못했습니다.";
        return null;
      }
      const saved = (await res.json()) as SentenceImage[];
      const sorted = saved.sort((a, b) => a.panelIndex - b.panelIndex);
      images.value = sorted;
      imageMap.value[sentenceId] = sorted;
      return saved;
    } catch (err) {
      console.error("uploadImages failed", err);
      void logClientError("uploadImages", err);
      error.value = "네트워크 오류가 발생했습니다.";
      return null;
    } finally {
      imageLoading.value = false;
    }
  };

  const deleteImage = async (sentenceId: number, panelIndex: number) => {
    error.value = null;
    try {
      const res = await fetch(`${API_BASE}/api/sentences/${sentenceId}/images/${panelIndex}`, {
        method: "DELETE",
      });
      if (!res.ok) {
        error.value = "이미지를 삭제하지 못했습니다.";
        return false;
      }
      images.value = images.value.filter((image) => image.panelIndex !== panelIndex);
      if (imageMap.value[sentenceId]) {
        imageMap.value[sentenceId] = imageMap.value[sentenceId].filter(
          (image) => image.panelIndex !== panelIndex
        );
      }
      return true;
    } catch (err) {
      console.error("deleteImage failed", err);
      void logClientError("deleteImage", err);
      error.value = "네트워크 오류가 발생했습니다.";
      return false;
    }
  };

  return {
    sentences,
    practiceDates,
    images,
    imageMap,
    imageLoadingMap,
    loading,
    practiceLoading,
    imageLoading,
    error,
    fetchSentences,
    createSentence,
    updateSentence,
    deleteSentence,
    fetchPracticeRecords,
    togglePractice,
    fetchImages,
    fetchImagesFor,
    uploadImages,
    deleteImage,
  };
});
