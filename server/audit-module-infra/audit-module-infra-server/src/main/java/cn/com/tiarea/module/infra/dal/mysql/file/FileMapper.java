package cn.com.tiarea.module.infra.dal.mysql.file;

import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.framework.mybatis.core.mapper.BaseMapperX;
import cn.com.tiarea.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.com.tiarea.module.infra.controller.admin.file.vo.file.FilePageReqVO;
import cn.com.tiarea.module.infra.dal.dataobject.file.FileDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件操作 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface FileMapper extends BaseMapperX<FileDO> {

    default PageResult<FileDO> selectPage(FilePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FileDO>()
                .likeIfPresent(FileDO::getPath, reqVO.getPath())
                .likeIfPresent(FileDO::getType, reqVO.getType())
                .betweenIfPresent(FileDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FileDO::getId));
    }

}
