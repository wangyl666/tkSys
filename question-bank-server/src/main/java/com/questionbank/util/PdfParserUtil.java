package com.questionbank.util;

import com.questionbank.dto.ImportQuestionDTO;
import com.questionbank.common.BusinessException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PdfParserUtil {

    private static final Logger logger = LoggerFactory.getLogger(PdfParserUtil.class);

    private static final String QUESTION_TYPE = "【题目类型】";
    private static final String SUBJECT = "【科目】";
    private static final String CONTENT = "【题目内容】";
    private static final String OPTIONS = "【选项】";
    private static final String CORRECT_ANSWER = "【正确答案】";
    private static final String REFERENCE_ANSWER = "【参考答案】";
    private static final String ANALYSIS = "【解析】";
    private static final String SEPARATOR = "---";

    private static final Pattern QUESTION_NUMBER_PATTERN = Pattern.compile(
            "^(\\d+)[.．、\\s]+|" +
            "^[(（]\\d+[)）]\\s*|" +
            "^\\d+\\s*[.．]\\s*"
    );

    private static final Pattern OPTION_PATTERN = Pattern.compile(
            "^\\s*([A-Za-z])[.．:：\\s]+(.+)$"
    );

    private static final Pattern ANSWER_PATTERN = Pattern.compile(
            "正确答案[:：\\s]*([A-Za-z,，\\s]+)|" +
            "答案[:：\\s]*([A-Za-z,，\\s]+)|" +
            "参考答案[:：\\s]*([A-Za-z,，\\s]+)"
    );

    public List<ImportQuestionDTO> parsePdf(InputStream inputStream) throws IOException {
        List<ImportQuestionDTO> questions = new ArrayList<>();
        
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String fullText = stripper.getText(document);
            
            logger.info("PDF解析文本长度: {} 字符", fullText.length());
            
            if (fullText.contains(QUESTION_TYPE) || fullText.contains("---")) {
                logger.info("检测到带【】标记的格式，使用标准解析方式");
                questions = parseStandardFormat(fullText);
            } else {
                logger.info("检测到通用题库格式，使用通用解析方式");
                questions = parseGeneralFormat(fullText);
            }
            
            logger.info("共解析到 {} 道题目", questions.size());
            
        } catch (Exception e) {
            logger.error("PDF解析异常: ", e);
            throw new BusinessException("PDF文件解析失败：" + e.getMessage());
        }
        
        return questions;
    }

    private List<ImportQuestionDTO> parseStandardFormat(String fullText) {
        List<ImportQuestionDTO> questions = new ArrayList<>();
        
        String[] questionBlocks = fullText.split("---");
        
        for (String block : questionBlocks) {
            String trimmedBlock = block.trim();
            if (StringUtils.hasText(trimmedBlock)) {
                ImportQuestionDTO question = parseStandardQuestionBlock(trimmedBlock);
                if (question != null) {
                    questions.add(question);
                }
            }
        }
        
        return questions;
    }

    private ImportQuestionDTO parseStandardQuestionBlock(String block) {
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

    private List<ImportQuestionDTO> parseGeneralFormat(String fullText) {
        List<ImportQuestionDTO> questions = new ArrayList<>();
        
        String[] lines = fullText.split("\n");
        List<String> cleanedLines = new ArrayList<>();
        
        for (String line : lines) {
            String trimmed = line.trim();
            if (StringUtils.hasText(trimmed)) {
                cleanedLines.add(trimmed);
            }
        }
        
        List<Integer> questionStartIndices = new ArrayList<>();
        for (int i = 0; i < cleanedLines.size(); i++) {
            String line = cleanedLines.get(i);
            if (isQuestionStart(line)) {
                questionStartIndices.add(i);
            }
        }
        
        if (questionStartIndices.isEmpty()) {
            return questions;
        }
        
        for (int i = 0; i < questionStartIndices.size(); i++) {
            int startIdx = questionStartIndices.get(i);
            int endIdx = (i < questionStartIndices.size() - 1) ? questionStartIndices.get(i + 1) : cleanedLines.size();
            
            List<String> questionLines = cleanedLines.subList(startIdx, endIdx);
            ImportQuestionDTO question = parseGeneralQuestion(questionLines);
            
            if (question != null && StringUtils.hasText(question.getContent())) {
                questions.add(question);
            }
        }
        
        return questions;
    }

    private boolean isQuestionStart(String line) {
        if (!StringUtils.hasText(line)) {
            return false;
        }
        
        Matcher matcher = QUESTION_NUMBER_PATTERN.matcher(line);
        return matcher.find();
    }

    private ImportQuestionDTO parseGeneralQuestion(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return null;
        }
        
        ImportQuestionDTO question = new ImportQuestionDTO();
        StringBuilder contentBuilder = new StringBuilder();
        List<String> options = new ArrayList<>();
        String correctAnswer = null;
        StringBuilder analysisBuilder = new StringBuilder();
        
        int phase = 0;
        StringBuilder currentOption = null;
        
        for (String line : lines) {
            Matcher optionMatcher = OPTION_PATTERN.matcher(line);
            
            if (optionMatcher.matches()) {
                phase = 1;
                if (currentOption != null) {
                    options.add(currentOption.toString().trim());
                }
                currentOption = new StringBuilder(line);
                continue;
            }
            
            Matcher answerMatcher = ANSWER_PATTERN.matcher(line);
            if (answerMatcher.find()) {
                phase = 2;
                if (currentOption != null) {
                    options.add(currentOption.toString().trim());
                    currentOption = null;
                }
                
                String answer = answerMatcher.group(1);
                if (answer == null) answer = answerMatcher.group(2);
                if (answer == null) answer = answerMatcher.group(3);
                
                if (answer != null) {
                    correctAnswer = answer.trim().toUpperCase();
                }
                continue;
            }
            
            if (phase == 0) {
                if (contentBuilder.length() > 0) {
                    contentBuilder.append(" ");
                }
                contentBuilder.append(line);
            } else if (phase == 1 && currentOption != null) {
                currentOption.append(" ").append(line);
            } else if (phase == 2) {
                if (analysisBuilder.length() > 0) {
                    analysisBuilder.append(" ");
                }
                analysisBuilder.append(line);
            }
        }
        
        if (currentOption != null) {
            options.add(currentOption.toString().trim());
        }
        
        String rawContent = contentBuilder.toString().trim();
        Matcher numberMatcher = QUESTION_NUMBER_PATTERN.matcher(rawContent);
        if (numberMatcher.find()) {
            rawContent = numberMatcher.replaceFirst("").trim();
        }
        
        question.setContent(rawContent);
        question.setQuestionTypeName("单选题");
        question.setSubjectName("未分类");
        
        if (!options.isEmpty()) {
            question.setOptions(com.alibaba.fastjson.JSON.toJSONString(options));
            
            if (correctAnswer != null && correctAnswer.length() > 1) {
                question.setQuestionTypeName("多选题");
            }
        }
        
        if (correctAnswer != null) {
            question.setCorrectAnswer(correctAnswer);
        }
        
        if (analysisBuilder.length() > 0) {
            question.setAnalysis(analysisBuilder.toString().trim());
        }
        
        return question;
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
