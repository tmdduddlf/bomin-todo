package com.bomin.todo.service;

import com.bomin.todo.dto.SentenceCreateRequest;
import com.bomin.todo.dto.SentencePracticeRecordResponse;
import com.bomin.todo.dto.SentenceUpdateRequest;
import com.bomin.todo.mapper.SentenceImageMapper;
import com.bomin.todo.mapper.SentenceMapper;
import com.bomin.todo.mapper.SentencePracticeMapper;
import com.bomin.todo.model.Sentence;
import com.bomin.todo.model.SentenceImage;
import com.bomin.todo.model.SentencePracticeRecord;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class SentenceService {
    private final SentenceMapper sentenceMapper;
    private final SentencePracticeMapper practiceMapper;
    private final SentenceImageMapper imageMapper;
    private final SentenceImageStorageService imageStorage;

    public SentenceService(SentenceMapper sentenceMapper,
                           SentencePracticeMapper practiceMapper,
                           SentenceImageMapper imageMapper,
                           SentenceImageStorageService imageStorage) {
        this.sentenceMapper = sentenceMapper;
        this.practiceMapper = practiceMapper;
        this.imageMapper = imageMapper;
        this.imageStorage = imageStorage;
    }

    public List<Sentence> getAll() {
        return sentenceMapper.findAll();
    }

    public Sentence create(SentenceCreateRequest request) {
        Sentence sentence = new Sentence();
        sentence.setText(request.getText().trim());
        sentenceMapper.insert(sentence);
        return sentenceMapper.findById(sentence.getId());
    }

    public Sentence update(Long id, SentenceUpdateRequest request) {
        Sentence existing = sentenceMapper.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sentence not found");
        }
        existing.setText(request.getText().trim());
        sentenceMapper.update(existing);
        return sentenceMapper.findById(id);
    }

    public void delete(Long id) {
        Sentence existing = sentenceMapper.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sentence not found");
        }
        practiceMapper.deleteBySentenceId(id);
        imageMapper.deleteBySentenceId(id);
        imageStorage.deleteBySentenceId(id);
        sentenceMapper.delete(id);
    }

    public List<SentencePracticeRecordResponse> getPracticeRecords(Long sentenceId, String month) {
        ensureSentenceExists(sentenceId);
        YearMonth yearMonth = parseYearMonth(month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        List<SentencePracticeRecord> records = practiceMapper.findBySentenceAndRange(sentenceId, startDate, endDate);
        List<SentencePracticeRecordResponse> responses = new ArrayList<>();
        for (SentencePracticeRecord record : records) {
            responses.add(new SentencePracticeRecordResponse(record.getPracticeDate(), record.isDone()));
        }
        return responses;
    }

    public SentencePracticeRecordResponse togglePractice(Long sentenceId, LocalDate date) {
        ensureSentenceExists(sentenceId);
        SentencePracticeRecord existing = practiceMapper.findBySentenceAndDate(sentenceId, date);
        if (existing == null) {
            SentencePracticeRecord record = new SentencePracticeRecord();
            record.setSentenceId(sentenceId);
            record.setPracticeDate(date);
            record.setDone(true);
            practiceMapper.insert(record);
            return new SentencePracticeRecordResponse(date, true);
        }
        practiceMapper.delete(sentenceId, date);
        return new SentencePracticeRecordResponse(date, false);
    }

    public List<SentenceImage> getImages(Long sentenceId) {
        ensureSentenceExists(sentenceId);
        return imageMapper.findBySentenceId(sentenceId);
    }

    public List<SentenceImage> uploadImages(Long sentenceId, List<MultipartFile> files) {
        ensureSentenceExists(sentenceId);
        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Images are required");
        }
        if (files.size() > 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Up to 3 images allowed");
        }
        imageMapper.deleteBySentenceId(sentenceId);
        imageStorage.deleteBySentenceId(sentenceId);
        int index = 1;
        for (MultipartFile file : files) {
            SentenceImageStorageService.StoredImage stored = imageStorage.store(sentenceId, file);
            SentenceImage image = new SentenceImage();
            image.setSentenceId(sentenceId);
            image.setPanelIndex(index);
            image.setImageUrl(stored.getImageUrl());
            imageMapper.insert(image);
            index += 1;
        }
        return imageMapper.findBySentenceId(sentenceId);
    }

    public void deleteImage(Long sentenceId, Integer panelIndex) {
        ensureSentenceExists(sentenceId);
        SentenceImage existing = imageMapper.findBySentenceAndPanel(sentenceId, panelIndex);
        imageMapper.delete(sentenceId, panelIndex);
        if (existing != null) {
            imageStorage.deleteByImageUrl(existing.getImageUrl());
        }
    }

    private void ensureSentenceExists(Long sentenceId) {
        Sentence existing = sentenceMapper.findById(sentenceId);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sentence not found");
        }
    }

    private YearMonth parseYearMonth(String month) {
        if (month == null || month.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Month is required");
        }
        try {
            return YearMonth.parse(month.trim());
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid month format");
        }
    }

}
