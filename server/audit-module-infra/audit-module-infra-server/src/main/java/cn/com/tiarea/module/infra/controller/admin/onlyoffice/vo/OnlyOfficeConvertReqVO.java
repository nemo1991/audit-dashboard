package cn.com.tiarea.module.infra.controller.admin.onlyoffice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;

/**
 * OnlyOffice 文档转换请求 VO
 *
 * @author tiarea
 */
@Data
public class OnlyOfficeConvertReqVO {

    /**
     * 文件访问地址（S3 路径或完整 URL）
     */
    @NotEmpty(message = "文件访问地址不能为空")
    @Schema(description = "文件访问地址", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "http://s3.example.com/bucket/file.docx")
    private String fileUrl;

    /**
     * 文件名称
     * 如果为空，会从 fileUrl 中自动提取
     */
    @Schema(description = "文件名称（为空时从 URL 自动提取）", example = "test.docx")
    private String fileName;

    /**
     * 目标格式
     */
    @Schema(description = "目标格式", example = "png")
    private String format = "png";

}
