package com.questionbank.util;

import com.questionbank.dto.ImportQuestionDTO;
import com.questionbank.common.BusinessException;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Component
public class WordParserUtil {

    private static final String QUESTION_TYPE = "【题目类型】";
    private static final String SUBJECT = "【科目】";
    private static final String CONTENT = "【题目内容】";
    private static final String OPTIONS = "【选项】";
    private static final String CORRECT_ANSWER = "【正确答案】";
    private static final String REFERENCE_ANSWER = "【参考答案】";
    private static final String ANALYSIS = "【解析】";
    private static final String SEPARATOR = "---";

    public List<ImportQuestionDTO> parseWord(InputStream inputStream) throws IOException {
        List<ImportQuestionDTO> questions = new ArrayList<>();
        
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            StringBuilder fullText = new StringBuilder();
            
            for (XWPFParagraph paragraph : paragraphs) {
                String text = paragraph.getText().trim();
                if (StringUtils.hasText(text)) {
                    fullText.append(text).append("\n");
                }
            }
            
            String[] questionBlocks = fullText.toString().split("---");
            
            for (String block : questionBlocks) {
                String trimmedBlock = block.trim();
                if (StringUtils.hasText(trimmedBlock)) {
                    ImportQuestionDTO question = parseQuestionBlock(trimmedBlock);
                    if (question != null) {
                        questions.add(question);
                    }
                }
            }
        }
        
        return questions;
    }

    private ImportQuestionDTO parseQuestionBlock(String block) {
        ImportQuestionDTO question = new ImportQuestionDTO();
        
        Map<String, String> fieldMap = extractFields(block);
        
        String questionType = fieldMap.get(QUESTION_TYPE);
        if (!StringUtils.hasText(questionType)) {
            return null;
        }
        question.setQuestionTypeName(questionType.trim());
        
        String subject = fieldMap.get(SUBJECT);
        if (StringUtils.hasText(subject)) {
            question.setSubjectName(subject.trim());
        }
        
        String content = fieldMap.get(CONTENT);
        if (!StringUtils.hasText(content)) {
            throw new BusinessException("题目内容不能为空");
        }
        question.setContent(content.trim());
        
        String options = fieldMap.get(OPTIONS);
        if (StringUtils.hasText(options)) {
            List<String> optionList = parseOptions(options.trim());
            question.setOptions(com.alibaba.fastjson.JSON.toJSONString(optionList));
        }
        
        String correctAnswer = fieldMap.get(CORRECT_ANSWER);
        String referenceAnswer = fieldMap.get(REFERENCE_ANSWER);
        if (StringUtils.hasText(correctAnswer)) {
            question.setCorrectAnswer(correctAnswer.trim());
        } else if (StringUtils.hasText(referenceAnswer)) {
            question.setCorrectAnswer(referenceAnswer.trim());
        }
        
        String analysis = fieldMap.get(ANALYSIS);
        if (StringUtils.hasText(analysis)) {
            question.setAnalysis(analysis.trim());
        }
        
        return question;
    }

    private Map<String, String> extractFields(String block) {
        Map<String, String> fieldMap = new LinkedHashMap<>();
        
        String[] fieldMarkers = {QUESTION_TYPE, SUBJECT, CONTENT, OPTIONS, CORRECT_ANSWER, REFERENCE_ANSWER, ANALYSIS};
        
        for (String marker : fieldMarkers) {
            int startIndex = block.indexOf(marker);
            if (startIndex >= 0) {
                int endIndex = block.length();
                for (String nextMarker : fieldMarkers) {
                    if (!nextMarker.equals(marker)) {
                        int nextIndex = block.indexOf(nextMarker, startIndex + marker.length());
                        if (nextIndex > startIndex && nextIndex < endIndex) {
                            endIndex = nextIndex;
                        }
                    }
                }
                
                String value = block.substring(startIndex + marker.length(), endIndex);
                int colonIndex = value.indexOf("：");
                if (colonIndex < 0) {
                    colonIndex = value.indexOf(":");
                }
                if (colonIndex >= 0) {
                    value = value.substring(colonIndex + 1);
                }
                fieldMap.put(marker, value.trim());
            }
        }
        
        return fieldMap;
    }

    private List<String> parseOptions(String optionsText) {
        List<String> options = new ArrayList<>();
        String[] lines = optionsText.split("\n");
        
        for (String line : lines) {
            String trimmedLine = line.trim();
            if (StringUtils.hasText(trimmedLine)) {
                if (trimmedLine.matches("^[A-Z][.．:：].*")) {
                    options.add(trimmedLine);
                } else if (!options.isEmpty()) {
                    String lastOption = options.get(options.size() - 1);
                    options.set(options.size() - 1, lastOption + " " + trimmedLine);
                }
            }
        }
        
        return options;
    }

    public String getQuestionTypeCode(String typeName) {
        Map<String, String> typeMapping = new HashMap<>();
        typeMapping.put("单选题", "SINGLE_CHOICE");
        typeMapping.put("单项选择题", "SINGLE_CHOICE");
        typeMapping.put("多选题", "MULTIPLE_CHOICE");
        typeMapping.put("多项选择题", "MULTIPLE_CHOICE");
        typeMapping.put("判断题", "TRUE_FALSE");
        typeMapping.put("是非题", "TRUE_FALSE");
        typeMapping.put("简答题", "SHORT_ANSWER");
        typeMapping.put("问答题", "SHORT_ANSWER");
        typeMapping.put("填空题", "FILL_BLANK");
        
        return typeMapping.get(typeName);
    }
}
