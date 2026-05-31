package com.example.mental_health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/**
 * <p>
 * 量表维度因子配置表
 * </p>
 *
 * @author GuoHongyue
 * @since 2026-05-05
 */
@TableName("sys_factor")
public class SysFactor implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 因子主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属量表ID
     */
    private Long scaleId;

    /**
     * 因子名称(如：躯体化、强迫症状、艺术型)
     */
    private String factorName;

    /**
     * 计分公式：0-累加总分，1-求平均分
     */
    private Boolean formulaType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getScaleId() {
        return scaleId;
    }

    public void setScaleId(Long scaleId) {
        this.scaleId = scaleId;
    }

    public String getFactorName() {
        return factorName;
    }

    public void setFactorName(String factorName) {
        this.factorName = factorName;
    }

    public Boolean getFormulaType() {
        return formulaType;
    }

    public void setFormulaType(Boolean formulaType) {
        this.formulaType = formulaType;
    }

    @Override
    public String toString() {
        return "SysFactor{" +
        "id = " + id +
        ", scaleId = " + scaleId +
        ", factorName = " + factorName +
        ", formulaType = " + formulaType +
        "}";
    }
}
