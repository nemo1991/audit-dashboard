# OnlyOffice 异步文档转换服务集成方案

## 1. 功能概述

本功能调用 OnlyOffice Document Server 接口，将存储在 S3 中的文档（Word、Excel、PPT 等）转换为图片格式（PNG、JPG 等）。**支持同步和异步两种转换模式**：

- **同步模式**：适用于小文件（< 5MB），等待转换完成后返回结果
- **异步模式**：适用于大文件，立即返回任务 ID，客户端轮询查询状态

## 2. 架构设计

### 2.1 技术栈

- **后端框架**: Spring Boot 3.5.4 + Java 17
- **文档转换**: OnlyOffice Document Server（支持异步转换）
- **文件存储**: S3 兼容的对象存储（MinIO/阿里云 OSS/腾讯云 COS 等）
- **HTTP 客户端**: Spring RestTemplate
- **定时任务**: Spring @Scheduled

### 2.2 模块结构

```
audit-module-infra/
└── audit-module-infra-server/
    └── src/main/java/cn/com/tiarea/module/infra/
        ├── framework/onlyoffice/
        │   └── config/
        │       └── OnlyOfficeProperties.java    # OnlyOffice 配置类
        ├── dal/
        │   ├── dataobject/onlyoffice/
        │   │   └── OnlyOfficeTaskDO.java        # 转换任务实体
        │   └── mysql/onlyoffice/
        │       └── OnlyOfficeTaskMapper.java    # 任务 Mapper
        ├── enums/onlyoffice/
        │   └── OnlyOfficeTaskStatusEnum.java    # 任务状态枚举
        ├── job/onlyoffice/
        │   └── OnlyOfficeTaskCheckJob.java      # 定时检查任务
        ├── service/onlyoffice/
        │   ├── impl/
        │   │   └── OnlyOfficeServiceImpl.java   # 转换服务实现
        │   └── OnlyOfficeService.java           # 转换服务接口
        └── controller/admin/onlyoffice/
            ├── vo/
            │   ├── OnlyOfficeConvertReqVO.java  # 请求 VO
            │   ├── OnlyOfficeConvertRespVO.java # 同步响应 VO
            │   ├── OnlyOfficeCreateTaskRespVO.java # 异步任务创建响应 VO
            │   └── OnlyOfficeTaskRespVO.java    # 任务状态响应 VO
            └── OnlyOfficeController.java        # REST API Controller
```

## 3. 数据库设计

### 3.1 转换任务表

```sql
CREATE TABLE `infra_onlyoffice_task` (
    `id` bigint NOT NULL COMMENT '任务 ID',
    `task_no` varchar(64) NOT NULL COMMENT '任务编号（用于外部查询）',
    `source_url` varchar(512) NOT NULL COMMENT '源文件 URL',
    `source_file_name` varchar(256) DEFAULT NULL COMMENT '源文件名称',
    `source_file_size` bigint DEFAULT NULL COMMENT '源文件大小（字节）',
    `target_format` varchar(32) DEFAULT 'png' COMMENT '目标格式',
    `status` tinyint NOT NULL DEFAULT '0' COMMENT '转换状态（0-待处理 1-处理中 2-成功 3-失败 4-已过期）',
    `only_office_key` varchar(64) DEFAULT NULL COMMENT 'OnlyOffice 转换 Key',
    `result_urls` text COMMENT '转换结果 URL（JSON 格式）',
    `total_pages` int DEFAULT '0' COMMENT '总页数',
    `error_msg` varchar(1024) DEFAULT NULL COMMENT '错误消息',
    `retry_count` int DEFAULT '0' COMMENT '重试次数',
    `last_check_time` datetime DEFAULT NULL COMMENT '最后检查时间',
    `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
    `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_no` (`task_no`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OnlyOffice 文档转换任务表';
```

### 3.2 任务状态枚举

| 状态码 | 状态名称 | 描述 |
|--------|----------|------|
| 0 | PENDING | 待处理 |
| 1 | PROCESSING | 处理中 |
| 2 | SUCCESS | 转换成功 |
| 3 | FAILED | 转换失败 |
| 4 | EXPIRED | 已过期（结果已清理）|

## 4. API 接口

### 4.1 同步转换

#### 4.1.1 转换为图片

**接口**: `POST /infra/onlyoffice/convert`

**请求参数**:
```json
{
  "fileUrl": "http://s3.example.com/bucket/document.docx",
  "fileName": "document.docx",  // 可选，为空时从 URL 提取
  "format": "png"
}
```

**响应参数**:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "success": true,
    "imageUrls": [
      "http://onlyoffice.example.com/cache/doc_0.png",
      "http://onlyoffice.example.com/cache/doc_1.png"
    ],
    "totalPages": 2
  }
}
```

#### 4.1.2 转换为指定格式

**接口**: `POST /infra/onlyoffice/convert/format`

### 4.2 异步转换

#### 4.2.1 创建异步转换任务

**接口**: `POST /infra/onlyoffice/async/convert`

**请求参数**:
```json
{
  "fileUrl": "http://s3.example.com/bucket/large-document.docx",
  "fileName": "large-document.docx",
  "format": "png"
}
```

**响应参数**:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "taskNo": "1234567890",
    "status": 1,
    "statusDesc": "处理中",
    "progress": 0
  }
}
```

#### 4.2.2 查询任务状态

**接口**: `GET /infra/onlyoffice/async/task/{taskNo}`

**响应参数**:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "taskNo": "1234567890",
    "status": 2,
    "statusDesc": "转换成功",
    "progress": 100,
    "imageUrls": [
      "http://onlyoffice.example.com/cache/doc_0.png",
      "http://onlyoffice.example.com/cache/doc_1.png"
    ],
    "totalPages": 2,
    "createTime": "2025-01-01 12:00:00",
    "finishTime": "2025-01-01 12:05:00",
    "expireTime": "2025-01-02 12:00:00"
  }
}
```

