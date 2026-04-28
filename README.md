# 景区分时预约管理系统

一个可直接运行的毕业设计项目，包含游客端和管理后台，支持分时预约与流量管控。

## 技术栈
- 后端：Java 17 + Spring Boot 3 + Spring Data JPA
- 数据库：MySQL 8+
- 前端：HTML + Bootstrap 5 + 原生 JavaScript

## 功能清单
### 游客端
1. 用户注册、登录
2. 在线预约景区门票
3. 选择预约日期、选择时间段
4. 自动校验每日最大游客数量
5. 自动校验每个时段人数上限
6. 查看我的预约记录
7. 取消预约

### 管理端（后台）
1. 管理员登录
2. 景区时段管理（增删改、启停）
3. 流量控制（每日最大接待量、每时段最大人数）
4. 预约审核、管理（通过/驳回）
5. 游客信息管理
6. 预约数据统计查看

## 运行步骤
1. 创建数据库并初始化：
```sql
source sql/create_tables.sql;
```
2. 修改 `src/main/resources/application.yml` 中 MySQL 账号密码。
3. 启动项目：
```bash
mvn spring-boot:run
```
4. 访问系统：
- 登录页：http://localhost:8080/index.html
- 游客端：http://localhost:8080/tourist.html
- 管理端：http://localhost:8080/admin.html

## 默认账号
- 管理员：`admin / admin123`
- 游客：`tourist / admin123`

## 说明
- 系统首次启动会自动初始化：
  - 默认管理员与默认游客
  - 默认时段（上午场/下午场/傍晚场）
  - 默认每日最大接待量（1000）
- 预约创建时会自动进行当日总量与时段总量校验。
