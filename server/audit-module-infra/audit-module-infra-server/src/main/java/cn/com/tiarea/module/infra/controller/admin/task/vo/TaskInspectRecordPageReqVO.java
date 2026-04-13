package cn.com.tiarea.module.infra.controller.admin.task.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.com.tiarea.framework.common.pojo.PageParam;

@Schema(description = "管理后台 - 审核结果记录分页 Request VO")
@Data
public class TaskInspectRecordPageReqVO extends PageParam {

    @Schema(description = "任务编号", example = "14411")
    private Long taskId;

    @Schema(description = "审核类型", example = "2")
    private String inspectType;

}