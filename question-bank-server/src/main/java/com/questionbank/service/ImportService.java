package com.questionbank.service;

import com.questionbank.dto.ImportPreviewDTO;
import com.questionbank.dto.ImportQuestionDTO;
import com.questionbank.dto.ImportResultDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImportService {

    ImportPreviewDTO previewImport(MultipartFile file, Long subjectId);

    ImportResultDTO confirmImport(List<ImportQuestionDTO> questions, Long subjectId);
}
