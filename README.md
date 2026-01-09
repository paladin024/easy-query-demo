# Easy Query - 多数据源查询示例项目

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.1-green.svg)](https://spring.io/projects/spring-boot)
[![Easy Query](https://img.shields.io/badge/Easy%20Query-2.8.16-blue.svg)](https://www.easy-query.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Latest-blue.svg)](https://www.postgresql.org/)
[![Dameng](https://img.shields.io/badge/Dameng-8.1.2-red.svg)](https://www.dameng.com/)

## 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [项目架构](#项目架构)
  - [架构 4+1 视图](#架构-41-视图)
  - [UML 9 图](#uml-9-图)
- [快速开始](#快速开始)
- [数据库配置](#数据库配置)
- [API 文档](#api-文档)
- [开发指南](#开发指南)
- [常见问题](#常见问题)

---

## 项目简介

`easy-query` 是一个基于 Spring Boot 的多数据源查询示例项目，演示如何使用 **Easy Query ORM 框架**同时操作两个不同的数据库：

- **PostgreSQL** - 存储用户数据
- **达梦数据库** - 存储产品数据

### 核心特性

- 双数据源配置与管理
- 并行查询优化（使用 CompletableFuture）
- 强类型查询 API（基于 APT 生成的代理类）
- 完整的 CRUD 操作
- RESTful API 接口
- 国产数据库支持

---

## 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| **开发语言** | Java | 21 |
| **应用框架** | Spring Boot | 4.0.1 |
| **ORM 框架** | Easy Query | 2.8.16 |
| **数据库 1** | PostgreSQL | Latest |
| **数据库 2** | 达梦数据库 | 8.1.2 |
| **连接池** | HikariCP | (Spring Boot 内置) |
| **构建工具** | Maven | 3.9+ |
| **注解处理** | Lombok + Easy Query APT | - |

---

## 项目架构

### 分层架构

```
┌─────────────────────────────────────────────────────────────┐
│                     Controller Layer                        │
│              (REST API Endpoints)                           │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                      Service Layer                          │
│         (Business Logic & Parallel Query)                   │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                    Repository Layer                         │
│         (Data Access with Easy Query)                       │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                   Entity Layer                              │
│            (Domain Models & Proxies)                        │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│              Data Source Layer                              │
│    PostgreSQL          │         Dameng DB                  │
└─────────────────────────┴────────────────────────────────────┘
```

### 项目目录结构

```
easy-query/
├── pom.xml                                    # Maven 配置
├── src/
│   ├── main/
│   │   ├── java/com/demo/easyquery/
│   │   │   ├── EasyQueryApplication.java    # 启动类
│   │   │   │
│   │   │   ├── config/                       # 配置层
│   │   │   │   ├── DataSourceConfig.java    # 双数据源配置
│   │   │   │   └── EasyQueryConfig.java      # EasyQuery 实例配置
│   │   │   │
│   │   │   ├── entity/                       # 实体层
│   │   │   │   ├── User.java                # 用户实体 (PostgreSQL)
│   │   │   │   └── Product.java             # 产品实体 (达梦)
│   │   │   │
│   │   │   ├── repository/                   # 数据访问层
│   │   │   │   ├── pg/
│   │   │   │   │   └── UserRepository.java
│   │   │   │   └── dm/
│   │   │   │       └── ProductRepository.java
│   │   │   │
│   │   │   ├── service/                      # 业务层
│   │   │   │   ├── UserService.java
│   │   │   │   └── MultiDataSourceService.java
│   │   │   │
│   │   │   ├── controller/                   # 控制层
│   │   │   │   └── MultiDataSourceController.java
│   │   │   │
│   │   │   └── util/                         # 工具类
│   │   │       └── DMDatabaseInitializer.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-datasource.properties
│   │
│   └── test/                                 # 测试代码
│       └── java/com/demo/easyquery/
│           ├── EasyQueryApplicationTests.java
│           ├── MultiDataSourceTest.java
│           └── DatabaseComparisonTest.java
```

---

## 架构 4+1 视图

### 1. 逻辑视图 (Logical View)

描述系统的功能组件和它们之间的关系。

```mermaid
graph TB
    subgraph "API Layer"
        MC[MultiDataSourceController]
    end

    subgraph "Service Layer"
        MDS[MultiDataSourceService]
        US[UserService]
    end

    subgraph "Repository Layer"
        UR[UserRepository]
        PR[ProductRepository]
    end

    subgraph "Entity Layer"
        U[User]
        P[Product]
    end

    subgraph "Data Source Layer"
        PG[(PostgreSQL)]
        DM[(Dameng DB)]
    end

    MC --> MDS
    MC --> US
    MDS --> UR
    MDS --> PR
    US --> UR
    UR --> U
    PR --> P
    UR --> PG
    PR --> DM

    style PG fill:#6495ED
    style DM fill:#DC143C
```

### 2. 实现视图 (Implementation View)

描述系统的代码结构和模块组织。

```mermaid
graph LR
    subgraph "config"
        DSC[DataSourceConfig]
        EQC[EasyQueryConfig]
    end

    subgraph "entity"
        U[User]
        P[Product]
    end

    subgraph "repository"
        UR[UserRepository]
        PR[ProductRepository]
    end

    subgraph "service"
        MDS[MultiDataSourceService]
        US[UserService]
    end

    subgraph "controller"
        MC[MultiDataSourceController]
    end

    DSC --> EQC
    EQC --> UR
    EQC --> PR
    UR --> U
    PR --> P
    UR --> MDS
    PR --> MDS
    MDS --> MC
    US --> MC
```

### 3. 进程视图 (Process View)

描述系统的并发和同步机制。

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Service
    participant Executor
    participant UserRepo
    participant ProductRepo

    Client->>Controller: GET /query-all
    Controller->>Service: queryBothDatabases()

    par Parallel Queries
        Service->>Executor: Submit User Query
        Executor->>UserRepo: findAll()
    and
        Service->>Executor: Submit Product Query
        Executor->>ProductRepo: findAll()
    end

    UserRepo-->>Service: List<User>
    ProductRepo-->>Service: List<Product>

    Service->>Service: Combine Results
    Service-->>Controller: Map<String, Object>
    Controller-->>Client: JSON Response
```

### 4. 部署视图 (Deployment View)

描述系统的物理部署架构。

```mermaid
graph TB
    subgraph "Client Layer"
        Browser[Web Browser]
        RestClient[REST Client]
    end

    subgraph "Application Server"
        App[Spring Boot App :8080]
    end

    subgraph "Database Layer"
        PGDB[(PostgreSQL :5432<br/>Database: ins_bus)]
        DMDB[(Dameng DB :5236<br/>Database: ins_bus)]
    end

    Browser -->|HTTP| App
    RestClient -->|HTTP| App
    App -->|JDBC| PGDB
    App -->|JDBC| DMDB

    style PGDB fill:#6495ED,color:#fff
    style DMDB fill:#DC143C,color:#fff
```

### 5. 用例视图 (Use Case View)

描述系统的功能需求和使用场景。

```mermaid
graph TB
    Actor(User)

    subgraph "Multi-DataSource Operations"
        UC1[并行查询两个数据库]
        UC2[同步查询两个数据库]
        UC3[查询统计信息]
        UC4[条件查询]
    end

    subgraph "PostgreSQL Operations"
        UC5[查询所有用户]
        UC6[创建用户]
        UC7[更新用户]
        UC8[删除用户]
    end

    subgraph "Dameng Operations"
        UC9[查询所有产品]
        UC10[创建产品]
        UC11[更新产品]
        UC12[删除产品]
    end

    Actor --> UC1
    Actor --> UC2
    Actor --> UC3
    Actor --> UC4
    Actor --> UC5
    Actor --> UC6
    Actor --> UC7
    Actor --> UC8
    Actor --> UC9
    Actor --> UC10
    Actor --> UC11
    Actor --> UC12
```

---

## UML 9 图

### 1. 类图 (Class Diagram)

描述系统的静态结构和类之间的关系。

```mermaid
classDiagram
    class MultiDataSourceController {
        -MultiDataSourceService service
        -UserRepository userRepository
        -ProductRepository productRepository
        +queryAll() Map
        +queryStatistics() Map
        +getAllUsers() List
        +createUser(User) Map
        +getAllProducts() List
        +createProduct(Product) Map
    }

    class MultiDataSourceService {
        -UserRepository userRepository
        -ProductRepository productRepository
        -Executor executor
        +queryBothDatabases() Map
        +queryStatistics() Map
        -executeParallel() CompletableFuture
    }

    class UserRepository {
        -EasyEntityQuery query
        +findAll() List
        +findById(String) User
        +save(User) User
        +deleteById(String) void
    }

    class ProductRepository {
        -EasyEntityQuery query
        +findAll() List
        +findById(String) Product
        +save(Product) Product
        +deleteById(String) void
    }

    class User {
        -String id
        -String username
        -String email
        -Integer age
        -BigDecimal balance
    }

    class Product {
        -String id
        -String name
        -String description
        -BigDecimal price
        -Integer stock
    }

    class EasyEntityQuery {
        <<interface>>
        +queryable(Class) EasyQuery
    }

    MultiDataSourceController --> MultiDataSourceService
    MultiDataSourceController --> UserRepository
    MultiDataSourceController --> ProductRepository
    MultiDataSourceService --> UserRepository
    MultiDataSourceService --> ProductRepository
    UserRepository --> EasyEntityQuery
    ProductRepository --> EasyEntityQuery
    UserRepository --> User : manages
    ProductRepository --> Product : manages
```

### 2. 对象图 (Object Diagram)

描述系统在特定时刻的对象状态。

```mermaid
graph TB
    objController[MultiDataSourceController<br/>instance]
    objService[MultiDataSourceService<br/>instance]
    objUserRepo[UserRepository<br/>instance]
    objProductRepo[ProductRepository<br/>instance]

    user1[User<br/>id: "1"<br/>username: "admin"]
    user2[User<br/>id: "2"<br/>username: "user"]

    product1[Product<br/>id: "1"<br/>name: "iPhone"]

    objController --> objService
    objService --> objUserRepo
    objService --> objProductRepo
    objUserRepo --> user1
    objUserRepo --> user2
    objProductRepo --> product1
```

### 3. 用例图 (Use Case Diagram)

```mermaid
graph LR
    User((用户))
    Admin((管理员))

    subgraph "查询功能"
        UC1[并行查询]
        UC2[统计查询]
        UC3[条件查询]
    end

    subgraph "用户管理"
        UC4[创建用户]
        UC5[查询用户]
        UC6[更新用户]
        UC7[删除用户]
    end

    subgraph "产品管理"
        UC8[创建产品]
        UC9[查询产品]
        UC10[更新产品]
        UC11[删除产品]
    end

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC5
    User --> UC9
    Admin --> UC4
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Admin --> UC10
    Admin --> UC11
```

### 4. 序列图 (Sequence Diagram)

描述用户查询操作的时序交互。

```mermaid
sequenceDiagram
    participant User as 用户
    participant Controller as MultiDataSourceController
    participant Service as MultiDataSourceService
    participant Executor as ExecutorService
    participant UserRepo as UserRepository
    participant ProductRepo as ProductRepository
    participant PG as PostgreSQL
    participant DM as Dameng DB

    User->>Controller: GET /api/multi-datasource/query-all
    Controller->>Service: queryBothDatabases()

    par 并行执行
        Service->>Executor: submit(用户查询任务)
        Executor->>UserRepo: findAll()
        UserRepo->>PG: SELECT * FROM t_user
        PG-->>UserRepo: List<User>
        UserRepo-->>Service: CompletableFuture<List<User>>
    and
        Service->>Executor: submit(产品查询任务)
        Executor->>ProductRepo: findAll()
        ProductRepo->>DM: SELECT * FROM T_PRODUCT
        DM-->>ProductRepo: List<Product>
        ProductRepo-->>Service: CompletableFuture<List<Product>>
    end

    Service->>Service: 等待两个Future完成
    Service->>Service: 组合结果为Map
    Service-->>Controller: Map<String, Object>
    Controller-->>User: JSON Response
```

### 5. 活动图 (Activity Diagram)

描述并行查询的业务流程。

```mermaid
flowchart TD
    Start([开始]) --> ReceiveRequest[接收HTTP请求]
    ReceiveRequest --> CreateFutures[创建CompletableFuture]

    par 并行查询
        QueryUsers[查询PostgreSQL用户数据]
    and
        QueryProducts[查询达梦数据库产品数据]
    end

    QueryUsers --> WaitUser[等待用户查询完成]
    QueryProducts --> WaitProduct[等待产品查询完成]

    WaitUser --> Combine[组合查询结果]
    WaitProduct --> Combine

    Combine --> BuildResponse[构建响应JSON]
    BuildResponse --> ReturnResponse([返回响应])
```

### 6. 协作图 (Communication Diagram)

描述对象间的消息传递和协作关系。

```mermaid
graph LR
    Client[Client] -->|1: queryAll| Controller[Controller]
    Controller -->|2: queryBothDatabases| Service[Service]
    Service -->|3: supplyAsync| Executor[Executor]
    Executor -->|4: findAll| UserRepo[UserRepo]
    Executor -->|5: findAll| ProductRepo[ProductRepo]
    UserRepo -->|6: List| Service
    ProductRepo -->|7: List| Service
    Service -->|8: Map| Controller
    Controller -->|9: JSON| Client
```

### 7. 状态图 (State Diagram)

描述查询请求的生命周期状态。

```mermaid
stateDiagram-v2
    [*] --> Received: 接收请求
    Received --> Validating: 验证参数
    Validating --> Dispatching: 分发任务

    state Dispatching {
        [*] --> UserQuery
        [*] --> ProductQuery
        UserQuery --> [*]
        ProductQuery --> [*]
    }

    Dispatching --> Waiting: 等待完成
    Waiting --> Combining: 组合结果
    Combining --> Responding: 返回响应
    Responding --> [*]
```

### 8. 组件图 (Component Diagram)

描述系统的物理组件和依赖关系。

```mermaid
graph TB
    subgraph "Web Layer"
        REST[REST API<br/>Controller]
    end

    subgraph "Business Layer"
        Service[Multi-DataSource Service]
    end

    subgraph "Data Access Layer"
        UserRepo[User Repository]
        ProductRepo[Product Repository]
    end

    subgraph "ORM Layer"
        EQPG[EasyQuery PG]
        EQDM[EasyQuery Dameng]
    end

    subgraph "Database Layer"
        PG[(PostgreSQL)]
        DM[(Dameng DB)]
    end

    REST --> Service
    Service --> UserRepo
    Service --> ProductRepo
    UserRepo --> EQPG
    ProductRepo --> EQDM
    EQPG --> PG
    EQDM --> DM
```

### 9. 部署图 (Deployment Diagram)

```mermaid
graph TB
    subgraph "客户端"
        Client[Web Browser/Client]
    end

    subgraph "应用服务器"
        AppNode[Spring Boot Application<br/>Port: 8080]
        JVM[JVM 21]
        AppNode -.运行于.-> JVM
    end

    subgraph "数据库服务器"
        PGNode[PostgreSQL Server<br/>Port: 5432]
        DMNode[Dameng DB Server<br/>Port: 5236]
    end

    Client -->|HTTP/HTTPS| AppNode
    AppNode -->|JDBC TCP/IP| PGNode
    AppNode -->|JDBC TCP/IP| DMNode
```

---

## 快速开始

### 前置条件

- JDK 21+
- Maven 3.9+
- PostgreSQL 数据库
- 达梦数据库

### 1. 克隆项目

```bash
git clone <repository-url>
cd easy-query
```

### 2. 配置数据源

编辑 `src/main/resources/application-datasource.properties`：

```properties
# PostgreSQL 配置
spring.datasource.pg.jdbc-url=jdbc:postgresql://localhost:5432/ins_bus
spring.datasource.pg.username=postgres
spring.datasource.pg.password=your_password

# 达梦数据库配置
spring.datasource.dm.jdbc-url=jdbc:dm://localhost:5236
spring.datasource.dm.username=ins_bus
spring.datasource.dm.password=your_password
```

### 3. 构建项目

```bash
# 使用 Maven Wrapper
./mvnw clean install

# 或使用系统 Maven
mvn clean install
```

### 4. 运行应用

```bash
# 使用 Maven
./mvnw spring-boot:run

# 或运行打包后的 JAR
java -jar target/easy-query-0.0.1-SNAPSHOT.jar
```

### 5. 访问应用

应用启动后访问：`http://localhost:8080`

健康检查：`http://localhost:8080/api/multi-datasource/health`

---

## 数据库配置

### PostgreSQL 配置

#### 1. 安装 PostgreSQL

```bash
# macOS
brew install postgresql@16
brew services start postgresql@16

# Ubuntu
sudo apt-get install postgresql-16
sudo systemctl start postgresql

# Windows
# 下载安装包：https://www.postgresql.org/download/windows/
```

#### 2. 创建数据库和表

```sql
-- 创建数据库
CREATE DATABASE ins_bus;

-- 连接到数据库
\c ins_bus

-- 创建用户表
CREATE TABLE t_user (
    id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    age INTEGER,
    balance DECIMAL(10, 2),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入示例数据
INSERT INTO t_user (id, username, email, age, balance) VALUES
('1', 'admin', 'admin@example.com', 30, 1000.00),
('2', 'user1', 'user1@example.com', 25, 500.50),
('3', 'user2', 'user2@example.com', 28, 750.25);

-- 创建索引
CREATE INDEX idx_username ON t_user(username);
CREATE INDEX idx_email ON t_user(email);
```

#### 3. 配置连接

在 `application-datasource.properties` 中配置：

```properties
spring.datasource.pg.jdbc-url=jdbc:postgresql://localhost:5432/ins_bus
spring.datasource.pg.username=postgres
spring.datasource.pg.password=postgres
spring.datasource.pg.driver-class-name=org.postgresql.Driver

# HikariCP 连接池配置（可选）
spring.datasource.pg.hikari.minimum-idle=5
spring.datasource.pg.hikari.maximum-pool-size=20
spring.datasource.pg.hikari.connection-timeout=30000
```

### 达梦数据库配置

#### 1. 安装达梦数据库

```bash
# 下载达梦数据库安装包
# https://www.dameng.com/list_103.html

# 安装（以 Linux 为例）
mount -o loop dm8_setup.rpm /mnt
cd /mnt
./DMInstall.bin -i

# 或使用 Docker（如果有镜像）
docker run -d --name dm8 \
  -p 5236:5236 \
  -e PAGE_SIZE=16 \
  -e EXTENT_SIZE=32 \
  -e LOG_SIZE=256 \
  dameng/dm8:latest
```

#### 2. 创建数据库和表

```sql
-- 创建用户
CREATE USER ins_bus IDENTIFIED BY "Insbus123456!";

-- 创建表空间
CREATE TABLESPACE ins_bus_ts DATAFILE 'ins_bus_ts.dbf' SIZE 100;

-- 创建数据库
CREATE DATABASE ins_bus
    DATAFILE 'ins_bus.dbf' SIZE 100
    TABLESPACE ins_bus_ts;

-- 连接到数据库
USE ins_bus;

-- 创建产品表
CREATE TABLE T_PRODUCT (
    ID VARCHAR(50) PRIMARY KEY,
    NAME VARCHAR(100) NOT NULL,
    DESCRIPTION VARCHAR(500),
    PRICE DECIMAL(10,2) NOT NULL,
    STOCK INTEGER NOT NULL,
    CREATE_TIME TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UPDATE_TIME TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入示例数据
INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK) VALUES
('1', 'iPhone 15', 'Apple iPhone 15', 5999.00, 100),
('2', 'MacBook Pro', 'Apple MacBook Pro', 15999.00, 50),
('3', 'iPad Air', 'Apple iPad Air', 4599.00, 80);

-- 创建索引
CREATE INDEX idx_product_name ON T_PRODUCT(NAME);
CREATE INDEX idx_product_price ON T_PRODUCT(PRICE);
```

#### 3. 配置连接

在 `application-datasource.properties` 中配置：

```properties
spring.datasource.dm.jdbc-url=jdbc:dm://localhost:5236/ins_bus
spring.datasource.dm.username=ins_bus
spring.datasource.dm.password=Insbus123456!
spring.datasource.dm.driver-class-name=dm.jdbc.driver.DmDriver

# HikariCP 连接池配置（可选）
spring.datasource.dm.hikari.minimum-idle=5
spring.datasource.dm.hikari.maximum-pool-size=20
spring.datasource.dm.hikari.connection-timeout=30000
```

### 验证数据库连接

```bash
# 测试 PostgreSQL
psql -h localhost -p 5432 -U postgres -d ins_bus -c "SELECT version();"

# 测试达梦数据库
disql SYSDBA/SYSDBA@localhost:5236 -c "SELECT * FROM V$VERSION;"
```

---

## API 文档

### 基础信息

- **Base URL**: `http://localhost:8080`
- **Content-Type**: `application/json`
- **字符编码**: `UTF-8`

### 多数据源查询 API

#### 1. 并行查询所有数据

```http
GET /api/multi-datasource/query-all
```

**响应示例：**
```json
{
  "pgUsers": [
    {
      "id": "1",
      "username": "admin",
      "email": "admin@example.com",
      "age": 30,
      "balance": 1000.00,
      "createTime": "2024-01-01T10:00:00",
      "updateTime": "2024-01-01T10:00:00"
    }
  ],
  "dmProducts": [
    {
      "id": "1",
      "name": "iPhone 15",
      "description": "Apple iPhone 15",
      "price": 5999.00,
      "stock": 100,
      "createTime": "2024-01-01T10:00:00",
      "updateTime": "2024-01-01T10:00:00"
    }
  ],
  "pgUserCount": 3,
  "dmProductCount": 3,
  "queryTime": 1704100800000
}
```

#### 2. 查询统计信息

```http
GET /api/multi-datasource/statistics
```

**响应示例：**
```json
{
  "postgresql": {
    "userCount": 3,
    "totalBalance": 2250.75
  },
  "dameng": {
    "productCount": 3,
    "totalValue": 26597.00
  },
  "queryTime": 1704100800000
}
```

#### 3. 条件查询

```http
GET /api/multi-datasource/query?username=admin&productName=iPhone&minPrice=1000
```

### PostgreSQL 用户操作 API

#### 查询所有用户

```http
GET /api/multi-datasource/users
```

#### 根据ID查询用户

```http
GET /api/multi-datasource/users/{id}
```

#### 创建用户

```http
POST /api/multi-datasource/users
Content-Type: application/json

{
  "id": "4",
  "username": "newuser",
  "email": "newuser@example.com",
  "age": 25,
  "balance": 0.00
}
```

#### 更新用户

```http
PUT /api/multi-datasource/users/{id}
Content-Type: application/json

{
  "username": "updated_user",
  "email": "updated@example.com",
  "age": 26,
  "balance": 100.00
}
```

#### 删除用户

```http
DELETE /api/multi-datasource/users/{id}
```

#### 按年龄范围查询

```http
GET /api/multi-datasource/users/age-range?minAge=20&maxAge=30
```

### 达梦数据库产品操作 API

#### 查询所有产品

```http
GET /api/multi-datasource/products
```

#### 根据ID查询产品

```http
GET /api/multi-datasource/products/{id}
```

#### 创建产品

```http
POST /api/multi-datasource/products
Content-Type: application/json

{
  "id": "4",
  "name": "AirPods",
  "description": "Apple AirPods",
  "price": 1299.00,
  "stock": 200
}
```

#### 更新产品

```http
PUT /api/multi-datasource/products/{id}
Content-Type: application/json

{
  "name": "AirPods Pro",
  "description": "Apple AirPods Pro",
  "price": 1599.00,
  "stock": 150
}
```

#### 删除产品

```http
DELETE /api/multi-datasource/products/{id}
```

#### 按价格范围查询

```http
GET /api/multi-datasource/products/price-range?minPrice=1000&maxPrice=10000
```

#### 查询库存不足产品

```http
GET /api/multi-datasource/products/low-stock?threshold=10
```

### 健康检查

```http
GET /api/multi-datasource/health
```

**响应示例：**
```json
{
  "postgresql": {
    "status": "UP",
    "userCount": 3
  },
  "dameng": {
    "status": "UP",
    "productCount": 3
  }
}
```

---

## 开发指南

### Maven 依赖说明

项目使用以下核心依赖：

```xml
<!-- Easy Query 核心 -->
<dependency>
    <groupId>com.easy-query</groupId>
    <artifactId>sql-api-proxy</artifactId>
    <version>2.8.16</version>
</dependency>

<!-- PostgreSQL 方言 -->
<dependency>
    <groupId>com.easy-query</groupId>
    <artifactId>sql-pgsql</artifactId>
    <version>2.8.16</version>
</dependency>

<!-- 达梦数据库方言 -->
<dependency>
    <groupId>com.easy-query</groupId>
    <artifactId>sql-dameng</artifactId>
    <version>2.8.16</version>
</dependency>
```

### 代理类生成

Easy Query 使用 APT (Annotation Processing Tool) 在编译时生成代理类：

1. 在实体类上添加 `@EntityProxy` 注解
2. 实现 `ProxyEntityAvailable` 接口
3. 编译后自动生成 `XXXProxy` 类

**示例：**
```java
@EntityProxy
@Table("t_user")
public class User implements ProxyEntityAvailable<User, UserProxy> {
    // 字段定义...
}
```

编译后生成：`target/generated-sources/annotations/.../UserProxy.java`

### Repository 开发模式

```java
@Repository
@RequiredArgsConstructor
public class UserRepository {

    private final EasyEntityQuery query;

    public List<User> findAll() {
        return query.queryable(User.class)
                .toList();
    }

    public User findById(String id) {
        return query.queryable(User.class)
                .where(u -> u.id().eq(id))
                .singleOrNull();
    }

    public List<User> findByAgeBetween(Integer min, Integer max) {
        return query.queryable(User.class)
                .where(u -> u.age().between(min, max))
                .toList();
    }
}
```

### 并行查询最佳实践

```java
// 创建线程池
private final Executor executor = Executors.newFixedThreadPool(2);

// 并行执行
CompletableFuture<List<User>> usersFuture =
    CompletableFuture.supplyAsync(userRepository::findAll, executor);

CompletableFuture<List<Product>> productsFuture =
    CompletableFuture.supplyAsync(productRepository::findAll, executor);

// 等待完成
CompletableFuture.allOf(usersFuture, productsFuture).join();

// 获取结果
List<User> users = usersFuture.get();
List<Product> products = productsFuture.get();
```

### 运行测试

```bash
# 运行所有测试
./mvnw test

# 运行特定测试类
./mvnw test -Dtest=MultiDataSourceTest

# 运行特定测试方法
./mvnw test -Dtest=MultiDataSourceTest#testQueryBothDatabases
```

---

## 常见问题

### 1. 依赖下载失败

**问题**：Maven 无法下载 Easy Query 依赖

**解决方案**：
```xml
<!-- 在 pom.xml 中添加阿里云镜像 -->
<repositories>
    <repository>
        <id>aliyun</id>
        <url>https://maven.aliyun.com/repository/public</url>
    </repository>
</repositories>
```

### 2. 达梦数据库连接失败

**问题**：`Connection refused`

**解决方案**：
1. 确认达梦数据库服务是否启动
2. 检查端口是否正确（默认 5236）
3. 检查防火墙设置
4. 验证用户名和密码

### 3. 代理类未生成

**问题**：编译后找不到 `XXXProxy` 类

**解决方案**：
1. 确认实体类添加了 `@EntityProxy` 注解
2. 检查 Maven Compiler Plugin 配置
3. 清理并重新编译：`./mvnw clean compile`

### 4. 并行查询性能问题

**问题**：并行查询比同步查询更慢

**解决方案**：
1. 调整线程池大小
2. 检查数据库连接池配置
3. 确保数据库有足够的连接数

### 5. 字段映射错误

**问题**：实体类字段与数据库列不匹配

**解决方案**：
```java
@Column(name = "column_name", primaryKey = true)
private String fieldName;
```

---

## 许可证

MIT License

---

## 联系方式


---

**最后更新**: 2025-01-08
