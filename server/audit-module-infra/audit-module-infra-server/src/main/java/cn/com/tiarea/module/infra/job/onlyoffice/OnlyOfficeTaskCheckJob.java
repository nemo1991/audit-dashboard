package cn.com.tiarea.module.infra.job.onlyoffice;

import cn.com.tiarea.module.infra.service.onlyoffice.OnlyOfficeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * OnlyOffice 文档转换任务检查定时任务
 *
 * @author tiarea
 */
@Component
@Slf4j
public class OnlyOfficeTaskCheckJob {

    @Resource
    private OnlyOfficeService onlyOfficeService;

    /**
     * 每 10 秒检查一次转换任务状态
     */
    @Scheduled(fixedRate = 10000)
    public void checkTaskStatus() {
        try {
            onlyOfficeService.checkAndUpdateTaskStatus();
        } catch (Exception e) {
            log.error("[OnlyOfficeTaskCheckJob] 检查任务状态失败", e);
        }
    }

    /**
     * 每小时清理一次过期任务
     */
    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredTasks() {
        try {
            onlyOfficeService.cleanupExpiredTasks();
        } catch (Exception e) {
            log.error("[OnlyOfficeTaskCheckJob] 清理过期任务失败", e);
        }
    }

}
