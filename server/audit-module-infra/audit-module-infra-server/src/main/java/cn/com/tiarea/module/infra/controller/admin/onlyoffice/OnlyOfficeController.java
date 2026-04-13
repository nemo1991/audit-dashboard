package cn.com.tiarea.module.infra.controller.admin.onlyoffice;

import cn.com.tiarea.framework.common.pojo.CommonResult;
import cn.com.tiarea.module.infra.controller.admin.onlyoffice.vo.*;
import cn.com.tiarea.module.infra.service.onlyoffice.OnlyOfficeService;
import cn.com.tiarea.module.infra.service.onlyoffice.OnlyOfficeService.AsyncConvertTask;
import cn.com.tiarea.module.infra.service.onlyoffice.OnlyOfficeService.ConvertResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.com.tiarea.framework.common.pojo.CommonResult.success;

/**
 * OnlyOffice 文档转换 Controller
 *
 * @author tiarea
 */
@RestController
@RequestMapping("/infra/onlyoffice")
@Validated
@Tag(name = "管理后台 - OnlyOffice 文档转换")
@Slf4j
public class OnlyOfficeController {

    @Resource
    private OnlyOfficeService onlyOfficeService;

    @PostMapping("/convert")
    @Operation(summary = "同步转换文档为图片", description = "适用于小文件，等待转换完成")
    public CommonResult<OnlyOfficeConvertRespVO> convertToImage(@RequestBody OnlyOfficeConvertReqVO convertReqVO) {
        ConvertResult result = onlyOfficeService.convertToImage(
                convertReqVO.getFileUrl(),
                convertReqVO.getFileName());

        OnlyOfficeConvertRespVO respVO = new OnlyOfficeConvertRespVO();
        respVO.setSuccess(result.isSuccess());
        respVO.setErrorMessage(result.getErrorMessage());
        respVO.setImageUrls(result.getImageUrls());
        respVO.setTotalPages(result.getTotalPages());

        return success(respVO);
    }

    @PostMapping("/convert/format")
    @Operation(summary = "同步转换文档为指定格式", description = "适用于小文件，等待转换完成")
    public CommonResult<OnlyOfficeConvertRespVO> convert(@RequestBody OnlyOfficeConvertReqVO convertReqVO) {
        ConvertResult result = onlyOfficeService.convert(
                convertReqVO.getFileUrl(),
                convertReqVO.getFileName(),
                convertReqVO.getFormat());

        OnlyOfficeConvertRespVO respVO = new OnlyOfficeConvertRespVO();
        respVO.setSuccess(result.isSuccess());
        respVO.setErrorMessage(result.getErrorMessage());
        respVO.setImageUrls(result.getImageUrls());
        respVO.setTotalPages(result.getTotalPages());

        return success(respVO);
    }

    @PostMapping("/async/convert")
    @Operation(summary = "异步转换文档为图片", description = "适用于大文件，立即返回任务 ID，后续轮询查询状态")
    public CommonResult<OnlyOfficeCreateTaskRespVO> createAsyncConvertTask(@RequestBody OnlyOfficeConvertReqVO convertReqVO) {
        AsyncConvertTask task = onlyOfficeService.createAsyncConvertTask(
                convertReqVO.getFileUrl(),
                convertReqVO.getFileName());

        OnlyOfficeCreateTaskRespVO respVO = new OnlyOfficeCreateTaskRespVO();
        respVO.setTaskNo(task.getTaskNo());
        respVO.setStatus(task.getStatus());
        respVO.setStatusDesc(task.getStatusDesc());
        respVO.setProgress(task.getProgress());

        return success(respVO);
    }

    @PostMapping("/async/convert/format")
    @Operation(summary = "异步转换文档为指定格式", description = "适用于大文件，立即返回任务 ID，后续轮询查询状态")
    public CommonResult<OnlyOfficeCreateTaskRespVO> createAsyncConvertTask(@RequestBody OnlyOfficeConvertReqVO convertReqVO,
                                                                            @RequestParam(value = "format", defaultValue = "png") String format) {
        AsyncConvertTask task = onlyOfficeService.createAsyncConvertTask(
                convertReqVO.getFileUrl(),
                convertReqVO.getFileName(),
                format);

        OnlyOfficeCreateTaskRespVO respVO = new OnlyOfficeCreateTaskRespVO();
        respVO.setTaskNo(task.getTaskNo());
        respVO.setStatus(task.getStatus());
        respVO.setStatusDesc(task.getStatusDesc());
        respVO.setProgress(task.getProgress());

        return success(respVO);
    }

    @GetMapping("/async/task/{taskNo}")
    @Operation(summary = "查询异步转换任务状态", description = "轮询查询任务状态，直到状态为成功或失败")
    @Parameter(name = "taskNo", description = "任务编号", required = true, example = "1234567890")
    public CommonResult<OnlyOfficeTaskRespVO> getTaskStatus(@PathVariable("taskNo") String taskNo) {
        AsyncConvertTask task = onlyOfficeService.getTaskStatus(taskNo);

        OnlyOfficeTaskRespVO respVO = new OnlyOfficeTaskRespVO();
        respVO.setTaskNo(task.getTaskNo());
        respVO.setStatus(task.getStatus());
        respVO.setStatusDesc(task.getStatusDesc());
        respVO.setProgress(task.getProgress());
        respVO.setErrorMessage(task.getErrorMessage());
        respVO.setImageUrls(task.getImageUrls());
        respVO.setTotalPages(task.getTotalPages());
        respVO.setCreateTime(task.getCreateTime());
        respVO.setFinishTime(task.getFinishTime());
        respVO.setExpireTime(task.getExpireTime());

        return success(respVO);
    }

    @PostMapping("/async/task/{taskNo}/cancel")
    @Operation(summary = "取消异步转换任务", description = "仅支持处理中的任务")
    @Parameter(name = "taskNo", description = "任务编号", required = true, example = "1234567890")
    public CommonResult<Boolean> cancelTask(@PathVariable("taskNo") String taskNo) {
        boolean result = onlyOfficeService.cancelTask(taskNo);
        return success(result);
    }

}
