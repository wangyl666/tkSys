package com.questionbank.service.impl;

import com.questionbank.common.BusinessException;
import com.questionbank.dto.ImportPreviewDTO;
import com.questionbank.dto.ImportQuestionDTO;
import com.questionbank.dto.ImportResultDTO;
import com.questionbank.entity.Question;
import com.questionbank.entity.QuestionType;
import com.questionbank.entity.Subject;
import com.questionbank.mapper.QuestionMapper;
import com.questionbank.mapper.QuestionTypeMapper;
import com.questionbank.mapper.SubjectMapper;
import com.questionbank.service.ImportService;
import com.questionbank.util.PdfParserUtil;
import com.questionbank.util.WordParserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class ImportServiceImpl implements ImportService {

    @Autowired
    private WordParserUtil wordParserUtil;

    @Autowired
    private PdfParserUtil pdfParserUtil;

    @Autowired
    private SubjectMapper subjectMapper;

    @Autowired
    private QuestionTypeMapper questionTypeMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public ImportPreviewDTO previewImport(MultipartFile file, Long subjectId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BusinessException("文件名不能为空");
        }
        
        String lowerFilename = originalFilename.toLowerCase();
        boolean isDocx = lowerFilename.endsWith(".docx");
        boolean isPdf = lowerFilename.endsWith(".pdf");
        
        if (!isDocx && !isPdf) {
            throw new BusinessException("仅支持.docx格式的Word文件和.pdf格式的PDF文件");
        }
        
        Subject defaultSubject = null;
        if (subjectId != null) {
            defaultSubject = subjectMapper.selectById(subjectId);
            if (defaultSubject == null) {
                throw new BusinessException("选择的科目不存在");
            }
        }
        
        try {
            List<ImportQuestionDTO> questions;
            
            if (isDocx) {
                questions = wordParserUtil.parseWord(file.getInputStream());
            } else {
                questions = pdfParserUtil.parsePdf(file.getInputStream());
            }
            
            if (questions.isEmpty()) {
                throw new BusinessException("未解析到有效的题目，请检查文件格式");
            }
            
            if (defaultSubject != null) {
                for (ImportQuestionDTO q : questions) {
                    if (!StringUtils.hasText(q.getSubjectName())) {
                        q.setSubjectName(defaultSubject.getName());
                    }
                }
            }
            
            ImportPreviewDTO preview = new ImportPreviewDTO();
            preview.setTotalCount(questions.size());
            preview.setQuestions(questions);
            
            Map<String, Integer> subjectCounts = new LinkedHashMap<>();
            Map<String, Integer> typeCounts = new LinkedHashMap<>();
            
            for (ImportQuestionDTO q : questions) {
                String subjectName = StringUtils.hasText(q.getSubjectName()) ? q.getSubjectName() : "未分类";
                subjectCounts.put(subjectName, subjectCounts.getOrDefault(subjectName, 0) + 1);
                
                String typeName = StringUtils.hasText(q.getQuestionTypeName()) ? q.getQuestionTypeName() : "未知类型";
                typeCounts.put(typeName, typeCounts.getOrDefault(typeName, 0) + 1);
            }
            
            preview.setSubjectCounts(subjectCounts);
            preview.setTypeCounts(typeCounts);
            
            return preview;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("解析文件失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultDTO confirmImport(List<ImportQuestionDTO> questions, Long defaultSubjectId) {
        if (questions == null || questions.isEmpty()) {
            throw new BusinessException("没有需要导入的题目");
        }
        
        Subject defaultSubject = null;
        if (defaultSubjectId != null) {
            defaultSubject = subjectMapper.selectById(defaultSubjectId);
            if (defaultSubject == null) {
                throw new BusinessException("选择的科目不存在");
            }
        }
        
        ImportResultDTO result = new ImportResultDTO();
        List<ImportResultDTO.FailDetail> failDetails = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        
        for (int i = 0; i < questions.size(); i++) {
            ImportQuestionDTO dto = questions.get(i);
            try {
                validateQuestion(dto, i + 1);
                
                Long subjectId;
                if (StringUtils.hasText(dto.getSubjectName())) {
                    subjectId = getOrCreateSubject(dto.getSubjectName());
                } else if (defaultSubject != null) {
                    subjectId = defaultSubject.getId();
                } else {
                    subjectId = getOrCreateSubject(null);
                }
                
                Long questionTypeId = getQuestionTypeId(dto.getQuestionTypeName());
                
                Question question = new Question();
                question.setSubjectId(subjectId);
                question.setQuestionTypeId(questionTypeId);
                question.setContent(dto.getContent());
                question.setOptions(dto.getOptions());
                question.setCorrectAnswer(dto.getCorrectAnswer());
                question.setAnalysis(dto.getAnalysis());
                
                questionMapper.insert(question);
                successCount++;
                
            } catch (Exception e) {
                failCount++;
                ImportResultDTO.FailDetail detail = new ImportResultDTO.FailDetail();
                detail.setIndex(i + 1);
                detail.setQuestionTitle(dto.getContent() != null ? dto.getContent().substring(0, Math.min(50, dto.getContent().length())) : "");
                detail.setErrorMsg(e.getMessage());
                failDetails.add(detail);
            }
        }
        
        result.setSuccessCount(successCount);
        result.setFailCount(failCount);
        result.setFailDetails(failDetails);
        
        return result;
    }

    private void validateQuestion(ImportQuestionDTO dto, int index) {
        if (!StringUtils.hasText(dto.getContent())) {
            throw new BusinessException("第" + index + "题：题目内容不能为空");
        }
        if (!StringUtils.hasText(dto.getQuestionTypeName())) {
            throw new BusinessException("第" + index + "题：题目类型不能为空");
        }
        
        String typeCode = wordParserUtil.getQuestionTypeCode(dto.getQuestionTypeName());
        if (typeCode == null) {
            throw new BusinessException("第" + index + "题：不支持的题目类型【" + dto.getQuestionTypeName() + "】");
        }
        
        if ("SINGLE_CHOICE".equals(typeCode) || "MULTIPLE_CHOICE".equals(typeCode)) {
            if (!StringUtils.hasText(dto.getOptions())) {
                throw new BusinessException("第" + index + "题：选择题需要提供选项");
            }
            if (!StringUtils.hasText(dto.getCorrectAnswer())) {
                throw new BusinessException("第" + index + "题：正确答案不能为空");
            }
        }
        
        if ("TRUE_FALSE".equals(typeCode)) {
            if (!StringUtils.hasText(dto.getCorrectAnswer())) {
                throw new BusinessException("第" + index + "题：正确答案不能为空");
            }
        }
    }

    private Long getOrCreateSubject(String subjectName) {
        if (!StringUtils.hasText(subjectName)) {
            subjectName = "默认科目";
        }
        
        Subject subject = subjectMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Subject>()
                        .eq(Subject::getName, subjectName)
        );
        
        if (subject == null) {
            subject = new Subject();
            subject.setName(subjectName);
            subjectMapper.insert(subject);
        }
        
        return subject.getId();
    }

    private Long getQuestionTypeId(String typeName) {
        String typeCode = wordParserUtil.getQuestionTypeCode(typeName);
        if (typeCode == null) {
            throw new BusinessException("不支持的题目类型：" + typeName);
        }
        
        QuestionType type = questionTypeMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<QuestionType>()
                        .eq(QuestionType::getCode, typeCode)
        );
        
        if (type == null) {
            throw new BusinessException("题目类型【" + typeName + "】不存在，请先创建该题型");
        }
        
        return type.getId();
    }
}
