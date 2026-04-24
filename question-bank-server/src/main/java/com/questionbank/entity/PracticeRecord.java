package com.questionbank.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("practice_record")
public class PracticeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String practiceType;
    
    private Long examPaperId;
    
    private Long subjectId;
    
    private Long questionTypeId;
    
    private Integer questionCount;
    
    private Integer correctCount;
    
    private Integer score;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(exist = false)
    private String userName;
    
    @TableField(exist = false)
    private String subjectName;
    
    @TableField(exist = false)
    private String examPaperTitle;
}
