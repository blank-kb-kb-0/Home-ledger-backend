# Ledger Backend

> 家庭账本管家后端服务 — 为 HarmonyOS 前端提供 RESTful API。

## 技术栈

| 层级 | 技术 |
|------|------|
| 语言 | Java 17 |
| 框架 | Spring Boot 2.7.18 |
| 构建工具 | Maven（含 Maven Wrapper） |
| 数据库 | MySQL 8.x |
| ORM | Spring Data JPA / Hibernate |
| 容器化 | Docker Compose（MySQL） |
| 测试 | JUnit 5 + Spring Boot Test |

## 项目结构

```
├── pom.xml
├── compose.yaml                       # Docker Compose (MySQL)
├── mvnw / mvnw.cmd                    # Maven Wrapper
└── src/main/java/com/example/ledger/
    ├── LedgerBackendApplication.java  # 应用入口
    ├── controller/
    │   └── LedgerController.java      # REST 控制器
    ├── entity/
    │   └── Transaction.java           # JPA 实体
    └── repository/
        └── TransactionRepository.java # 数据访问层
```

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.x
- Maven 3.9+（或使用项目自带的 `mvnw`）

### 启动步骤

1. **启动 MySQL**

```bash
docker compose up -d
```

或手动创建数据库 `family_ledger_db`。

2. **配置数据库连接**

编辑 `src/main/resources/application.properties`：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/family_ledger_db?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8
spring.datasource.username=root
spring.datasource.password=your_password
```

3. **启动服务**

```bash
./mvnw spring-boot:run
```

服务默认运行在 `http://localhost:8080`。

## API 文档

所有端点以 `/api/ledger` 为基路径，已配置 `@CrossOrigin(origins = "*")` 支持跨域。

### GET /api/ledger/list

获取交易记录列表，支持按日期范围筛选。

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `startDate` | `LocalDate` | 否 | 起始日期（yyyy-MM-dd） |
| `endDate` | `LocalDate` | 否 | 结束日期（yyyy-MM-dd） |

- 同时提供 `startDate` 和 `endDate` 时返回该范围内的记录（按时间倒序）
- 不传参时返回全部记录

**响应：** `List<Transaction>` (JSON 数组)

### POST /api/ledger/add

新增交易记录。

**请求体：** `Transaction` JSON

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `amount` | `BigDecimal` | 是 | 金额 |
| `type` | `String` | 是 | 类型：`收入` / `支出` |
| `category` | `String` | 是 | 分类：餐饮、购物、娱乐、房租、交通、医疗、工资 |
| `transactionDate` | `String` | 否 | 交易时间（yyyy-MM-dd HH:mm:ss），默认当前时间 |
| `isShared` | `Boolean` | 是 | 是否为家庭共同支出 |
| `payer` | `String` | 是 | 支付人 |
| `id` | `String` | 否 | 不传自动生成 UUID |

**响应：** 保存后的完整 `Transaction` 对象

### DELETE /api/ledger/delete/{id}

删除指定 ID 的交易记录。

**路径参数：**

| 参数 | 说明 |
|------|------|
| `id` | 交易记录 UUID |

**响应：**
```json
{ "success": true, "message": "删除成功" }
```

### GET /api/ledger/stats

获取指定日期范围内的收支统计。

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `startDate` | `LocalDate` | 是 | 起始日期 |
| `endDate` | `LocalDate` | 是 | 结束日期 |

**响应：**
```json
{ "income": 10000.00, "expense": 3500.00, "balance": 6500.00 }
```

## 数据模型

### Transaction 实体

| 字段 | 类型 | 数据库列 | 说明 |
|------|------|----------|------|
| `id` | `String` (UUID) | `id` PK | 主键，手动生成 |
| `amount` | `BigDecimal` | `amount` | 交易金额 |
| `type` | `String` | `type` | 收入 / 支出 |
| `category` | `String` | `category` | 交易分类 |
| `transactionDate` | `LocalDateTime` | `transaction_date` | 交易时间，默认当前时间 |
| `isShared` | `Boolean` | `is_shared` | 是否家庭共享支出 |
| `payer` | `String` | `payer` | 支付人 |
| `createdAt` | `LocalDateTime` | `created_at` | 创建时间，自动设置 |

## 数据库

- **数据库：** `family_ledger_db`
- **表：** `transactions`
- **DDL 策略：** `spring.jpa.hibernate.ddl-auto=update`（Hibernate 自动管理 schema）

### Docker Compose

```yaml
services:
  mysql:
    image: 'mysql:latest'
    environment:
      MYSQL_DATABASE: mydatabase
      MYSQL_ROOT_PASSWORD: <your-root-password>
    ports:
      - '3306'
```

## 配置说明

```properties
server.port=8080                    # 服务端口
server.address=0.0.0.0              # 监听所有网络接口
spring.jackson.date-format=yyyy-MM-dd HH:mm:ss  # 日期序列化格式
spring.jackson.time-zone=GMT+8      # 时区
spring.jpa.show-sql=true            # 打印 SQL 日志
```

## 开发建议

- 建议抽取 `@Service` 层分离业务逻辑
- 建议添加 Spring Security 保障接口安全
- 建议添加 `@Valid` 参数校验
- 建议添加全局异常处理 `@ControllerAdvice`
- 建议使用 Flyway/Liquibase 管理数据库迁移
- 建议补充单元测试和集成测试
- `compose.yaml` 中数据库名为 `mydatabase`，与实际配置 `family_ledger_db` 不一致，按需修改
