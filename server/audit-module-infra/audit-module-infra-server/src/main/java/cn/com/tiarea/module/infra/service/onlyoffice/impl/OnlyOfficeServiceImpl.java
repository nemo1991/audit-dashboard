package cn.com.tiarea.module.infra.service.onlyoffice.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.com.tiarea.framework.common.util.json.JSONUtils;
import cn.com.tiarea.module.infra.dal.dataobject.onlyoffice.OnlyOfficeTaskDO;
import cn.com.tiarea.module.infra.dal.mysql.onlyoffice.OnlyOfficeTaskMapper;
import cn.com.tiarea.module.infra.enums.onlyoffice.OnlyOfficeTaskStatusEnum;
import cn.com.tiarea.module.infra.framework.onlyoffice.config.OnlyOfficeProperties;
import cn.com.tiarea.module.infra.service.onlyoffice.OnlyOfficeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * OnlyOffice 文档转换服务实现类
 *
 * @author tiarea
 */
@Service
@Slf4j
public class OnlyOfficeServiceImpl implements OnlyOfficeService {

    @Resource
    private OnlyOfficeProperties onlyOfficeProperties;

    @Resource
    private OnlyOfficeTaskMapper onlyOfficeTaskMapper;

    private final RestTemplate restTemplate;
    private final Snowflake snowflake;

    /**
     * 异步转换检查间隔（秒）
     */
    private static final int DEFAULT_CHECK_INTERVAL = 10;

    /**
     * 最大重试次数
     */
    private static final int MAX_RETRY_COUNT = 30;

    /**
     * 任务过期时间（小时）
     */
    private static final int TASK_EXPIRE_HOURS = 24;

    public OnlyOfficeServiceImpl() {
        // 配置 RestTemplate 超时
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(60000);
        factory.setReadTimeout(60000);
        this.restTemplate = new RestTemplate(factory);
        this.snowflake = new Snowflake(1, 1);
    }

    @Override
    public ConvertResult convertToImage(String fileUrl, String fileName) {
        // 如果文件名为空，从 URL 提取
        if (StrUtil.isEmpty(fileName)) {
            fileName = extractFileNameFromUrl(fileUrl);
        }
        return convert(fileUrl, fileName, "png");
    }

