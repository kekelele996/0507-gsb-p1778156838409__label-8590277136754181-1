# 运营商在线业务系统 (Operator Online System)

这是一个基于 Spring Boot 和 Vue 3 开发的运营商在线业务管理系统，支持用户办理手机卡、宽带、变更套餐等业务，同时提供管理员后台进行数据统计、订单审核和资源管理。本项目采用 Docker 容器化部署，开箱即用，适合新手学习和二次开发。

## 🛠 技术栈

### 前端 (Frontend)
- **Framework**: Vue 3 (Composition API)
- **UI Library**: Element Plus
- **Build Tool**: Vite
- **Charts**: ECharts 5
- **HTTP Client**: Axios

### 后端 (Backend)
- **Framework**: Spring Boot 2.7+
- **Database**: MySQL 8.0
- **ORM**: MyBatis Plus
- **Auth**: JWT (JSON Web Token)
- **Build Tool**: Maven

### 部署 (Deployment)
- **Container**: Docker & Docker Compose
- **Server**: Nginx (Frontend), Tomcat (Embedded in Spring Boot)

## 🚀 快速启动 (How to Run)

本项目已完全容器化，只需安装 Docker 即可一键启动。

### 前置要求
- 确保已安装 [Docker Desktop](https://www.docker.com/products/docker-desktop/) 并正在运行。

### 启动步骤
1.  **克隆或下载代码**到本地。
2.  **进入项目根目录**（包含 `docker-compose.yml` 的目录）。
3.  **执行启动命令**：
    ```bash
    docker-compose up -d --build
    ```
    *该命令会自动构建前端和后端镜像，并启动 MySQL 数据库。首次运行可能需要几分钟下载基础镜像。*

4.  **查看容器状态**：
    确保所有容器状态为 `Up` (healthy)。
    ```bash
    docker-compose ps
    ```

## 🌐 服务地址 (Services)

启动成功后，您可以通过以下地址访问各服务：

- **前端页面 (Frontend)**: [http://localhost:3000](http://localhost:3000)
    - 用户端和管理端共用入口，根据登录角色自动跳转。
- **后端接口 (Backend API)**: [http://localhost:8081](http://localhost:8081)
    - API 基础路径: `/api`
- **数据库 (MySQL)**: `localhost:3308`
    - 用户名: `root`
    - 密码: `1234`
    - 数据库名: `operator_online`

## 🧪 测试账号 (Verification)

系统初始化时已内置以下测试账号，可直接登录验证功能：

### 1. 管理员账号 (Admin)
- **用户名**: `admin`
- **密码**: `admin123`
- **权限**: 拥有系统最高权限，可访问仪表盘、报表（套餐/销售/财务）、员工管理、号码池管理等。

### 2. 员工账号 (User)
- **用户名**: `user1`
- **密码**: `123456`
- **权限**: 可办理新卡、查询已有业务、申请宽带、变更套餐、注销手机卡等。

## ✅ 基本验证方式 (Verification Methods)

### 验证系统是否正常运行
1.  **访问前端**: 打开浏览器访问 `http://localhost:3000`，应能看到登录页面。
2.  **登录测试**: 使用 `admin` 账号登录，应能成功跳转到管理员仪表盘，并能看到数据统计图表。
3.  **接口测试**: 浏览器访问 `http://localhost:8081/api/auth/captcha` (如果存在) 或查看前端网络请求，确认后端 API 响应状态码为 200。

### 常见功能测试路径
- **开卡流程**: 登录 `user1` -> 点击“手机卡办理” -> 选择套餐 -> 提交 -> 登录 `admin` (或自动通过) -> 查看订单状态。
- **报表查看**: 登录 `admin` -> 点击“数据报表” -> 查看“手机套餐报表”，确认日期选择器和图表显示正常。
- **销号测试**: 登录 `user1` -> 点击“手机卡注销” -> 提交 -> 验证号码是否回到号池（需管理员查看号池）。

## 📂 项目结构

```
.
├── backend/                # 后端源码 (Spring Boot)
│   ├── src/main/java/      # Java 代码
│   ├── src/main/resources/ # 配置文件和 Mapper XML
│   └── Dockerfile          # 后端构建文件
├── frontend/               # 前端源码 (Vue 3)
│   ├── src/pages/          # 页面组件
│   ├── src/api/            # 接口定义
│   └── Dockerfile          # 前端构建文件 (含 Nginx 配置)
├── docker-compose.yml      # 容器编排配置
├── full_system_test.py     # 全系统自动化测试脚本
├── db_update.sql           # 数据库更新脚本
└── README.md               # 项目说明文档
```

## 📝 常见问题 (FAQ)

- **Q: 启动后无法连接数据库？**
  - A: 请等待几秒钟，MySQL 初始化需要时间。如果长时间无法连接，请检查 `docker-compose logs mysql` 查看报错信息。
- **Q: 前端页面显示 Network Error？**
  - A: 确认后端容器 `operator-backend` 是否正常运行，且端口 `8081` 未被占用。
- **Q: 修改代码后如何生效？**
  - A: 重新执行 `docker-compose up -d --build` 即可重新构建并应用更改。
