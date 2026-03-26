package com.ruoyi.ai.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * 智能助手配置对象 ai_assistant
 */
public class AiAssistant extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 助手ID */
    @Excel(name = "助手编号")
    private Long id;

    /** 助手名称 */
    @Excel(name = "助手名称")
    private String assistantName;

    /** 助手编码（唯一） */
    @Excel(name = "助手编码")
    private String assistantCode;

    /** 是否开启（0开启 1关闭） */
    @Excel(name = "状态", readConverterExp = "0=开启,1=关闭")
    private String enabled;

    /** 系统Prompt */
    @Excel(name = "系统提示词")
    private String promptTemplate;

    /** 使用的模型ID */
    @Excel(name = "模型ID")
    private Long modelId;

    /** 使用的API配置ID */
    @Excel(name = "API配置ID")
    private Long apiConfigId;

    /** 最大输出token数 */
    @Excel(name = "最大输出token")
    private Integer maxTokens;

    /** 温度参数 */
    @Excel(name = "温度")
    private BigDecimal temperature;

    /** 欢迎语 */
    @Excel(name = "欢迎语")
    private String welcomeMsg;

    /** 模型信息（用于关联查询） */
    private AiModel model;

    /** API配置信息（用于关联查询） */
    private AiApiConfig apiConfig;

    /** 厂商信息（用于关联查询） */
    private AiFactory factory;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAssistantName() {
        return assistantName;
    }

    public void setAssistantName(String assistantName) {
        this.assistantName = assistantName;
    }

    public String getAssistantCode() {
        return assistantCode;
    }

    public void setAssistantCode(String assistantCode) {
        this.assistantCode = assistantCode;
    }

    public String getEnabled() {
        return enabled;
    }

    public void setEnabled(String enabled) {
        this.enabled = enabled;
    }

    public String getPromptTemplate() {
        return promptTemplate;
    }

    public void setPromptTemplate(String promptTemplate) {
        this.promptTemplate = promptTemplate;
    }

    public Long getModelId() {
        return modelId;
    }

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }

    public Long getApiConfigId() {
        return apiConfigId;
    }

    public void setApiConfigId(Long apiConfigId) {
        this.apiConfigId = apiConfigId;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public String getWelcomeMsg() {
        return welcomeMsg;
    }

    public void setWelcomeMsg(String welcomeMsg) {
        this.welcomeMsg = welcomeMsg;
    }

    public AiModel getModel() {
        return model;
    }

    public void setModel(AiModel model) {
        this.model = model;
    }

    public AiApiConfig getApiConfig() {
        return apiConfig;
    }

    public void setApiConfig(AiApiConfig apiConfig) {
        this.apiConfig = apiConfig;
    }

    public AiFactory getFactory() {
        return factory;
    }

    public void setFactory(AiFactory factory) {
        this.factory = factory;
    }

    @Override
    public String toString() {
        return "AiAssistant{" +
                "id=" + id +
                ", assistantName='" + assistantName + '\'' +
                ", assistantCode='" + assistantCode + '\'' +
                ", enabled='" + enabled + '\'' +
                '}';
    }
}