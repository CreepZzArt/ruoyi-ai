package com.ruoyi.ai.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * AI厂商对象 ai_factory
 */
public class AiFactory extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 厂商ID
     */
    @Excel(name = "厂商编号")
    private Long id;

    /**
     * 厂商名称
     */
    @Excel(name = "厂商名称")
    private String factoryName;

    /**
     * 厂商编码
     */
    @Excel(name = "厂商编码")
    private String factoryCode;

    /**
     * 状态（0正常 1停用）
     */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /**
     * 显示顺序
     */
    @Excel(name = "显示顺序")
    private Integer orderNum;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String remark;

    public AiFactory() {
    }

    // getter/setter 省略（可以使用Lombok @Data，或者手动生成）

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("factoryName", getFactoryName())
                .append("factoryCode", getFactoryCode())
                .append("status", getStatus())
                .append("orderNum", getOrderNum())
                .append("remark", getRemark())
                .append("createTime", getCreateTime())
                .toString();
    }

    public Long getId() {
        return this.id;
    }

    public String getFactoryName() {
        return this.factoryName;
    }

    public String getFactoryCode() {
        return this.factoryCode;
    }

    public String getStatus() {
        return this.status;
    }

    public Integer getOrderNum() {
        return this.orderNum;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setFactoryName(String factoryName) {
        this.factoryName = factoryName;
    }

    public void setFactoryCode(String factoryCode) {
        this.factoryCode = factoryCode;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setOrderNum(Integer orderNum) {
        this.orderNum = orderNum;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiFactory)) return false;
        final AiFactory other = (AiFactory) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$factoryName = this.getFactoryName();
        final Object other$factoryName = other.getFactoryName();
        if (this$factoryName == null ? other$factoryName != null : !this$factoryName.equals(other$factoryName))
            return false;
        final Object this$factoryCode = this.getFactoryCode();
        final Object other$factoryCode = other.getFactoryCode();
        if (this$factoryCode == null ? other$factoryCode != null : !this$factoryCode.equals(other$factoryCode))
            return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$orderNum = this.getOrderNum();
        final Object other$orderNum = other.getOrderNum();
        if (this$orderNum == null ? other$orderNum != null : !this$orderNum.equals(other$orderNum)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiFactory;
    }

    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $factoryName = this.getFactoryName();
        result = result * PRIME + ($factoryName == null ? 43 : $factoryName.hashCode());
        final Object $factoryCode = this.getFactoryCode();
        result = result * PRIME + ($factoryCode == null ? 43 : $factoryCode.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $orderNum = this.getOrderNum();
        result = result * PRIME + ($orderNum == null ? 43 : $orderNum.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        return result;
    }
}