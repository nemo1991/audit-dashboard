package cn.com.tiarea.module.infra.framework.onlyoffice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * OnlyOffice 配置类
 *
 * @author tiarea
 */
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

    /**
     * 存储桶名称
     */
    private String bucket;

    /**
     * 访问 Key
     */
    private String accessKey;

    /**
     * 访问 Secret
     */
    private String accessSecret;

}
