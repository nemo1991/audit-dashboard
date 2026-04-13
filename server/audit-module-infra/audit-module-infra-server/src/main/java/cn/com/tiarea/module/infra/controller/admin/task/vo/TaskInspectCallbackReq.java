package cn.com.tiarea.module.infra.controller.admin.task.vo;

import lombok.Data;

@Data
public class TaskInspectCallbackReq {

    private Long contextId;
    
    private String inspectType;

    private String result;

    private String json;
}