    @Override
    public ConvertResult convert(String fileUrl, String fileName, String format) {
        // 如果文件名为空，从 URL 提取
        if (StrUtil.isEmpty(fileName)) {
            fileName = extractFileNameFromUrl(fileUrl);
        }

        ConvertResult result = new ConvertResult();

        try {
            // 1. 验证配置
            String onlyOfficeUrl = onlyOfficeProperties.getServerUrl();
            if (StrUtil.isEmpty(onlyOfficeUrl)) {
                log.error("[OnlyOffice] 服务器地址未配置");
                result.setSuccess(false);
                result.setErrorMessage("OnlyOffice 服务器地址未配置");
                return result;
            }

            // 2. 构建请求体（使用 async=false 同步模式）
            JSONObject requestBody = buildConvertRequest(fileUrl, fileName, format, false);

            // 3. 发送转换请求
            String convertUrl = onlyOfficeUrl.replaceAll("/*$", "") + "/ConvertService.ashx";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

            log.info("[OnlyOffice] 发送同步转换请求：{}, 文件：{}", convertUrl, fileName);
            ResponseEntity<String> response = restTemplate.postForEntity(convertUrl, entity, String.class);

            // 4. 解析响应
            result = parseConvertResponse(response.getBody(), onlyOfficeUrl);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage("OnlyOffice 转换异常：" + e.getMessage());
            log.error("[OnlyOffice] 转换异常，文件：{}", fileName, e);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AsyncConvertTask createAsyncConvertTask(String fileUrl, String fileName) {
        // 如果文件名为空，从 URL 提取
        if (StrUtil.isEmpty(fileName)) {
            fileName = extractFileNameFromUrl(fileUrl);
        }
        return createAsyncConvertTask(fileUrl, fileName, "png");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AsyncConvertTask createAsyncConvertTask(String fileUrl, String fileName, String format) {
        // 如果文件名为空，从 URL 提取
        if (StrUtil.isEmpty(fileName)) {
            fileName = extractFileNameFromUrl(fileUrl);
        }

        String onlyOfficeUrl = onlyOfficeProperties.getServerUrl();
        if (StrUtil.isEmpty(onlyOfficeUrl)) {
            throw new IllegalStateException("OnlyOffice 服务器地址未配置");
        }

        // 1. 生成任务编号
        String taskNo = String.valueOf(snowflake.nextId());

        // 2. 构建转换请求（使用 async=true 异步模式）
        JSONObject requestBody = buildConvertRequest(fileUrl, fileName, format, true);
        String fileKey = requestBody.getStr("key");

        // 3. 发送异步转换请求
        String convertUrl = onlyOfficeUrl.replaceAll("/*$", "") + "/ConvertService.ashx";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

        log.info("[OnlyOffice] 发送异步转换请求：{}, 任务：{}, 文件：{}", convertUrl, taskNo, fileName);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(convertUrl, entity, String.class);
            JSONObject jsonResponse = JSONUtil.parseObj(response.getBody());
            int error = jsonResponse.getInt("error", -1);

            if (error != 0 && error != 2) { // 2 表示异步处理中
                // 转换失败
                OnlyOfficeTaskDO task = OnlyOfficeTaskDO.builder()
                        .id(snowflake.nextId())
                        .taskNo(taskNo)
                        .sourceUrl(fileUrl)
                        .sourceFileName(fileName)
                        .targetFormat(format)
                        .status(OnlyOfficeTaskStatusEnum.FAILED.getCode())
                        .errorMsg("OnlyOffice 转换失败，错误码：" + error)
                        .retryCount(MAX_RETRY_COUNT) // 达到最大重试次数，不再重试
                        .build();
                onlyOfficeTaskMapper.insert(task);

                log.error("[OnlyOffice] 异步转换失败，任务：{}, 错误：{}", taskNo, error);
            } else {
                // 转换进行中
                LocalDateTime expireTime = LocalDateTime.now().plusHours(TASK_EXPIRE_HOURS);
                OnlyOfficeTaskDO task = OnlyOfficeTaskDO.builder()
                        .id(snowflake.nextId())
                        .taskNo(taskNo)
                        .sourceUrl(fileUrl)
                        .sourceFileName(fileName)
                        .targetFormat(format)
                        .status(OnlyOfficeTaskStatusEnum.PROCESSING.getCode())
                        .onlyOfficeKey(fileKey)
                        .retryCount(0)
                        .expireTime(expireTime)
                        .build();
                onlyOfficeTaskMapper.insert(task);

                log.info("[OnlyOffice] 异步转换任务已创建：{}, 文件：{}", taskNo, fileName);
            }
        } catch (Exception e) {
            log.error("[OnlyOffice] 创建异步任务失败，任务：{}", taskNo, e);
            throw new IllegalStateException("创建异步转换任务失败：" + e.getMessage());
        }

        // 返回任务信息
        AsyncConvertTask taskVO = new AsyncConvertTask();
        taskVO.setTaskNo(taskNo);
        taskVO.setStatus(OnlyOfficeTaskStatusEnum.PROCESSING.getCode());
        taskVO.setStatusDesc(OnlyOfficeTaskStatusEnum.PROCESSING.getDesc());
        taskVO.setProgress(0);
        return taskVO;
    }

    @Override
    public AsyncConvertTask getTaskStatus(String taskNo) {
        OnlyOfficeTaskDO task = onlyOfficeTaskMapper.selectByTaskNo(taskNo);
        if (task == null) {
            throw new IllegalArgumentException("任务不存在：" + taskNo);
        }

        AsyncConvertTask taskVO = new AsyncConvertTask();
        taskVO.setTaskNo(task.getTaskNo());
        taskVO.setStatus(task.getStatus());
        taskVO.setStatusDesc(OnlyOfficeTaskStatusEnum.valueOf(task.getStatus()).getDesc());
        taskVO.setCreateTime(LocalDateTimeUtil.format(task.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));

        // 计算进度
        if (OnlyOfficeTaskStatusEnum.PROCESSING.getCode().equals(task.getStatus())) {
            // 处理中，根据重试次数估算进度
            int progress = Math.min((task.getRetryCount() * 100 / MAX_RETRY_COUNT), 90);
            taskVO.setProgress(progress);
        } else {
            taskVO.setProgress(100);
        }

        if (OnlyOfficeTaskStatusEnum.SUCCESS.getCode().equals(task.getStatus())) {
            // 转换成功，解析结果
            if (StrUtil.isNotEmpty(task.getResultUrls())) {
                List<String> urls = JSONUtil.parseArray(task.getResultUrls()).toList(String.class);
                taskVO.setImageUrls(urls);
            }
            taskVO.setTotalPages(task.getTotalPages());
            if (task.getFinishTime() != null) {
                taskVO.setFinishTime(LocalDateTimeUtil.format(task.getFinishTime(), "yyyy-MM-dd HH:mm:ss"));
            }
        } else if (OnlyOfficeTaskStatusEnum.FAILED.getCode().equals(task.getStatus())) {
            taskVO.setErrorMessage(task.getErrorMsg());
        } else if (OnlyOfficeTaskStatusEnum.EXPIRED.getCode().equals(task.getStatus())) {
            taskVO.setErrorMessage("转换结果已过期");
        }

        if (task.getExpireTime() != null) {
            taskVO.setExpireTime(LocalDateTimeUtil.format(task.getExpireTime(), "yyyy-MM-dd HH:mm:ss"));
        }

        return taskVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelTask(String taskNo) {
        OnlyOfficeTaskDO task = onlyOfficeTaskMapper.selectByTaskNo(taskNo);
        if (task == null) {
            throw new IllegalArgumentException("任务不存在：" + taskNo);
        }

        if (task.getStatus().equals(OnlyOfficeTaskStatusEnum.SUCCESS.getCode()) ||
            task.getStatus().equals(OnlyOfficeTaskStatusEnum.FAILED.getCode()) ||
            task.getStatus().equals(OnlyOfficeTaskStatusEnum.EXPIRED.getCode())) {
            // 已经是终态，无法取消
            return false;
        }

        // 更新为失败状态
        task.setStatus(OnlyOfficeTaskStatusEnum.FAILED.getCode());
        task.setErrorMsg("用户取消任务");
        task.setFinishTime(LocalDateTime.now());
        onlyOfficeTaskMapper.updateById(task);

        log.info("[OnlyOffice] 任务已取消：{}", taskNo);
        return true;
    }

    @Override
    @Async
    public void checkAndUpdateTaskStatus() {
        log.info("[OnlyOffice] 开始检查异步转换任务状态");

        int checkInterval = DEFAULT_CHECK_INTERVAL;
        int maxRetry = MAX_RETRY_COUNT;

        // 查询待检查的任务
        List<OnlyOfficeTaskDO> pendingTasks = onlyOfficeTaskMapper.selectPendingTasks(checkInterval, maxRetry);
        log.info("[OnlyOffice] 待检查任务数：{}", pendingTasks.size());

        for (OnlyOfficeTaskDO task : pendingTasks) {
            try {
                checkSingleTaskStatus(task);
            } catch (Exception e) {
                log.error("[OnlyOffice] 检查任务状态失败，任务：{}", task.getTaskNo(), e);
            }
        }
    }

    /**
     * 检查单个任务状态
     */
    private void checkSingleTaskStatus(OnlyOfficeTaskDO task) {
        String onlyOfficeUrl = onlyOfficeProperties.getServerUrl();
        if (StrUtil.isEmpty(onlyOfficeUrl)) {
            return;
        }

        // 构建状态查询请求
        JSONObject statusRequest = new JSONObject();
        statusRequest.set("type", 1); // 1 = 获取转换状态
        statusRequest.set("key", task.getOnlyOfficeKey());

        String statusUrl = onlyOfficeUrl.replaceAll("/*$", "") + "/ConvertService.ashx";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 如果有 JWT 密钥，添加签名
        String secret = onlyOfficeProperties.getSecret();
        if (StrUtil.isNotEmpty(secret)) {
            statusRequest.set("token", generateJwtToken(statusRequest, secret));
        }

        HttpEntity<String> entity = new HttpEntity<>(statusRequest.toString(), headers);

        try {
            log.info("[OnlyOffice] 查询任务状态：{}, key: {}", task.getTaskNo(), task.getOnlyOfficeKey());
            ResponseEntity<String> response = restTemplate.postForEntity(statusUrl, entity, String.class);
            JSONObject jsonResponse = JSONUtil.parseObj(response.getBody());

            int error = jsonResponse.getInt("error", -1);
            if (error == 0) {
                // 转换成功
                ConvertResult result = parseConvertResponse(jsonResponse.toString(), onlyOfficeUrl);

                if (result.isSuccess()) {
                    // 更新任务状态为成功
                    OnlyOfficeTaskDO updateTask = new OnlyOfficeTaskDO();
                    updateTask.setId(task.getId());
                    updateTask.setStatus(OnlyOfficeTaskStatusEnum.SUCCESS.getCode());
                    updateTask.setResultUrls(JSONUtil.toJsonStr(result.getImageUrls()));
                    updateTask.setTotalPages(result.getTotalPages());
                    updateTask.setFinishTime(LocalDateTime.now());
                    updateTask.setLastCheckTime(LocalDateTime.now());
                    onlyOfficeTaskMapper.updateById(updateTask);

                    log.info("[OnlyOffice] 任务转换成功：{}, 页数：{}", task.getTaskNo(), result.getTotalPages());
                } else {
                    // 转换失败
                    handleTaskFailure(task, result.getErrorMessage());
                }
            } else if (error == 2) {
                // 仍在处理中，增加重试计数
                incrementRetryCount(task);
            } else {
                // 其他错误
                handleTaskFailure(task, "OnlyOffice 返回错误：" + error);
            }
        } catch (Exception e) {
            log.error("[OnlyOffice] 查询任务状态异常：{}", task.getTaskNo(), e);
            incrementRetryCount(task);
        }
    }

    /**
     * 处理任务失败
     */
    @Transactional(rollbackFor = Exception.class)
    protected void handleTaskFailure(OnlyOfficeTaskDO task, String errorMsg) {
        OnlyOfficeTaskDO updateTask = new OnlyOfficeTaskDO();
        updateTask.setId(task.getId());
        updateTask.setStatus(OnlyOfficeTaskStatusEnum.FAILED.getCode());
        updateTask.setErrorMsg(errorMsg);
        updateTask.setFinishTime(LocalDateTime.now());
        updateTask.setLastCheckTime(LocalDateTime.now());
        onlyOfficeTaskMapper.updateById(updateTask);

        log.error("[OnlyOffice] 任务转换失败：{}, 错误：{}", task.getTaskNo(), errorMsg);
    }

    /**
     * 增加重试计数
     */
    @Transactional(rollbackFor = Exception.class)
    protected void incrementRetryCount(OnlyOfficeTaskDO task) {
        OnlyOfficeTaskDO updateTask = new OnlyOfficeTaskDO();
        updateTask.setId(task.getId());
        updateTask.setRetryCount(task.getRetryCount() + 1);
        updateTask.setLastCheckTime(LocalDateTime.now());

        // 如果超过最大重试次数，标记为失败
        if (task.getRetryCount() + 1 >= MAX_RETRY_COUNT) {
            updateTask.setStatus(OnlyOfficeTaskStatusEnum.FAILED.getCode());
            updateTask.setErrorMsg("超过最大重试次数");
            updateTask.setFinishTime(LocalDateTime.now());
        }

        onlyOfficeTaskMapper.updateById(updateTask);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cleanupExpiredTasks() {
        LocalDateTime now = LocalDateTime.now();
        List<OnlyOfficeTaskDO> expiredTasks = onlyOfficeTaskMapper.selectExpiredTasks(now);

        for (OnlyOfficeTaskDO task : expiredTasks) {
            OnlyOfficeTaskDO updateTask = new OnlyOfficeTaskDO();
            updateTask.setId(task.getId());
            updateTask.setStatus(OnlyOfficeTaskStatusEnum.EXPIRED.getCode());
            onlyOfficeTaskMapper.updateById(updateTask);
        }

        if (!expiredTasks.isEmpty()) {
            log.info("[OnlyOffice] 清理过期任务数：{}", expiredTasks.size());
        }
    }

    /**
     * 解析转换响应
     */
    private ConvertResult parseConvertResponse(String responseBody, String onlyOfficeUrl) {
        ConvertResult result = new ConvertResult();

        try {
            JSONObject jsonResponse = JSONUtil.parseObj(responseBody);
            int error = jsonResponse.getInt("error", -1);

            if (error != 0) {
                result.setSuccess(false);
                result.setErrorMessage("OnlyOffice 转换失败，错误码：" + error);
                return result;
            }

            // 获取转换结果
            JSONArray resultArray = jsonResponse.getJSONArray("result");
            if (resultArray == null || resultArray.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("OnlyOffice 转换结果为空");
                return result;
            }

            List<String> resultFiles = resultArray.toList(String.class);
            int totalPages = resultFiles.size();

            // 构建图片 URL 列表
            List<String> imageUrls = new ArrayList<>();
            for (String file : resultFiles) {
                String fullUrl = onlyOfficeUrl.replaceAll("/*$", "") + "/web-apps/apps/api/documents/cache." + file;
                imageUrls.add(fullUrl);
            }

            result.setSuccess(true);
            result.setImageUrls(imageUrls);
            result.setTotalPages(totalPages);

            log.info("[OnlyOffice] 转换成功，共 {} 页", totalPages);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage("解析响应失败：" + e.getMessage());
            log.error("[OnlyOffice] 解析响应失败", e);
        }

        return result;
    }

    /**
     * 构建 OnlyOffice 转换请求体
     */
    private JSONObject buildConvertRequest(String fileUrl, String fileName, String format, boolean async) {
        JSONObject payload = new JSONObject();

        payload.set("async", async ? "true" : "false");
        payload.set("embedded", "false");
        payload.set("url", fileUrl);
        payload.set("outputtype", format);
        payload.set("filetype", getFileType(fileName));
        payload.set("key", generateFileKey(fileName));
        payload.set("title", fileName);

        // 如果有 JWT 密钥，添加签名
        String secret = onlyOfficeProperties.getSecret();
        if (StrUtil.isNotEmpty(secret)) {
            payload.set("token", generateJwtToken(payload, secret));
        }

        return payload;
    }

    /**
     * 获取文件类型（用于 OnlyOffice）
     */
    private String getFileType(String fileName) {
        String ext = StrUtil.subAfter(fileName, ".", true).toLowerCase();

        // 特殊映射
        if ("doc".equals(ext)) {
            return "docx";
        } else if ("xls".equals(ext)) {
            return "xlsx";
        } else if ("ppt".equals(ext)) {
            return "pptx";
        }

        return ext;
    }

    /**
     * 生成文件 Key（用于 OnlyOffice 缓存识别）
     */
    private String generateFileKey(String fileName) {
        // 使用时间戳 + 文件名的 hash 作为唯一标识
        return SecureUtil.md5(fileName + System.currentTimeMillis());
    }

    /**
     * 从 URL 提取文件名
     */
    private String extractFileNameFromUrl(String fileUrl) {
        if (StrUtil.isEmpty(fileUrl)) {
            return "unknown";
        }
        // 移除查询参数
        String urlWithoutQuery = fileUrl.split("\\?")[0];
        // 获取最后一个斜杠后的内容
        String fileName = urlWithoutQuery.substring(urlWithoutQuery.lastIndexOf('/') + 1);
        return StrUtil.isEmpty(fileName) ? "unknown" : fileName;
    }

    /**
     * 生成 JWT Token（符合 OnlyOffice 规范）
     */
    private String generateJwtToken(JSONObject payload, String secret) {
        // 构建 JWT Header
        JSONObject header = new JSONObject();
        header.set("alg", "HS256");
        header.set("typ", "JWT");

        // Base64Url 编码（不使用 padding）
        String headerBase64 = Base64.encodeUrlSafe(header.toString()).replace("=", "");
        String payloadBase64 = Base64.encodeUrlSafe(payload.toString()).replace("=", "");

        // 生成签名
        String data = headerBase64 + "." + payloadBase64;
        String signature = Base64.encodeUrlSafe(SecureUtil.hmacSha256(secret).digest(data)).replace("=", "");

        return data + "." + signature;
    }

}
