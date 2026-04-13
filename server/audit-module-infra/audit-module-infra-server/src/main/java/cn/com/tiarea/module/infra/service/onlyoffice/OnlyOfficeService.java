package cn.com.tiarea.module.infra.service.onlyoffice;

import cn.com.tiarea.module.infra.dal.dataobject.onlyoffice.OnlyOfficeTaskDO;
import lombok.Data;

import java.util.List;

/**
 * OnlyOffice 文档转换服务
 *
 * @author tiarea
 */
public interface OnlyOfficeService {

    /**
     * 同步转换文档为图片
     * 适用于小文件，等待转换完成
     *
     * @param fileUrl  文件访问地址（S3 路径或 URL）
     * @param fileName 文件名称
     * @return 转换结果
     */
    ConvertResult convertToImage(String fileUrl, String fileName);

    /**
     * 同步转换文档为指定格式
     *
     * @param fileUrl   文件访问地址
     * @param fileName  文件名称
     * @param format    目标格式（png, jpg, jpeg 等）
     * @return 转换结果
     */
    ConvertResult convert(String fileUrl, String fileName, String format);

    /**
     * 异步转换文档为图片
     * 适用于大文件，立即返回任务 ID
     *
     * @param fileUrl  文件访问地址
     * @param fileName 文件名称
     * @return 任务信息
     */
    AsyncConvertTask createAsyncConvertTask(String fileUrl, String fileName);

    /**
     * 异步转换文档为指定格式
     *
     * @param fileUrl   文件访问地址
     * @param fileName  文件名称
     * @param format    目标格式
     * @return 任务信息
     */
    AsyncConvertTask createAsyncConvertTask(String fileUrl, String fileName, String format);

    /**
     * 查询异步转换任务状态
     *
     * @param taskNo 任务编号
     * @return 任务状态
     */
    AsyncConvertTask getTaskStatus(String taskNo);

    /**
     * 取消异步转换任务
     *
     * @param taskNo 任务编号
     * @return 是否成功
     */
    boolean cancelTask(String taskNo);

    /**
     * 检查并更新异步转换任务状态
     * 由定时任务调用
     */
    void checkAndUpdateTaskStatus();

    /**
     * 清理过期的转换结果
     * 由定时任务调用
     */
    void cleanupExpiredTasks();

    /**
     * 异步转换任务信息
     */
    @Data
    class AsyncConvertTask {
        /**
         * 任务编号
         */
        private String taskNo;

        /**
         * 转换状态
         */
        private Integer status;

        /**
         * 状态描述
         */
        private String statusDesc;

        /**
         * 转换进度（0-100）
         */
        private Integer progress;

        /**
         * 错误消息
         */
        private String errorMessage;

        /**
         * 转换后的图片 URL 列表（按页码排序）
         */
        private List<String> imageUrls;

        /**
         * 总页数
         */
        private Integer totalPages;

        /**
         * 创建时间
         */
        private String createTime;

        /**
         * 完成时间
         */
        private String finishTime;

        /**
         * 过期时间
         */
        private String expireTime;
    }

    /**
     * 同步转换结果
     */
    @Data
    class ConvertResult {
        /**
         * 是否成功
         */
        private boolean success;

        /**
         * 错误消息
         */
        private String errorMessage;

        /**
         * 转换后的图片 URL 列表（按页码排序）
         */
        private List<String> imageUrls;

        /**
         * 转换后的图片数据列表（按页码排序）
         */
        private List<byte[]> imageContents;

        /**
         * 总页数
         */
        private Integer totalPages;
    }

}
