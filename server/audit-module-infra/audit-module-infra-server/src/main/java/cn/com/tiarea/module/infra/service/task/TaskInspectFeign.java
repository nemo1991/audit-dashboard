package cn.com.tiarea.module.infra.service.task;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "task-inspect-feign",url = "${audit.inspect-host}")
public interface TaskInspectFeign {
   
    @PostMapping(value = "${audit.inspect-path}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    AIInspectResp inspect(@RequestPart String inspectType, 
        @RequestPart String objectType, 
        @RequestPart String contextId, 
        @RequestPart String callback,
        @RequestPart MultipartFile file,
        @RequestPart String text,
        @RequestPart String url);
    
}