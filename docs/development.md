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

本机使用 MySQL 8.0.46。首页可独立启动，启动时不会登录 MySQL 或自动执行脚本。请使用独立的本地演示实例，默认端口为 3306。使用其他端口时，同时修改下面的 `-P` 参数并在运行 Maven 前设置当前终端的 `$env:REPAIR_DB_PORT`。

用具有建库权限的本地账号登录，`-p` 会在终端提示输入密码。若 MySQL 客户端没有加入 PATH，用 PowerShell 的 `&` 和 `mysql.exe` 完整路径替换下面的 `mysql`。

```powershell
mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u YOUR_LOCAL_USER -p
```

在 MySQL 提示符下执行以下命令，脚本路径按实际工作区调整。

```sql
SOURCE D:/cc pro/java pro/sql/init-local.sql
USE dorm_repair;
SELECT VERSION(), DATABASE(), 1;
SHOW TABLES;
```

确认库名为 `dorm_repair`、返回值为 1 且没有表后，继续执行以下脚本。建库脚本会保留同名库，建表和演示数据脚本只需执行一次。如果已有阶段 04 的表和账号，直接检查数据。如果已有其他表，请换用空的演示实例。

```sql
SOURCE D:/cc pro/java pro/sql/schema.sql
SOURCE D:/cc pro/java pro/sql/demo.sql
SELECT role, COUNT(*) FROM users GROUP BY role;
SELECT COUNT(*) FROM repair_orders;
SELECT COUNT(*) FROM repair_logs;
```

首次初始化应有学生 `student_a`、`student_b` 和维修人员 `worker_a`、`worker_b` 各两名，工单和日志均为 0 行。四个应用账号共用公开演示口令 `DormDemo04!`，只用于虚构数据。库中保存 PBKDF2-HMAC-SHA256 摘要，格式为 `pbkdf2_sha256$600000$十六进制盐$十六进制派生密钥`，盐为 16 字节，密钥为 32 字节。登录功能在阶段 06 开发。

## 运行阶段 04 测试

回到 PowerShell，使用拥有演示库 SELECT、INSERT、UPDATE 权限的 **MySQL 账号**。沿用上方的 `$mvn`，只在当前进程中临时设置凭据。

```powershell
$credential = Get-Credential -Message '输入本机 MySQL 演示账号'
$env:REPAIR_DB_USER = $credential.UserName
$env:REPAIR_DB_PASSWORD = $credential.GetNetworkCredential().Password
try {
    & $mvn verify
} finally {
    Remove-Item Env:REPAIR_DB_USER, Env:REPAIR_DB_PASSWORD
    Remove-Variable credential
}
```

阶段 04 的完整结果应为 `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`，明细在 `target/surefire-reports`。未设置 `REPAIR_DB_USER` 时，常规构建只执行首页测试，跳过 JDBC 和两项 Mapper 测试。

- `MySqlConnectionTest` 检查本机 JDBC 连接与库名。`HomeTest` 检查首页转发。
- `RepairMapperTest` 用四个账号写入演示工单和日志，检查对象、影响行数，并通过 JDBC 核对表中记录。每个测试结束自动回滚，行数恢复，自增编号可能有间隔。
- `RepairOrderMapper.insert` 用 `#{studentId}` 等占位符绑定参数，数据库提供默认状态和时间，MyBatis 将生成的主键写回 `order.id`。查询时 `student_id` 映射到 `studentId`。按编号的详情查询只负责读取数据，阶段 05 还需核对访问者身份和工单归属。
- 接单语句只更新待处理且无人接手的记录，第一次成功后第二次不再匹配。完工还需匹配接单人和处理中状态。测试显式调用日志 Mapper，阶段 05 将由 Service 在同一事务中根据更新行数决定是否写日志。

2026-12-19 在独立 MySQL 8.0.46 实例（端口 13346）从空库验证，4 项全部通过。关闭临时实例后，无数据库凭据启动 WAR 两次，首页均返回 HTTP 200 且标题正确。未核验本机 3306 实例的账号和库。

## 课程仓库

由本人检查改动和待提交文件，完成 GitHub 提交与 Gitee 同步。首次课程交付仍需核对 Gitee 的历史、本人立项提交的完整 hash、两份立项文档及教师访问权限，再按课堂通知提交。IDE 配置、构建产物和真实凭据不随仓库提交。已进入历史的课程 PDF 不会因忽略规则而移除，需单独确认可共享性。
