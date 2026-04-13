package cn.com.tiarea.module.infra.service.task;

import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.module.infra.controller.admin.task.vo.TaskInspectRecordPageReqVO;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskInspectRecordDO;

import java.util.List;

/**
 * 审核结果记录 Service 接口
 *
 * @author 芋道源码
 */
public interface TaskInspectRecordService {

    Long create(TaskInspectRecordDO taskInspectRecordDO);
    /**
     * 获得审核结果记录
     *
     * @param id 编号
     * @return 审核结果记录
     */
    TaskInspectRecordDO getTaskInspectRecord(Long id);

    /**
     * 获得审核结果记录分页
     *
     * @param pageReqVO 分页查询
     * @return 审核结果记录分页
     */
    PageResult<TaskInspectRecordDO> getTaskInspectRecordPage(TaskInspectRecordPageReqVO pageReqVO);

    String[] getInspectTypeByTaskId(Long taskId);

    /**
     * 根据任务编号获得审核结果记录列表
     *
     * @param taskId 任务编号
     * @return 审核结果记录列表
     */
    List<TaskInspectRecordDO> getTaskInspectRecordListByTaskId(Long taskId);
}