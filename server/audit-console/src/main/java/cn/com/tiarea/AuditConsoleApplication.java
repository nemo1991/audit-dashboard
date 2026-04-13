package cn.com.tiarea;

import org.apache.tika.Tika;
import java.io.File;
import java.io.IOException;

public class AuditConsoleApplication {
    public static void main(String[] args) {

      Tika tika = new Tika();
        File file = new File("/Users/forcetone/baidusync/workfiles/青岛啤酒/2026/0109 广告审核/广告审核.docx");

        try {
            String content = tika.parseToString(file);
            System.out.println("文档内容如下：\n" + content);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
