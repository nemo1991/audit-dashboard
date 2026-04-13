package cn.com.tiarea.module.infra.service.task;

import java.util.*;
import jakarta.validation.*;
import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.module.infra.controller.admin.task.vo.*;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskDO;
import cn.com.tiarea.framework.common.pojo.PageParam;

/**
 * 审核任务 Service 接口
 *
 * @author 芋道源码
 */
public interface TaskService {

    /**
     * 创建审核任务
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTask(@Valid TaskSaveReqVO createReqVO);

    /**
     * 更新审核任务
     *
     * @param updateReqVO 更新信息
     */
    void updateTask(@Valid TaskSaveReqVO updateReqVO);

    void updateTask(@Valid TaskDO taskDO);

    /**
     * 删除审核任务
     *
     * @param id 编号
     */
    void deleteTask(Long id);

    /**
     * 批量删除审核任务
     *
     * @param ids 编号
     */
    void deleteTaskListByIds(List<Long> ids);

    /**
     * 获得审核任务
     *
     * @param id 编号
     * @return 审核任务
     */
    TaskDO getTask(Long id);

    /**
     * 获得审核任务分页
     *
     * @param pageReqVO 分页查询
     * @return 审核任务分页
     */
    PageResult<TaskDO> getTaskPage(TaskPageReqVO pageReqVO);

}