package cn.com.tiarea.module.infra.controller.admin.task;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import java.util.*;

import javax.print.attribute.standard.Media;

import java.nio.file.Paths;

import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.framework.common.exception.enums.GlobalErrorCodeConstants;
import cn.com.tiarea.framework.common.pojo.CommonResult;
import cn.com.tiarea.framework.common.util.object.BeanUtils;
import cn.com.tiarea.framework.tenant.core.aop.TenantIgnore;

import static cn.com.tiarea.framework.common.pojo.CommonResult.error;
import static cn.com.tiarea.framework.common.pojo.CommonResult.success;

import cn.com.tiarea.module.infra.controller.admin.task.vo.*;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskDO;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskInspectRecordDO;
import cn.com.tiarea.module.infra.service.task.*;
import cn.hutool.core.io.IoUtil;
import cn.com.tiarea.module.infra.controller.admin.file.vo.file.*;
import cn.com.tiarea.module.infra.service.file.FileService;
import cn.com.tiarea.module.infra.service.file.FileConfigService;

@Tag(name = "管理后台 - 审核任务")
@RestController
@RequestMapping("/audit/task")
@Validated
public class TaskController {

    @Resource
    private TaskService taskService;

    @Resource
    private FileService fileService;

    @Resource
    private TaskInspectRecordService taskInspectRecordService;

    @Resource
    private FileConfigService fileConfigService;

    @Resource
    private TaskInspectFeign taskInspectFeign;

    @Value("${audit.inspect-callback}")
    private String callbackUrl;

    @PostMapping("/create")
    @Operation(summary = "创建审核任务")
    public CommonResult<Long> createTask(@Valid @RequestBody TaskSaveReqVO createReqVO) throws Exception {
        return success(taskService.createTask(createReqVO));
    }

    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "模式一：后端上传文件")
    @Parameter(name = "file", description = "文件附件", required = true, schema = @Schema(type = "string", format = "binary"))
    public CommonResult<String> uploadFile(@Valid FileUploadReqVO uploadReqVO) throws Exception {
        MultipartFile file = uploadReqVO.getFile();
        byte[] content = IoUtil.readBytes(file.getInputStream());
        return success(fileService.createFileOutPath(content, file.getOriginalFilename(),
                uploadReqVO.getDirectory(), file.getContentType()));
    }

    @PostMapping("/inspect")
    public CommonResult<String> inspect(@Valid @RequestBody TaskReqVO reqVO) throws Exception {

        TaskDO task = taskService.getTask(reqVO.getId());

        MultipartFile multipartFile = null;
        
        if ("file".equals(task.getObjectType())) {
            Long fileConfigId = fileConfigService.getMasterFileClient().getId();

            byte[] content = fileService.getFileContent(fileConfigId, task.getFile());

            String fileName = Paths.get(task.getFile()).getFileName().toString();
            multipartFile = new ByteArrayMultipartFile(content, fileName, fileName);
        }

        Boolean ret = "success".equals(taskInspectFeign.inspect(task.getInspectType(),
                task.getObjectType(),
                task.getId().toString(),
                callbackUrl,
                multipartFile,
                task.getText(),
                task.getUrl()).getMessage());

        if (ret) {
            task.setStatus(1);
            taskService.updateTask(task);
            return success("调用审核接口成功");
        }

        return error(GlobalErrorCodeConstants.UNKNOWN.getCode(), "调用审核接口失败");
    }

    @PostMapping(value = "/callback", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PermitAll
    @TenantIgnore
    public CommonResult<Boolean> callback(@Valid TaskInspectCallbackReq callbackReq) {

        TaskInspectRecordDO record = TaskInspectRecordDO.builder()
                .taskId(callbackReq.getContextId())
                .inspectType(callbackReq.getInspectType())
                .inspectResult(callbackReq.getResult())
                .inspectJson(callbackReq.getJson())
                .build();

        taskInspectRecordService.create(record);

        TaskDO task = taskService.getTask(callbackReq.getContextId());

        String[] sourceInspectTypes = task.getInspectType().split(",");

        String[] existInspectTypes = taskInspectRecordService.getInspectTypeByTaskId(task.getId());

        Arrays.sort(existInspectTypes);
        Arrays.sort(sourceInspectTypes);

        Boolean finish = Arrays.equals(existInspectTypes, sourceInspectTypes);

        if (finish) {
            task.setStatus(2);
            taskService.updateTask(task);
        }

        return success(true);
    }

    @PutMapping("/update")
    @Operation(summary = "更新审核任务")
    public CommonResult<Boolean> updateTask(@Valid @RequestBody TaskSaveReqVO updateReqVO) {
        taskService.updateTask(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除审核任务")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<Boolean> deleteTask(@RequestParam("id") Long id) {
        taskService.deleteTask(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除审核任务")
    public CommonResult<Boolean> deleteTaskList(@RequestParam("ids") List<Long> ids) {
        taskService.deleteTaskListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得审核任务")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<TaskRespVO> getTask(@RequestParam("id") Long id) {
        TaskDO task = taskService.getTask(id);
        return success(BeanUtils.toBean(task, TaskRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得审核任务分页")
    public CommonResult<PageResult<TaskRespVO>> getTaskPage(@Valid TaskPageReqVO pageReqVO) {
        PageResult<TaskDO> pageResult = taskService.getTaskPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TaskRespVO.class));
    }
}