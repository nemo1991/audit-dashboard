package cn.com.tiarea.module.infra.controller.admin.task.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.com.tiarea.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.com.tiarea.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 审核任务分页 Request VO")
@Data
public class TaskPageReqVO extends PageParam {

    @Schema(description = "名字", example = "张三")
    private String name;

    @Schema(description = "审核类型", example = "2")
    private String inspectType;

    @Schema(description = "对象类型", example = "2")
    private String objectType;

    @Schema(description = "文本内容")
    private String text;

    @Schema(description = "文件")
    private String file;

    @Schema(description = "文件", example = "https://www.iocoder.cn")
    private String url;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}