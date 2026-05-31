package com.example.mental_health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 测评记录实体类 - 严格对应数据库 sys_test_record 表
 */
@TableName("sys_test_record") // 确保这里的表名和数据库一致
public class TestRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long scaleId;

    private Double totalScore;

    private String evaluation;

    private Boolean isWarning;

    // 使用 @TableField 建立 Java 属性和数据库字段的映射
    @TableField("test_time")
    private LocalDateTime createTime; // 这样你 Controller 里的 getCreateTime 就不需要改了

    private Integer duration;

    private Integer isValid;

    private String invalidReason;

    @TableField("factor_results")
    private String factorResult; // 对应数据库的 factor_results

    // Getter 和 Setter (或者直接在类上加 @Data)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getScaleId() { return scaleId; }
    public void setScaleId(Long scaleId) { this.scaleId = scaleId; }
    public Double getTotalScore() { return totalScore; }
    public void setTotalScore(Double totalScore) { this.totalScore = totalScore; }
    public String getEvaluation() { return evaluation; }
    public void setEvaluation(String evaluation) { this.evaluation = evaluation; }
    public Boolean getIsWarning() { return isWarning; }
    public void setIsWarning(Boolean isWarning) { this.isWarning = isWarning; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getFactorResult() { return factorResult; }
    public void setFactorResult(String factorResult) { this.factorResult = factorResult; }
}