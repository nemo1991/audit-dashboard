package cn.com.tiarea.module.infra.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 审核结果记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TaskInspectRecordRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "324")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "14411")
    @ExcelProperty("任务编号")
    private Long taskId;

    @Schema(description = "审核类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("审核类型")
    private String inspectType;

    @Schema(description = "审核结果", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("审核结果")
    private String inspectResult;

    @Schema(description = "审核结果", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("审核结果")
    private String inspectJson;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}