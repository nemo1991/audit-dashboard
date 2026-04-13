package cn.com.tiarea.module.infra.service.task;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import cn.com.tiarea.module.infra.controller.admin.task.vo.*;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskDO;
import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.framework.common.util.object.BeanUtils;

import cn.com.tiarea.module.infra.dal.mysql.task.TaskMapper;

import static cn.com.tiarea.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.com.tiarea.module.infra.enums.ErrorCodeConstants.*;

/**
 * 审核任务 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class TaskServiceImpl implements TaskService {

    @Resource
    private TaskMapper taskMapper;

    @Override
    public Long createTask(TaskSaveReqVO createReqVO) {
        // 插入
        TaskDO task = BeanUtils.toBean(createReqVO, TaskDO.class,
                obj -> {
                    obj.setInspectType(String.join(",",createReqVO.getInspectType()));
                });
        taskMapper.insert(task);

        // 返回
        return task.getId();
    }

    @Override
    public void updateTask(TaskSaveReqVO updateReqVO) {
        // 校验存在
        validateTaskExists(updateReqVO.getId());
        // 更新
        TaskDO updateObj = BeanUtils.toBean(updateReqVO, TaskDO.class,
                obj -> {
                    obj.setInspectType(String.join(",",updateReqVO.getInspectType()));
                });
        taskMapper.updateById(updateObj);
    }
    
    public void updateTask(TaskDO taskDO) {
        // 校验存在
        validateTaskExists(taskDO.getId());
        // 更新
        taskMapper.updateById(taskDO);
    }

    @Override
    public void deleteTask(Long id) {
        // 校验存在
        validateTaskExists(id);
        // 删除
        taskMapper.deleteById(id);
    }

    @Override
    public void deleteTaskListByIds(List<Long> ids) {
        // 删除
        taskMapper.deleteByIds(ids);
    }

    private void validateTaskExists(Long id) {
        if (taskMapper.selectById(id) == null) {
            throw exception(TASK_NOT_EXISTS);
        }
    }

    @Override
    public TaskDO getTask(Long id) {
        return taskMapper.selectById(id);
    }

    @Override
    public PageResult<TaskDO> getTaskPage(TaskPageReqVO pageReqVO) {
        return taskMapper.selectPage(pageReqVO);
    }

}