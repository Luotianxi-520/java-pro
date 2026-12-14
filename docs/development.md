# 本地开发与验证

## IDEA 与 Maven

用 IDEA 打开仓库根目录，将 `pom.xml` 作为 Maven 项目加载。Project SDK 和 Maven Runner JRE 选 JDK 21，Maven home 选 Bundled Maven。在终端执行 `java -version` 和 Maven 的 `-v`，确认二者都使用 JDK 21。IDE 私有配置由项目忽略。

本机可在 PowerShell 通过 IDEA 自带的 Maven 运行。其他电脑可把第一行换成 `$mvn = 'mvn'`。

```powershell
$mvn = 'E:\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd'
& $mvn -v
& $mvn clean verify
java -jar target/dorm-repair-0.1.0-SNAPSHOT.war
```

打开 http://127.0.0.1:8080/，预期显示“校园宿舍报修管理系统”。按 Ctrl+C 停止，再重复启动确认结果。如果端口被占用，可以给 WAR 命令追加 `--server.port=18080`，再访问对应端口。构建会编译代码、执行测试并生成 WAR，启动 WAR 时由内嵌 Tomcat 提供 HTTP 服务和 JSP 渲染。也可以在 IDEA 中运行 Maven 的 `spring-boot:run`。

## 本地 MySQL

本机使用已安装的 MySQL 8.0.46。应用首页可独立启动，启动时不会登录 MySQL 或自动执行脚本。初始化脚本只创建空库。业务表、演示数据及 MyBatis 留在阶段 04。

用具有建库权限的本地账号登录，`-p` 会在终端提示输入密码。若 MySQL 客户端没有加入 PATH，用 PowerShell 的 `&` 和 `mysql.exe` 完整路径替换下面的 `mysql`。

```powershell
mysql -h 127.0.0.1 -P 3306 -u YOUR_LOCAL_USER -p
```

在 MySQL 提示符下执行以下命令，脚本路径按实际工作区调整。

```sql
SOURCE D:/cc pro/java pro/sql/init-local.sql
USE dorm_repair;
SELECT VERSION(), DATABASE(), 1;
```

若预期库名 `dorm_repair` 和数值 `1` 均返回，再用能访问该库的本地演示账号运行 JDBC 测试。只在当前 PowerShell 进程中设置环境变量，避免把密码写入命令历史或仓库。

```powershell
$credential = Get-Credential -Message '输入本机 MySQL 演示账号'
$env:REPAIR_DB_USER = $credential.UserName
$env:REPAIR_DB_PASSWORD = $credential.GetNetworkCredential().Password
try {
    & $mvn '-Dtest=MySqlConnectionTest' test
} finally {
    Remove-Item Env:REPAIR_DB_USER, Env:REPAIR_DB_PASSWORD
    Remove-Variable credential
}
```

查看测试摘要，确认执行 1 次、跳过 0 次、失败与错误均为 0。未提供账号时，常规构建会跳过此测试。

## 课程仓库

由本人检查改动和待提交文件，完成 GitHub 提交与 Gitee 同步。首次课程交付仍需核对 Gitee 的历史、本人立项提交的完整 hash、两份立项文档及教师访问权限，再按课堂通知提交。IDE 配置、构建产物和真实凭据不随仓库提交。已进入历史的课程 PDF 不会因忽略规则而移除，需单独确认可共享性。
