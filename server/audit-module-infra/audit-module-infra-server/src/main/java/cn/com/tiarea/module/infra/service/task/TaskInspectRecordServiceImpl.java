package cn.com.tiarea.module.infra.service.task;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.module.infra.controller.admin.task.vo.TaskInspectRecordPageReqVO;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskInspectRecordDO;
import cn.com.tiarea.module.infra.dal.mysql.task.TaskInspectRecordMapper;

/**
 * 审核结果记录 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class TaskInspectRecordServiceImpl implements TaskInspectRecordService {

    @Resource
    private TaskInspectRecordMapper taskInspectRecordMapper;

    @Override
    public Long create(TaskInspectRecordDO taskInspectRecordDO) {
         taskInspectRecordMapper.insert(taskInspectRecordDO);
         return taskInspectRecordDO.getId();
    }
    @Override
    public TaskInspectRecordDO getTaskInspectRecord(Long id) {
        return taskInspectRecordMapper.selectById(id);
    }

    @Override
    public PageResult<TaskInspectRecordDO> getTaskInspectRecordPage(TaskInspectRecordPageReqVO pageReqVO) {
        return taskInspectRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public String[] getInspectTypeByTaskId(Long taskId) {
        List<String> inspectTypes = taskInspectRecordMapper.selectList(
                new LambdaQueryWrapper<TaskInspectRecordDO>()
                        .select(TaskInspectRecordDO::getInspectType)
                        .eq(TaskInspectRecordDO::getTaskId, taskId)
                        .groupBy(TaskInspectRecordDO::getInspectType) // 通过分组实现去重
        ).stream()
                .map(TaskInspectRecordDO::getInspectType)
                .collect(Collectors.toList());
        return inspectTypes.toArray(new String[0]);
    }

    @Override
    public List<TaskInspectRecordDO> getTaskInspectRecordListByTaskId(Long taskId) {
        return taskInspectRecordMapper.selectList(
                new LambdaQueryWrapper<TaskInspectRecordDO>()
                        .eq(TaskInspectRecordDO::getTaskId, taskId)
                        .orderByDesc(TaskInspectRecordDO::getId)
        );
    }
}