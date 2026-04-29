package com.questionbank.controller;

import com.questionbank.common.Result;
import com.questionbank.dto.ImportPreviewDTO;
import com.questionbank.dto.ImportQuestionDTO;
import com.questionbank.dto.ImportResultDTO;
import com.questionbank.service.ImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/question/import")
public class ImportController {

    @Autowired
    private ImportService importService;

    @PostMapping("/preview")
    public Result<ImportPreviewDTO> preview(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subjectId", required = false) Long subjectId) {
        ImportPreviewDTO preview = importService.previewImport(file, subjectId);
        return Result.success(preview);
    }

    @PostMapping("/confirm")
    public Result<ImportResultDTO> confirm(
            @RequestBody List<ImportQuestionDTO> questions,
            @RequestParam(value = "subjectId", required = false) Long subjectId) {
        ImportResultDTO result = importService.confirmImport(questions, subjectId);
        return Result.success(result);
    }
}
