# 大学成绩管理系统

基于 **Spring Boot 4 + Vue 3 + MyBatis + MySQL 8 + Docker** 的高校成绩管理系统，覆盖管理员、教师、学生三类角色的核心业务流程。

## 一、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 4.0、Spring MVC、MyBatis、JWT、BCrypt |
| 前端 | Vue 3、Vite 6、Vue Router、Pinia、Element Plus、ECharts、Axios |
| 数据库 | MySQL 8.0 |
| 部署 | Docker、Docker Compose、Nginx |

## 二、演示账号（密码均为 `123456`）

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 管理员 | `admin` | 基础数据、人员、课程、开课、统计看板 |
| 教师 | `teacher01` ~ `teacher12` | 授课花名册、成绩录入/提交、成绩分布 |
| 学生 | 学号，如 `2024010101` | 公选课选课/退课、成绩与 GPA 查询 |

测试数据规模：3 个专业（21、23、24 人）、6 个班级、12 名教师、68 名学生、16 门课程、26 个开课班、316 条选课成绩记录。

## 三、Docker 一键部署（推荐）

确保已安装 Docker Desktop / Docker Engine 与 Compose 插件，在项目根目录执行：

```bash
docker compose up -d --build
```

首次构建会下载 Maven 与 npm 依赖，约 5~15 分钟。启动后：

- 前端访问：<http://localhost>（Nginx 80 端口）
- 后端接口：<http://localhost:8080>
- MySQL：宿主机连接 `localhost:3307`，容器内部仍为 `mysql:3306`；root 密码 `root123`，数据库 `grade_db`

> 宿主机映射为 3307 是为了避免与本机已安装的 MySQL 3306 端口冲突；如宿主机 80 或 8080 端口也被占用，可修改 `docker-compose.yml` 中的端口映射。

MySQL 容器首次初始化时会自动按顺序挂载并执行 `sql/schema.sql`（建表）与 `sql/data.sql`（测试数据），脚本开头已设置 `SET NAMES utf8mb4`。
如已有数据卷需要重新初始化，执行 `docker compose down -v` 后再启动。

## 四、本地开发运行

### 1. 初始化数据库

```sql
SOURCE sql/schema.sql;
SOURCE sql/data.sql;
```

或用命令行：

```bash
mysql -uroot -p < sql/schema.sql
mysql -uroot -p < sql/data.sql
```

### 2. 启动后端

修改 `grade-backend/src/main/resources/application.yml` 中的数据库账号密码，然后：

```bash
cd grade-backend
mvn spring-boot:run
```

后端运行在 `http://localhost:8080`。

### 3. 启动前端

```bash
cd grade-frontend
npm install
npm run dev
```

前端运行在 `http://localhost:5173`，开发服务器已把 `/api` 代理到 `8080`。

## 五、目录结构

```
grade-system/
├── grade-backend/          # Spring Boot 后端
│   ├── src/main/java/com/example/grade/
│   │   ├── common/         # 统一响应、异常、常量
│   │   ├── config/         # Web/跨域/拦截器配置
│   │   ├── security/       # JWT、登录上下文
│   │   ├── entity/         # 实体类
│   │   ├── mapper/         # MyBatis Mapper
│   │   ├── service/        # 业务逻辑
│   │   └── controller/     # REST 接口
│   └── Dockerfile
├── grade-frontend/         # Vue 3 前端
│   ├── src/views/          # 管理员/教师/学生页面
│   ├── src/router/         # 路由与角色守卫
│   ├── src/store/          # Pinia 用户状态
│   └── Dockerfile + nginx.conf
├── sql/
│   ├── schema.sql          # 建表脚本
│   ├── data.sql            # 测试数据
│   └── generate_data.py    # 测试数据生成器
├── docker-compose.yml
└── README.md
```

## 六、主要业务流程

1. 管理员维护专业、班级、课程、教师、学生与开课安排，查看全校统计和学业风险预警。
2. 教师查看本人授课班级花名册，录入平时与期末成绩，系统按占比自动计算总评、绩点与等级，提交后锁定；同时可查看本人课程范围内的预警学生并导出 CSV。
3. 学生可选择跨班公选课、退课，查看已公布成绩、学分、平均分与平均绩点。

### 学业风险预警规则

系统仅统计教师已提交的成绩，按学生聚合以下风险信号：

- 课程总评不及格（低于 60 分）；
- 课程处于 60～69 分低分区间；
- 期末成绩明显低于平时成绩（平时 - 期末 ≥ 15 且期末低于 70 分）；
- 多门课程同时存在风险。

风险等级分为高、中、低：存在不及格、3 门及以上风险课程或平均分低于 65 分为高风险；存在多门低分、期末异常或平均分低于 72 分为中风险；其余为低风险。管理员可按专业、班级、姓名/学号和等级筛选并导出 CSV，教师只能查看本人授课课程对应的预警记录。

## 七、说明

- 成绩绩点采用 4.0 制分段换算，等级为优秀/良好/中等/及格/不及格。
- 教师提交成绩后该开课班成绩锁定，学生端由“待公布”变为可查询。
- 生产环境请通过环境变量 `JWT_SECRET`、`DB_PASSWORD` 覆盖默认密钥与数据库密码。
