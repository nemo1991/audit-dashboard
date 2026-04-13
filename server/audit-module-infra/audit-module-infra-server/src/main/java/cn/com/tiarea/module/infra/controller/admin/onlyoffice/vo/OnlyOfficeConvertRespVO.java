package cn.com.tiarea.module.infra.controller.admin.onlyoffice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * OnlyOffice 文档转换响应 VO
 *
 * @author tiarea
 */
@Data
public class OnlyOfficeConvertRespVO {

    /**
     * 是否成功
     */
    @Schema(description = "是否成功", example = "true")
    private Boolean success;

    /**
     * 错误消息
     */
    @Schema(description = "错误消息", example = "转换失败")
    private String errorMessage;

    /**
     * 转换后的图片 URL 列表（按页码排序）
     */
    @Schema(description = "转换后的图片 URL 列表", example = "[\"http://example.com/1.png\", \"http://example.com/2.png\"]")
    private List<String> imageUrls;

    /**
     * 总页数
     */
    @Schema(description = "总页数", example = "5")
    private Integer totalPages;

}
