# OnlyOffice 文档转换服务集成方案

## 1. 功能概述

本功能调用 OnlyOffice Document Server 接口，将存储在 S3 中的文档（Word、Excel、PPT 等）转换为图片格式（PNG、JPG 等），便于在审计系统中预览和展示文档内容。

## 2. 架构设计

### 2.1 技术栈

- **后端框架**: Spring Boot 3.5.4 + Java 17
- **文档转换**: OnlyOffice Document Server
- **文件存储**: S3 兼容的对象存储（MinIO/阿里云 OSS/腾讯云 COS 等）
- **HTTP 客户端**: Spring RestTemplate

### 2.2 模块结构

```
audit-module-infra/
└── audit-module-infra-server/
    └── src/main/java/cn/com/tiarea/module/infra/
        ├── framework/onlyoffice/
        │   ├── config/
        │   │   └── OnlyOfficeProperties.java    # OnlyOffice 配置类
        │   └── package-info.java
        ├── service/onlyoffice/
        │   ├── impl/
        │   │   └── OnlyOfficeServiceImpl.java   # 转换服务实现
        │   ├── OnlyOfficeService.java           # 转换服务接口
        │   └── package-info.java
        └── controller/admin/onlyoffice/
            ├── vo/
            │   ├── OnlyOfficeConvertReqVO.java  # 请求 VO
            │   └── OnlyOfficeConvertRespVO.java # 响应 VO
            └── OnlyOfficeController.java        # REST API Controller
```

## 3. 核心代码

### 3.1 配置类（OnlyOfficeProperties.java）

```java
package cn.com.tiarea.module.infra.framework.onlyoffice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "onlyoffice")
public class OnlyOfficeProperties {
    /**
     * OnlyOffice Document Server 地址
     * 例如：http://localhost:8080
     */
    private String serverUrl;

    /**
     * OnlyOffice 密钥（用于 JWT 签名验证）
     */
    private String secret;

    /**
     * 转换超时时间（毫秒）
     */
    private Long timeout = 60000L;

    /**
     * S3 存储配置（用于 OnlyOffice 访问源文档）
     */
    private String storageUrl;
    private String bucket;
    private String accessKey;
    private String accessSecret;
}
```

### 3.2 服务接口（OnlyOfficeService.java）

```java
public interface OnlyOfficeService {
    /**
     * 将文档转换为图片
     * @param fileUrl  文件访问地址（S3 路径或 URL）
     * @param fileName 文件名称
     * @return 转换结果
     */
    ConvertResult convertToImage(String fileUrl, String fileName);

    /**
     * 将文档转换为指定格式
     * @param fileUrl   文件访问地址
     * @param fileName  文件名称
     * @param format    目标格式（png, jpg, jpeg 等）
     * @return 转换结果
     */
    ConvertResult convert(String fileUrl, String fileName, String format);

    @Data
    class ConvertResult {
        private boolean success;
        private String errorMessage;
        private List<String> imageUrls;      // 转换后的图片 URL 列表
        private List<byte[]> imageContents;  // 转换后的图片数据列表
        private Integer totalPages;          // 总页数
    }
}
```

### 3.3 Controller（OnlyOfficeController.java）

```java
@RestController
@RequestMapping("/infra/onlyoffice")
@Tag(name = "管理后台 - OnlyOffice 文档转换")
public class OnlyOfficeController {

    @Resource
    private OnlyOfficeService onlyOfficeService;

    @PostMapping("/convert")
    @Operation(summary = "将文档转换为图片")
    public CommonResult<OnlyOfficeConvertRespVO> convertToImage(
            @RequestBody OnlyOfficeConvertReqVO convertReqVO) {
        // ...
    }

    @PostMapping("/convert/format")
    @Operation(summary = "将文档转换为指定格式")
    public CommonResult<OnlyOfficeConvertRespVO> convert(
            @RequestBody OnlyOfficeConvertReqVO convertReqVO) {
        // ...
    }
}
```

## 4. API 接口

### 4.1 转换为图片

**接口**: `POST /infra/onlyoffice/convert`

