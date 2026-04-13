package cn.com.tiarea.module.system.service.logger;

import cn.com.tiarea.framework.common.pojo.PageResult;
import cn.com.tiarea.framework.common.util.object.BeanUtils;
import cn.com.tiarea.module.system.api.logger.dto.LoginLogCreateReqDTO;
import cn.com.tiarea.module.system.controller.admin.logger.vo.loginlog.LoginLogPageReqVO;
import cn.com.tiarea.module.system.dal.dataobject.logger.LoginLogDO;
import cn.com.tiarea.module.system.dal.mysql.logger.LoginLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 登录日志 Service 实现
 */
@Service
@Validated
public class LoginLogServiceImpl implements LoginLogService {

    @Resource
    private LoginLogMapper loginLogMapper;

    @Override
    public PageResult<LoginLogDO> getLoginLogPage(LoginLogPageReqVO pageReqVO) {
        return loginLogMapper.selectPage(pageReqVO);
    }

    @Override
    public void createLoginLog(LoginLogCreateReqDTO reqDTO) {
        LoginLogDO loginLog = BeanUtils.toBean(reqDTO, LoginLogDO.class);
        loginLogMapper.insert(loginLog);
    }

}
