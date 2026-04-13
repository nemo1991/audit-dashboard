package cn.com.tiarea.module.infra.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 审核任务 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TaskRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23148")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("名字")
    private String name;

    @Schema(description = "审核类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("审核类型")
    private String inspectType;

    @Schema(description = "对象类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("对象类型")
    private String objectType;

    @Schema(description = "文本内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("文本内容")
    private String text;

    @Schema(description = "文件")
    @ExcelProperty("文件")
    private String file;

    @Schema(description = "文件", example = "https://www.iocoder.cn")
    @ExcelProperty("文件")
    private String url;
    
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}