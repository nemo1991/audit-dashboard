package cn.com.tiarea.module.infra.dal.dataobject.onlyoffice;

import cn.com.tiarea.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * OnlyOffice 文档转换任务
 *
 * @author tiarea
 */
@TableName("infra_onlyoffice_task")
@KeySequence("infra_onlyoffice_task_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class OnlyOfficeTaskDO extends BaseDO {

    /**
     * 任务 ID
     */
    @TableId
    private Long id;

    /**
     * 任务编号（用于外部查询，UUID 或雪花算法）
     */
    private String taskNo;

    /**
     * 源文件 URL
     */
    private String sourceUrl;

    /**
     * 源文件名称
     */
    private String sourceFileName;

    /**
     * 源文件大小（字节）
     */
    private Long sourceFileSize;

    /**
     * 目标格式（png, jpg, pdf 等）
     */
    private String targetFormat;

    /**
     * 转换状态
     *
     * @see cn.com.tiarea.module.infra.enums.onlyoffice.OnlyOfficeTaskStatusEnum
     */
    private Integer status;

    /**
     * OnlyOffice 转换 Key（用于查询转换状态）
     */
    private String onlyOfficeKey;

    /**
     * 转换结果 URL（JSON 格式，多页时使用逗号分隔）
     */
    private String resultUrls;

    /**
     * 总页数
     */
    private Integer totalPages;

    /**
     * 错误消息
     */
    private String errorMsg;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 最后检查时间
     */
    private LocalDateTime lastCheckTime;

    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

}
