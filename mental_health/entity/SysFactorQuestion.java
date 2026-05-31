package com.example.mental_health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/**
 * <p>
 * 量表因子与题目映射规则表
 * </p>
 *
 * @author GuoHongyue
 * @since 2026-05-05
 */
@TableName("sys_factor_question")
public class SysFactorQuestion implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 映射主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属因子ID
     */
    private Long factorId;

    /**
     * 关联题目ID
     */
    private Long questionId;

    /**
     * 是否反向计分：0-否(正向)，1-是(反向)
     */
    private Boolean isReverse;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFactorId() {
        return factorId;
    }

    public void setFactorId(Long factorId) {
        this.factorId = factorId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Boolean getIsReverse() {
        return isReverse;
    }

    public void setIsReverse(Boolean isReverse) {
        this.isReverse = isReverse;
    }

    @Override
    public String toString() {
        return "SysFactorQuestion{" +
        "id = " + id +
        ", factorId = " + factorId +
        ", questionId = " + questionId +
        ", isReverse = " + isReverse +
        "}";
    }
}
