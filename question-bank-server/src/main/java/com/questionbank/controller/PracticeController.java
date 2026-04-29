package com.questionbank.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.Result;
import com.questionbank.dto.PracticeStartDTO;
import com.questionbank.dto.PracticeSubmitDTO;
import com.questionbank.entity.PracticeDetail;
import com.questionbank.entity.PracticeRecord;
import com.questionbank.entity.Question;
import com.questionbank.service.PracticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    @Autowired
    private PracticeService practiceService;

    @PostMapping("/start")
    public Result<List<Question>> startPractice(@Valid @RequestBody PracticeStartDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        List<Question> questions = practiceService.startPractice(dto, userId);
        return Result.success(questions);
    }

    @PostMapping("/submit")
    public Result<PracticeRecord> submitPractice(@Valid @RequestBody PracticeSubmitDTO dto) {
        PracticeRecord record = practiceService.submitPractice(dto);
        return Result.success(record);
    }

    @GetMapping("/records")
    public Result<Page<PracticeRecord>> getPracticeRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(authentication);
        Page<PracticeRecord> page = practiceService.getPracticeRecords(pageNum, pageSize, userId);
        return Result.success(page);
    }

    @GetMapping("/record/{id}")
    public Result<PracticeRecord> getPracticeRecord(@PathVariable Long id) {
        PracticeRecord record = practiceService.getPracticeRecord(id);
        return Result.success(record);
    }

    @GetMapping("/details/{practiceRecordId}")
    public Result<List<PracticeDetail>> getPracticeDetails(@PathVariable Long practiceRecordId) {
        List<PracticeDetail> details = practiceService.getPracticeDetails(practiceRecordId);
        return Result.success(details);
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof com.questionbank.entity.User) {
            return ((com.questionbank.entity.User) principal).getId();
        }
        return null;
    }
}
