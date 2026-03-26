package com.ruoyi.ai.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * API密钥配置对象 ai_api_config
 */
public class AiApiConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 配置ID */
    @Excel(name = "配置编号")
    private Long id;

    /** 配置名称 */
    @Excel(name = "配置名称")
    private String configName;

    /** 所属厂商ID */
    @Excel(name = "厂商ID")
    private Long factoryId;

    /** API密钥（加密存储） */
    private String apiKey;

    /** API地址 */
    @Excel(name = "API地址")
    private String baseUrl;

    /** 每分钟请求限制 */
    @Excel(name = "请求限制")
    private Integer rateLimit;

    /** 轮询权重 */
    @Excel(name = "轮询权重")
    private Integer weight;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 厂商信息（用于关联查询） */
    private AiFactory factory;

    /** 解密后的密钥（不存入数据库） */
    private transient String decryptedKey;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public Long getFactoryId() {
        return factoryId;
    }

    public void setFactoryId(Long factoryId) {
        this.factoryId = factoryId;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Integer getRateLimit() {
        return rateLimit;
    }

    public void setRateLimit(Integer rateLimit) {
        this.rateLimit = rateLimit;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public AiFactory getFactory() {
        return factory;
    }

    public void setFactory(AiFactory factory) {
        this.factory = factory;
    }

    public String getDecryptedKey() {
        return decryptedKey;
    }

    public void setDecryptedKey(String decryptedKey) {
        this.decryptedKey = decryptedKey;
    }

    @Override
    public String toString() {
        return "AiApiConfig{" +
                "id=" + id +
                ", configName='" + configName + '\'' +
                ", factoryId=" + factoryId +
                ", rateLimit=" + rateLimit +
                ", weight=" + weight +
                '}';
    }
}