package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.dto.PracticeStartDTO;
import com.questionbank.dto.PracticeSubmitDTO;
import com.questionbank.entity.PracticeDetail;
import com.questionbank.entity.PracticeRecord;
import com.questionbank.entity.Question;

import java.util.List;

public interface PracticeService {

    List<Question> startPractice(PracticeStartDTO dto, Long userId);

    PracticeRecord submitPractice(PracticeSubmitDTO dto);

    Page<PracticeRecord> getPracticeRecords(Integer pageNum, Integer pageSize, Long userId);

    List<PracticeDetail> getPracticeDetails(Long practiceRecordId);

    PracticeRecord getPracticeRecord(Long practiceRecordId);
}