**请求参数**:
```json
{
  "fileUrl": "http://s3.example.com/bucket/document.docx",
  "fileName": "document.docx",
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

### 4.2 转换为指定格式

**接口**: `POST /infra/onlyoffice/convert/format`

支持转换为任意 OnlyOffice 支持的格式。

## 5. 配置文件

### 5.1 application.yml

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
```

### 5.2 环境变量

```bash
ONLYOFFICE_SERVER_URL=http://localhost:8080
ONLYOFFICE_SECRET=your-secret-key
ONLYOFFICE_TIMEOUT=60000
```

## 6. OnlyOffice Document Server 部署

### 6.1 Docker 部署

```bash
# 基本部署
docker run -i -t -d -p 8080:80 onlyoffice/documentserver

# 生产环境（推荐配置 JWT）
docker run -i -t -d -p 8080:80 \
  -e JWT_ENABLED=true \
  -e JWT_SECRET=your-secret-key \
  onlyoffice/documentserver
```

### 6.2 配置 JWT 密钥

```bash
# 查看当前 JWT 状态
docker exec -it <container_id> sudo documentserver-jwt-status.sh

# 启用 JWT 并设置密钥
docker exec -it <container_id> sudo documentserver-jwt-status.sh -s true -secret your-secret-key

# 重启服务
docker exec -it <container_id> supervisorctl restart all
```

## 7. 支持的文档格式

### 7.1 输入格式

| 类型 | 格式 |
|------|------|
| Word | doc, docx, odt, ott, rtf, txt, html, htm, mht, pdf, djvu, xps |
| Excel | xls, xlsx, ods, ots, csv |
| PowerPoint | ppt, pptx, odp, otp |

### 7.2 输出图片格式

- **png**（推荐，支持透明背景）
- **jpg/jpeg**
- **bmp**
- **tiff**
- **gif**

## 8. 工作流程

```
┌─────────────┐     ┌─────────────┐     ┌─────────────────┐     ┌─────────────┐
│   客户端    │────▶│  应用服务   │────▶│ OnlyOffice      │────▶│    S3       │
│             │◀────│             │◀────│ Document Server │◀────│  对象存储   │
└─────────────┘     └─────────────┘     └─────────────────┘     └─────────────┘
     │                   │                      │                      │
     │ 1.请求转换文档     │                      │                      │
     │                   │ 2.获取 S3 文档 URL      │                      │
     │                   │───────────────────────▶│                      │
     │                   │                      │ 3.下载文档            │
     │                   │                      │───────────────────────▶│
     │                   │                      │◀───────────────────────│
     │                   │ 4.返回转换结果        │ 4.转换为图片           │
     │◀──────────────────│                      │───────────────────────▶│
     │ 5.返回图片 URL 列表 │                      │ 5.上传转换结果         │
     │                   │                      │◀───────────────────────│
```

## 9. 错误码

| 错误码 | 描述 |
|--------|------|
| 1-001-008-000 | OnlyOffice 文档转换失败 |
| 1-001-008-001 | OnlyOffice 服务器地址未配置 |

## 10. 注意事项

### 10.1 网络要求

- OnlyOffice Document Server 必须能够访问 S3 存储中的文档 URL
- 如果 S3 是私有访问，需要配置预签名 URL 或将文档临时公开

### 10.2 性能优化

- 大文档转换时间较长，建议异步处理
- 可配置 Redis 缓存转换结果
- 限制单文件最大大小（建议 50MB）

### 10.3 安全建议

- 生产环境务必启用 JWT 验证
- S3 私有桶需使用预签名 URL
- 限制 OnlyOffice 可访问的域名白名单

## 11. 扩展计划

1. **异步转换**: 对于大文档，支持异步转换 + 回调通知
2. **结果缓存**: 使用 Redis 缓存转换结果，避免重复转换
3. **批量转换**: 支持批量文档转换
4. **格式扩展**: 支持转换为 PDF 等其他格式
5. **水印功能**: 转换时添加水印

## 12. 参考文档

- [OnlyOffice Document Server](https://api.onlyoffice.com/documentserver)
- [OnlyOffice Conversion API](https://api.onlyoffice.com/documentserver/convertservice)
- [OnlyOffice JWT 认证](https://api.onlyoffice.com/documentserver/jwt)
