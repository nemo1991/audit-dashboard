package cn.com.tiarea.module.infra.dal.dataobject.task;

import lombok.*;
import software.amazon.awssdk.services.s3.endpoints.internal.Value.Int;

import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.com.tiarea.framework.mybatis.core.dataobject.BaseDO;

/**
 * 审核任务 DO
 *
 * @author 芋道源码
 */
@TableName("audit_task")
@KeySequence("audit_task_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 名字
     */
    private String name;
    /**
     * 审核类型
     */
    private String inspectType;
    /**
     * 对象类型
     */
    private String objectType;
    /**
     * 文本内容
     */
    private String text;
    /**
     * 文件
     */
    private String file;
    /**
     * 文件
     */
    private String url;

    private Integer status;

}