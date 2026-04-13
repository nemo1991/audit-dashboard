package cn.com.tiarea.module.system.dal.mysql.mail;

import cn.hutool.core.util.StrUtil;
import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.framework.mybatis.core.mapper.BaseMapperX;
import cn.com.tiarea.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.com.tiarea.framework.mybatis.core.util.MyBatisUtils;
import cn.com.tiarea.module.system.controller.admin.mail.vo.log.MailLogPageReqVO;
import cn.com.tiarea.module.system.dal.dataobject.mail.MailLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MailLogMapper extends BaseMapperX<MailLogDO> {

    default PageResult<MailLogDO> selectPage(MailLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MailLogDO>()
                .eqIfPresent(MailLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MailLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(MailLogDO::getAccountId, reqVO.getAccountId())
                .eqIfPresent(MailLogDO::getTemplateId, reqVO.getTemplateId())
                .eqIfPresent(MailLogDO::getSendStatus, reqVO.getSendStatus())
                .betweenIfPresent(MailLogDO::getSendTime, reqVO.getSendTime())
                .apply(StrUtil.isNotBlank(reqVO.getToMail()),
                        MyBatisUtils.findInSet("to_mails", reqVO.getToMail()))
                .orderByDesc(MailLogDO::getId));
    }

}
