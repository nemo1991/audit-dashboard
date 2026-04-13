# OnlyOffice 配置说明

## 配置项

```yaml
onlyoffice:
  # OnlyOffice Document Server 地址 (必填)
  # 例如：http://localhost:8080 或 https://onlyoffice.example.com
  server-url: http://localhost:8080

  # OnlyOffice 密钥 (可选，用于 JWT 签名验证)
  # 如果 OnlyOffice 服务器配置了 JWT 验证，则必须填写
  secret: your-secret-key

  # 转换超时时间 (可选，默认 60000 毫秒)
  timeout: 60000

  # S3 存储配置 (可选，用于 OnlyOffice 访问源文档)
  # 如果文档存储在 S3 兼容的对象存储中，需要配置以下信息
  storage-url: https://s3.example.com
  bucket: your-bucket-name
  access-key: your-access-key
  access-secret: your-access-secret
```

## 使用方式

### 1. 调用 API 转换文档为图片

```bash
POST /infra/onlyoffice/convert
Content-Type: application/json

{
  "fileUrl": "http://s3.example.com/bucket/document.docx",
  "fileName": "document.docx",
  "format": "png"
}
```

### 响应示例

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

## OnlyOffice Document Server 部署

### Docker 部署

```bash
docker run -i -t -d -p 8080:80 onlyoffice/documentserver
```

### 配置 JWT 密钥

```bash
docker exec -it <container_id> sudo documentserver-jwt-status.sh
docker exec -it <container_id> sudo documentserver-jwt-status.sh -s true -secret your-secret-key
```

## 支持的文档格式

### Word 文档
- doc, docx, odt, ott, rtf, txt, html, htm, mht, pdf, djvu, xps

### Excel 表格
- xls, xlsx, ods, ots, csv

### PowerPoint 演示文稿
- ppt, pptx, odp, otp

## 支持的输出图片格式

- png（推荐，支持透明背景）
- jpg/jpeg
- bmp
- tiff
- gif
