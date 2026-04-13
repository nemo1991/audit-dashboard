package cn.com.tiarea.module.infra.enums.onlyoffice;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * OnlyOffice 转换任务状态枚举
 *
 * @author tiarea
 */
@AllArgsConstructor
@Getter
public enum OnlyOfficeTaskStatusEnum {

    /**
     * 待处理
     */
    PENDING(0, "待处理"),

    /**
     * 处理中（OnlyOffice 正在转换）
     */
    PROCESSING(1, "处理中"),

    /**
     * 转换成功
     */
    SUCCESS(2, "转换成功"),

    /**
     * 转换失败
     */
    FAILED(3, "转换失败"),

    /**
     * 已过期（转换结果已清理）
     */
    EXPIRED(4, "已过期");

    private final Integer code;
    private final String desc;

    /**
     * 根据状态码获取枚举
     */
    public static OnlyOfficeTaskStatusEnum valueOf(Integer code) {
        if (code == null) {
            return null;
        }
        for (OnlyOfficeTaskStatusEnum status : values()) {
            if (StrUtil.equals(code, status.getCode())) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为终态
     */
    public boolean isFinal() {
        return this == SUCCESS || this == FAILED || this == EXPIRED;
    }

}
