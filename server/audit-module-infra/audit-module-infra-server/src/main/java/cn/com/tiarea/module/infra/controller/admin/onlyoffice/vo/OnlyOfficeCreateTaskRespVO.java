package cn.com.tiarea.module.infra.controller.admin.onlyoffice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * OnlyOffice 创建异步转换任务响应 VO
 *
 * @author tiarea
 */
@Data
public class OnlyOfficeCreateTaskRespVO {

    /**
     * 任务编号
     */
    @Schema(description = "任务编号", example = "1234567890", requiredMode = Schema.RequiredMode.REQUIRED)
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
    @Schema(description = "转换进度", example = "0")
    private Integer progress;

}
