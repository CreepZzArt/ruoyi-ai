package com.ruoyi.ai.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * AI模型对象 ai_model
 */
public class AiModel extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 模型ID */
    @Excel(name = "模型编号")
    private Long id;

    /** 所属厂商ID */
    @Excel(name = "厂商ID")
    private Long factoryId;

    /** 模型显示名称 */
    @Excel(name = "模型名称")
    private String modelName;

    /** 模型调用代码 */
    @Excel(name = "模型编码")
    private String modelCode;

    /** 模型类型（1=文本 2=图像 3=语音） */
    @Excel(name = "模型类型", readConverterExp = "1=文本,2=图像,3=语音")
    private String modelType;

    /** 输入价格（每千token） */
    @Excel(name = "输入价格")
    private BigDecimal inputPrice;

    /** 输出价格（每千token） */
    @Excel(name = "输出价格")
    private BigDecimal outputPrice;

    /** 最大上下文长度 */
    @Excel(name = "最大上下文")
    private Integer maxContext;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 厂商信息（用于关联查询） */
    private AiFactory factory;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFactoryId() {
        return factoryId;
    }

    public void setFactoryId(Long factoryId) {
        this.factoryId = factoryId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getModelCode() {
        return modelCode;
    }

    public void setModelCode(String modelCode) {
        this.modelCode = modelCode;
    }

    public String getModelType() {
        return modelType;
    }

    public void setModelType(String modelType) {
        this.modelType = modelType;
    }

    public BigDecimal getInputPrice() {
        return inputPrice;
    }

    public void setInputPrice(BigDecimal inputPrice) {
        this.inputPrice = inputPrice;
    }

    public BigDecimal getOutputPrice() {
        return outputPrice;
    }

    public void setOutputPrice(BigDecimal outputPrice) {
        this.outputPrice = outputPrice;
    }

    public Integer getMaxContext() {
        return maxContext;
    }

    public void setMaxContext(Integer maxContext) {
        this.maxContext = maxContext;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public AiFactory getFactory() {
        return factory;
    }

    public void setFactory(AiFactory factory) {
        this.factory = factory;
    }

    @Override
    public String toString() {
        return "AiModel{" +
                "id=" + id +
                ", modelName='" + modelName + '\'' +
                ", modelCode='" + modelCode + '\'' +
                ", factoryId=" + factoryId +
                '}';
    }
}