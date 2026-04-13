package cn.com.tiarea.module.infra.dal.mysql.onlyoffice;

import cn.com.tiarea.framework.mybatis.core.mapper.BaseMapperX;
import cn.com.tiarea.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.com.tiarea.module.infra.dal.dataobject.onlyoffice.OnlyOfficeTaskDO;
import cn.com.tiarea.module.infra.enums.onlyoffice.OnlyOfficeTaskStatusEnum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * OnlyOffice 转换任务 Mapper
 *
 * @author tiarea
 */
@Mapper
public interface OnlyOfficeTaskMapper extends BaseMapperX<OnlyOfficeTaskDO> {

    /**
     * 根据任务编号查询
     */
    default OnlyOfficeTaskDO selectByTaskNo(String taskNo) {
        return selectOne(OnlyOfficeTaskDO::getTaskNo, taskNo);
    }

    /**
     * 查询待检查的转换任务（状态为处理中且超过检查间隔的任务）
     */
    default List<OnlyOfficeTaskDO> selectPendingTasks(@Param("checkIntervalSeconds") Integer checkIntervalSeconds,
                                                      @Param("maxRetryCount") Integer maxRetryCount) {
        return selectList(new LambdaQueryWrapperX<OnlyOfficeTaskDO>()
                .eq(OnlyOfficeTaskDO::getStatus, OnlyOfficeTaskStatusEnum.PROCESSING.getCode())
                .and(wrapper -> wrapper
                        .isNull(OnlyOfficeTaskDO::getLastCheckTime)
                        .or()
                        .lt(OnlyOfficeTaskDO::getLastCheckTime, LocalDateTime.now().minusSeconds(checkIntervalSeconds)))
                .lt(OnlyOfficeTaskDO::getRetryCount, maxRetryCount)
                .orderByAsc(OnlyOfficeTaskDO::getCreateTime)
                .limit(100));
    }

    /**
     * 查询已过期的任务
     */
    default List<OnlyOfficeTaskDO> selectExpiredTasks(@Param("expireTime") LocalDateTime expireTime) {
        return selectList(new LambdaQueryWrapperX<OnlyOfficeTaskDO>()
                .eq(OnlyOfficeTaskDO::getStatus, OnlyOfficeTaskStatusEnum.SUCCESS.getCode())
                .lt(OnlyOfficeTaskDO::getExpireTime, expireTime));
    }

}