#### 4.2.3 取消任务

**接口**: `POST /infra/onlyoffice/async/task/{taskNo}/cancel`

## 5. 工作流程

### 5.1 同步转换流程

```
┌──────────┐     ┌──────────┐     ┌──────────────┐     ┌──────┐
│  客户端  │     │ 应用服务  │     │ OnlyOffice   │     │ S3   │
└────┬─────┘     └────┬─────┘     └──────┬───────┘     └──┬───┘
     │                │                   │                │
     │ 1.同步转换请求  │                   │                │
     │───────────────>│                   │                │
     │                │                   │                │
     │                │ 2.请求转换 (async=false)           │
     │                │──────────────────>│                │
     │                │                   │                │
     │                │                   │ 3.下载文档     │
     │                │                   │───────────────>│
     │                │                   │<───────────────│
     │                │                   │                │
     │                │                   │ 4.转换         │
     │                │                   │                │
     │                │                   │ 5.上传结果     │
     │                │                   │───────────────>│
     │                │                   │<───────────────│
     │                │                   │                │
     │                │ 6.返回结果       │                │
     │                │<──────────────────│                │
     │                │                   │                │
     │ 7.返回结果     │                   │                │
     │<───────────────│                   │                │
     │                │                   │                │
```

### 5.2 异步转换流程

```
┌──────────┐     ┌──────────┐     ┌──────────────┐     ┌──────┐
│  客户端  │     │ 应用服务  │     │ OnlyOffice   │     │ S3   │
└────┬─────┘     └────┬─────┘     └──────┬───────┘     └──┬───┘
     │                │                   │                │
     │ 1.异步转换请求  │                   │                │
     │───────────────>│                   │                │
     │                │                   │                │
     │                │ 2.立即返回任务 ID │                │
     │<───────────────│                   │                │
     │                │                   │                │
     │                │ 3.异步转换 (async=true)            │
     │                │──────────────────>│                │
     │                │                   │                │
     │ 4.轮询状态     │                   │                │
     │───────────────>│                   │                │
     │                │                   │                │
     │                │ 5.查询转换状态    │                │
     │                │──────────────────>│                │
     │                │                   │                │
     │                │ 6.返回状态        │                │
     │                │<──────────────────│                │
     │                │                   │                │
     │ 7.返回状态     │                   │                │
     │<───────────────│                   │                │
     │                │                   │                │
     │      ... 继续轮询直到完成 ...       │                │
     │                │                   │                │
```

### 5.3 定时任务检查流程

```
┌────────────────────────────────────────────────┐
│          OnlyOfficeTaskCheckJob                │
│  (每 10 秒执行一次)                                │
└──────────────────┬─────────────────────────────┘
                   │
                   ▼
     ┌─────────────────────────┐
     │ 查询处理中的任务         │
     │ (status=PROCESSING)     │
     └───────────┬─────────────┘
                 │
                 ▼
     ┌─────────────────────────┐
     │ 遍历任务列表             │
     │ - 查询 OnlyOffice 状态    │
     │ - 更新本地任务状态       │
     │ - 失败任务增加重试计数   │
     └───────────┬─────────────┘
                 │
                 ▼
     ┌─────────────────────────┐
     │ 清理过期任务             │
     │ (每小时执行一次)         │
     └─────────────────────────┘
```

## 6. 配置文件

### 6.1 application.yml

```yaml
onlyoffice:
  # OnlyOffice Document Server 地址（必填）
  server-url: http://localhost:8080
  # OnlyOffice 密钥（可选，用于 JWT 签名验证）
  secret: your-secret-key
  # 转换超时时间（可选，默认 60000 毫秒）
  timeout: 60000
  # S3 存储配置（可选）
  storage-url: https://s3.example.com
  bucket: your-bucket-name
  access-key: your-access-key
  access-secret: your-access-secret

# 定时任务配置
spring:
  task:
    scheduling:
      enabled: true
```

