package cn.com.tiarea.module.infra.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 审核任务新增/修改 Request VO")
@Data
public class TaskSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "任务名称不能为空")
    private String name;

    @Schema(description = "审核类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "审核类型不能为空")
    private String[] inspectType;

    @Schema(description = "对象类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "对象类型不能为空")
    private String objectType;

    @Schema(description = "文本内容")
    private String text;

    @Schema(description = "文件")
    private String file;

    @Schema(description = "链接")
    private String url;
    
    private Integer status;
}

