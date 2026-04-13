```
wireshark 启动提示需要安装chomdbpf

sudo chgrp admin /dev/bpf*
sudo chmod g+rw /dev/bpf*
```

```
mvn archetype:generate \
    -DgroupId=cn.com.tiarea \
    -DartifactId=audit-consoleapp \
    -DarchetypeArtifactId=maven-archetype-quickstart \
    -DinteractiveMode=false
```