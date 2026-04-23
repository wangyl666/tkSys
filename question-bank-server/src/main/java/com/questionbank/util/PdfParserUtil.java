package com.questionbank.util;

import com.questionbank.dto.ImportQuestionDTO;
import com.questionbank.common.BusinessException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PdfParserUtil {

    private static final String QUESTION_TYPE = "【题目类型】";
    private static final String SUBJECT = "【科目】";
    private static final String CONTENT = "【题目内容】";
    private static final String OPTIONS = "【选项】";
    private static final String CORRECT_ANSWER = "【正确答案】";
    private static final String REFERENCE_ANSWER = "【参考答案】";
    private static final String ANALYSIS = "【解析】";
    private static final String SEPARATOR = "---";

    private static final Pattern QUESTION_NUMBER_PATTERN = Pattern.compile("^\\d+[.．、]\\s*");
    private static final Pattern OPTION_PATTERN = Pattern.compile("^([A-Z])[.．:：]\\s*(.+)$");
    private static final Pattern CORRECT_ANSWER_PATTERN = Pattern.compile("^正确答案[：:]\\s*([A-Za-z,，\\s]+)$");

    public List<ImportQuestionDTO> parsePdf(InputStream inputStream) throws IOException {
        List<ImportQuestionDTO> questions = new ArrayList<>();
        
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String fullText = stripper.getText(document);
            
            if (isMarkedFormat(fullText)) {
                questions = parseMarkedFormat(fullText);
            } else {
                questions = parseNaturalFormat(fullText);
            }
        }
        
        return questions;
    }

    private boolean isMarkedFormat(String text) {
        return text.contains(QUESTION_TYPE) || text.contains(CONTENT);
    }

    private List<ImportQuestionDTO> parseMarkedFormat(String fullText) {
        List<ImportQuestionDTO> questions = new ArrayList<>();
        
        String[] questionBlocks = fullText.split("---");
        
        for (String block : questionBlocks) {
            String trimmedBlock = block.trim();
            if (StringUtils.hasText(trimmedBlock)) {
                ImportQuestionDTO question = parseMarkedQuestionBlock(trimmedBlock);
                if (question != null) {
                    questions.add(question);
                }
            }
        }
        
        return questions;
    }

    private ImportQuestionDTO parseMarkedQuestionBlock(String block) {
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

    private List<ImportQuestionDTO> parseNaturalFormat(String fullText) {
        List<ImportQuestionDTO> questions = new ArrayList<>();
        
        String[] lines = fullText.split("\\r?\\n");
        List<String> normalizedLines = new ArrayList<>();
        
        for (String line : lines) {
            String trimmed = line.trim();
            if (StringUtils.hasText(trimmed)) {
                normalizedLines.add(trimmed);
            }
        }
        
        List<List<String>> questionBlocks = splitIntoQuestionBlocks(normalizedLines);
        
        for (List<String> block : questionBlocks) {
            ImportQuestionDTO question = parseNaturalQuestionBlock(block);
            if (question != null) {
                questions.add(question);
            }
        }
        
        return questions;
    }

    private List<List<String>> splitIntoQuestionBlocks(List<String> lines) {
        List<List<String>> blocks = new ArrayList<>();
        List<String> currentBlock = null;
        
        for (String line : lines) {
            if (isQuestionStart(line)) {
                if (currentBlock != null && !currentBlock.isEmpty()) {
                    blocks.add(currentBlock);
                }
                currentBlock = new ArrayList<>();
            }
            if (currentBlock != null) {
                currentBlock.add(line);
            }
        }
        
        if (currentBlock != null && !currentBlock.isEmpty()) {
            blocks.add(currentBlock);
        }
        
        return blocks;
    }

    private boolean isQuestionStart(String line) {
        Matcher matcher = QUESTION_NUMBER_PATTERN.matcher(line);
        if (matcher.find()) {
            String afterNumber = line.substring(matcher.end()).trim();
            return !isOptionLine(afterNumber) && !isCorrectAnswerLine(afterNumber);
        }
        return false;
    }

    private boolean isOptionLine(String line) {
        return OPTION_PATTERN.matcher(line).matches();
    }

    private boolean isCorrectAnswerLine(String line) {
        return CORRECT_ANSWER_PATTERN.matcher(line).matches();
    }

    private ImportQuestionDTO parseNaturalQuestionBlock(List<String> block) {
        if (block == null || block.isEmpty()) {
            return null;
        }
        
        ImportQuestionDTO question = new ImportQuestionDTO();
        StringBuilder contentBuilder = new StringBuilder();
        List<String> options = new ArrayList<>();
        String correctAnswer = null;
        boolean inOptions = false;
        
        for (int i = 0; i < block.size(); i++) {
            String line = block.get(i);
            
            if (i == 0) {
                Matcher numberMatcher = QUESTION_NUMBER_PATTERN.matcher(line);
                if (numberMatcher.find()) {
                    line = line.substring(numberMatcher.end()).trim();
                }
            }
            
            Matcher optionMatcher = OPTION_PATTERN.matcher(line);
            Matcher answerMatcher = CORRECT_ANSWER_PATTERN.matcher(line);
            
            if (answerMatcher.matches()) {
                correctAnswer = answerMatcher.group(1).trim().toUpperCase();
                correctAnswer = correctAnswer.replaceAll("[,，\\s]+", "");
                inOptions = false;
            } else if (optionMatcher.matches()) {
                inOptions = true;
                options.add(line);
            } else if (inOptions) {
                if (!options.isEmpty()) {
                    String lastOption = options.get(options.size() - 1);
                    options.set(options.size() - 1, lastOption + " " + line);
                }
            } else {
                if (contentBuilder.length() > 0) {
                    contentBuilder.append(" ");
                }
                contentBuilder.append(line);
            }
        }
        
        String content = contentBuilder.toString().trim();
        if (!StringUtils.hasText(content)) {
            return null;
        }
        question.setContent(content);
        
        if (!options.isEmpty()) {
            question.setOptions(com.alibaba.fastjson.JSON.toJSONString(options));
        }
        
        if (StringUtils.hasText(correctAnswer)) {
            question.setCorrectAnswer(correctAnswer);
        }
        
        String questionType = inferQuestionType(options, correctAnswer);
        question.setQuestionTypeName(questionType);
        
        return question;
    }

    private String inferQuestionType(List<String> options, String correctAnswer) {
        if (options == null || options.isEmpty()) {
            if (correctAnswer != null && (correctAnswer.equals("对") || correctAnswer.equals("错") || 
                correctAnswer.equals("正确") || correctAnswer.equals("错误") ||
                correctAnswer.equals("√") || correctAnswer.equals("×"))) {
                return "判断题";
            }
            return "简答题";
        }
        
        if (correctAnswer != null && correctAnswer.length() > 1) {
            return "多选题";
        }
        
        if (options.size() == 2) {
            String opt1 = options.get(0).toLowerCase();
            String opt2 = options.get(1).toLowerCase();
            if ((opt1.contains("对") || opt1.contains("正确") || opt1.contains("√")) &&
                (opt2.contains("错") || opt2.contains("错误") || opt2.contains("×"))) {
                return "判断题";
            }
        }
        
        return "单选题";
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
