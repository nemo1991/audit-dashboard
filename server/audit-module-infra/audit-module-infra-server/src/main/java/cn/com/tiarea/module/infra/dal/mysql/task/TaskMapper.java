package cn.com.tiarea.module.infra.dal.mysql.task;
import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.com.tiarea.module.infra.controller.admin.task.vo.TaskPageReqVO;
import cn.com.tiarea.module.infra.dal.dataobject.task.TaskDO;
import cn.com.tiarea.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审核任务 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface TaskMapper extends BaseMapperX<TaskDO> {

    default PageResult<TaskDO> selectPage(TaskPageReqVO reqVO) {
        
        
        return selectPage(reqVO, new LambdaQueryWrapperX<TaskDO>()
                .likeIfPresent(TaskDO::getName, reqVO.getName())
                .likeIfPresent(TaskDO::getInspectType, reqVO.getInspectType())
                .likeIfPresent(TaskDO::getObjectType, reqVO.getObjectType())
                .likeIfPresent(TaskDO::getText, reqVO.getText())
                .likeIfPresent(TaskDO::getFile, reqVO.getFile())
                .likeIfPresent(TaskDO::getUrl, reqVO.getUrl())
                .betweenIfPresent(TaskDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TaskDO::getId));
    }

}