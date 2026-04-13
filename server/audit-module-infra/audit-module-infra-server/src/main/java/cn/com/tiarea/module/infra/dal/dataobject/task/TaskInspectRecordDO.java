package cn.com.tiarea.module.infra.dal.dataobject.task;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.com.tiarea.framework.mybatis.core.dataobject.BaseDO;

/**
 * 审核结果记录 DO
 *
 * @author 芋道源码
 */
@TableName("audit_task_inspect_record")
@KeySequence("audit_task_inspect_record_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskInspectRecordDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 任务编号
     */
    private Long taskId;
    /**
     * 审核类型
     */
    private String inspectType;
    /**
     * 审核结果
     */
    private String inspectResult;
    /**
     * 审核结果
     */
    private String inspectJson;


}