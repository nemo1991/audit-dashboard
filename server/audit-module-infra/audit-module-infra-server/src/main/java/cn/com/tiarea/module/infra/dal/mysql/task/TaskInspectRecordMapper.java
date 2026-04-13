package cn.com.tiarea.module.infra.dal.mysql.task;

import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.com.tiarea.module.infra.controller.admin.task.vo.TaskInspectRecordPageReqVO;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskInspectRecordDO;
import cn.com.tiarea.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审核结果记录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface TaskInspectRecordMapper extends BaseMapperX<TaskInspectRecordDO> {

    default PageResult<TaskInspectRecordDO> selectPage(TaskInspectRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TaskInspectRecordDO>()
                .eqIfPresent(TaskInspectRecordDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(TaskInspectRecordDO::getInspectType, reqVO.getInspectType())
                .orderByDesc(TaskInspectRecordDO::getId));
    }
}