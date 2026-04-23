package com.questionbank.dto;

import lombok.Data;
import java.util.List;

@Data
public class ImportResultDTO {
    private Integer successCount;
    private Integer failCount;
    private List<FailDetail> failDetails;

    @Data
    public static class FailDetail {
        private Integer index;
        private String questionTitle;
        private String errorMsg;
    }
}
