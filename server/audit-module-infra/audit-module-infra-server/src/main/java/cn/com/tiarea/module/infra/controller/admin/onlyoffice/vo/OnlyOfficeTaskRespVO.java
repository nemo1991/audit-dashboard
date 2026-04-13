package cn.com.tiarea.module.infra.controller.admin.onlyoffice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * OnlyOffice 异步转换任务响应 VO
 *
 * @author tiarea
 */
@Data
public class OnlyOfficeTaskRespVO {

    /**
     * 任务编号
     */
    @Schema(description = "任务编号", example = "1234567890")
    private String taskNo;

    /**
     * 转换状态
     */
    @Schema(description = "转换状态", example = "1")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述", example = "处理中")
    private String statusDesc;

    /**
     * 转换进度（0-100）
     */
    @Schema(description = "转换进度", example = "50")
    private Integer progress;

    /**
     * 错误消息
     */
    @Schema(description = "错误消息", example = "转换失败")
    private String errorMessage;

    /**
     * 转换后的图片 URL 列表（按页码排序）
     */
    @Schema(description = "转换后的图片 URL 列表", example = "[\"http://example.com/1.png\", \"http://example.com/2.png\"]")
    private java.util.List<String> imageUrls;

    /**
     * 总页数
     */
    @Schema(description = "总页数", example = "5")
    private Integer totalPages;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2025-01-01 12:00:00")
    private String createTime;

    /**
     * 完成时间
     */
    @Schema(description = "完成时间", example = "2025-01-01 12:05:00")
    private String finishTime;

    /**
     * 过期时间
     */
    @Schema(description = "过期时间", example = "2025-01-02 12:00:00")
    private String expireTime;

}
