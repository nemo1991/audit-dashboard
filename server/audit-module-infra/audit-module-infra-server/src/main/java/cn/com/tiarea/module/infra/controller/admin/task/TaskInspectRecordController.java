package cn.com.tiarea.module.infra.controller.admin.task;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.framework.common.pojo.CommonResult;
import cn.com.tiarea.framework.common.util.object.BeanUtils;
import cn.com.tiarea.framework.tenant.core.aop.TenantIgnore;

import static cn.com.tiarea.framework.common.pojo.CommonResult.success;

import cn.com.tiarea.module.infra.controller.admin.task.vo.TaskInspectRecordPageReqVO;
import cn.com.tiarea.module.infra.controller.admin.task.vo.TaskInspectRecordRespVO;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskInspectRecordDO;
import cn.com.tiarea.module.infra.service.task.TaskInspectRecordService;

import java.util.List;


@Tag(name = "管理后台 - 审核结果记录")
@RestController
@RequestMapping("/audit/task-inspect-record")
@Validated
public class TaskInspectRecordController {

    @Resource
    private TaskInspectRecordService taskInspectRecordService;


    @GetMapping("/get")
    @Operation(summary = "获得审核结果记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @TenantIgnore
    public CommonResult<TaskInspectRecordRespVO> getTaskInspectRecord(@RequestParam("id") Long id) {
        TaskInspectRecordDO taskInspectRecord = taskInspectRecordService.getTaskInspectRecord(id);
        return success(BeanUtils.toBean(taskInspectRecord, TaskInspectRecordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得审核结果记录分页")
    @TenantIgnore
    public CommonResult<PageResult<TaskInspectRecordRespVO>> getTaskInspectRecordPage(@Valid TaskInspectRecordPageReqVO pageReqVO) {
        PageResult<TaskInspectRecordDO> pageResult = taskInspectRecordService.getTaskInspectRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TaskInspectRecordRespVO.class));
    }

    @GetMapping("/list-by-task-id")
    @Operation(summary = "根据任务编号获得审核结果记录列表")
    @Parameter(name = "taskId", description = "任务编号", required = true, example = "1024")
    @TenantIgnore
    public CommonResult<List<TaskInspectRecordRespVO>> getTaskInspectRecordListByTaskId(@RequestParam("taskId") Long taskId) {
        List<TaskInspectRecordDO> list = taskInspectRecordService.getTaskInspectRecordListByTaskId(taskId);
        return success(BeanUtils.toBean(list, TaskInspectRecordRespVO.class));
    }

}