### 6.2 环境变量

```bash
ONLYOFFICE_SERVER_URL=http://localhost:8080
ONLYOFFICE_SECRET=your-secret-key
ONLYOFFICE_TIMEOUT=60000
```

## 7. 定时任务配置

### 7.1 任务检查间隔

- **默认检查间隔**: 10 秒
- **最大重试次数**: 30 次（约 5 分钟）
- **任务过期时间**: 24 小时

### 7.2 定时任务

| 任务类 | 方法 | 执行频率 | 说明 |
|--------|------|----------|------|
| OnlyOfficeTaskCheckJob | checkTaskStatus | 每 10 秒 | 检查转换中任务状态 |
| OnlyOfficeTaskCheckJob | cleanupExpiredTasks | 每小时 | 清理过期转换结果 |

## 8. 支持的文档格式

### 8.1 输入格式

| 类型 | 格式 |
|------|------|
| Word | doc, docx, odt, ott, rtf, txt, html, htm, mht, pdf, djvu, xps |
| Excel | xls, xlsx, ods, ots, csv |
| PowerPoint | ppt, pptx, odp, otp |

### 8.2 输出图片格式

- **png**（推荐，支持透明背景）
- **jpg/jpeg**
- **bmp**
- **tiff**
- **gif**

## 9. 错误码

| 错误码 | 描述 |
|--------|------|
| 1-001-008-000 | OnlyOffice 文档转换失败 |
| 1-001-008-001 | OnlyOffice 服务器地址未配置 |

## 10. 使用示例

### 10.1 同步转换（小文件）

```javascript
// 前端上传小文件，等待转换完成
const response = await fetch('/admin-api/infra/onlyoffice/convert', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    fileUrl: 'http://s3.example.com/bucket/small.docx',
    format: 'png'
  })
});

const result = await response.json();
if (result.data.success) {
  // 显示转换后的图片
  result.data.imageUrls.forEach(url => {
    const img = document.createElement('img');
    img.src = url;
    document.body.appendChild(img);
  });
}
```

### 10.2 异步转换（大文件）

```javascript
// 前端上传大文件，使用异步转换
// 1. 创建转换任务
const createResponse = await fetch('/admin-api/infra/onlyoffice/async/convert', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    fileUrl: 'http://s3.example.com/bucket/large.pptx',
    format: 'png'
  })
});

const createResult = await createResponse.json();
const taskNo = createResult.data.taskNo;

// 2. 轮询查询任务状态
async function pollTaskStatus() {
  const statusResponse = await fetch(`/admin-api/infra/onlyoffice/async/task/${taskNo}`);
  const statusResult = await statusResponse.json();

  if (statusResult.data.status === 2) {
    // 转换成功
    statusResult.data.imageUrls.forEach(url => {
      const img = document.createElement('img');
      img.src = url;
      document.body.appendChild(img);
    });
  } else if (statusResult.data.status === 3) {
    // 转换失败
    console.error('转换失败:', statusResult.data.errorMessage);
  } else {
    // 继续轮询
    setTimeout(pollTaskStatus, 2000); // 每 2 秒轮询一次
  }
}

pollTaskStatus();
```

## 11. 注意事项

### 11.1 模式选择建议

| 场景 | 文件大小 | 推荐模式 |
|------|----------|----------|
| 简单文档预览 | < 1MB | 同步 |
| 普通文档 | 1-5MB | 同步 |
| 大文档/PPT | > 5MB | 异步 |
| 批量转换 | 不限 | 异步 |

### 11.2 网络要求

- OnlyOffice Document Server 必须能够访问 S3 存储中的文档 URL
- 如果 S3 是私有访问，需要配置预签名 URL 或将文档临时公开

### 11.3 性能优化

- 异步转换模式避免阻塞请求
- 定时任务批量检查，减少 API 调用次数
- 转换结果缓存 24 小时，避免重复转换

### 11.4 安全建议

- 生产环境务必启用 JWT 验证
- S3 私有桶需使用预签名 URL
- 限制 OnlyOffice 可访问的域名白名单

## 12. 扩展计划

1. **WebSocket 通知**: 转换完成后主动推送通知
2. **进度回调**: 实时报告转换进度
3. **批量转换**: 支持批量文档转换
4. **结果持久化**: 转换结果永久保存选项
5. **水印功能**: 转换时添加水印

## 13. 参考文档

- [OnlyOffice Document Server](https://api.onlyoffice.com/documentserver)
- [OnlyOffice Conversion API](https://api.onlyoffice.com/documentserver/convertservice)
- [OnlyOffice JWT 认证](https://api.onlyoffice.com/documentserver/jwt)
