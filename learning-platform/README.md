# 学习平台

一个基于Spring Boot和Vue的在线教育平台，提供课程管理、用户认证、学习进度跟踪等功能。

## 项目概述

学习平台是一个全功能的在线教育解决方案，旨在提供优质的在线学习体验。系统支持视频课程、文档教程和互动练习，提供讨论区、博客和问答功能以促进学习交流，并内置作业管理、小组协作、站内消息中心和 AI 辅助学习能力。

## 主要功能

- **用户管理**：注册、登录、个人信息管理
- **课程管理**：课程创建、编辑、分类管理
- **学习功能**：视频播放、文档阅读、学习进度跟踪
- **交互功能**：课程讨论、博客发布、问答互动
- **作业系统**：作业发布、提交和评分
- **小组协作**：学习小组创建和管理

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2.5
- Spring Security
- MyBatis Spring Boot Starter 3.0.3
- MySQL 8.0
- JWT 0.11.5 认证

### 前端
- Vue 3.3
- Vite 5
- Vue Router 4.2
- Pinia 2.1（状态管理）
- Element Plus 2.4
- Axios HTTP 客户端
- ECharts 5

## 项目结构

```
learning-platform/
├── backend/                   # 后端项目
│   ├── src/                   # 源代码
│   │   ├── main/
│   │   │   ├── java/com/learning/platform/
│   │   │   │   ├── config/    # 配置类
│   │   │   │   ├── controller/# 控制器
│   │   │   │   ├── mapper/    # MyBatis映射器
│   │   │   │   ├── model/     # 数据模型
│   │   │   │   ├── security/  # 安全相关
│   │   │   │   └── service/   # 服务层
│   │   │   └── resources/     # 资源文件
│   │   └── test/              # 测试代码
│   └── pom.xml                # Maven配置
├── frontend/                  # 前端项目
│   ├── public/                # 静态资源
│   ├── src/                   # 源代码
│   │   ├── api/               # API调用
│   │   ├── assets/            # 资源文件
│   │   ├── components/        # 组件
│   │   ├── router/            # 路由配置
│   │   ├── store/             # Pinia状态管理
│   │   └── views/             # 页面视图
│   └── package.json           # npm配置
├── 项目文档.md                 # 项目概述和架构文档
├── API文档.md                  # API接口文档
└── 部署文档.md                 # 部署指南
```

## 快速开始

### 后端启动

1. 确保安装了JDK 17和MySQL 8.0
2. 配置数据库
   ```sql
   CREATE DATABASE learning_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. 修改`application.properties`中的数据库连接信息
4. 执行以下命令启动后端
   ```bash
   cd learning-platform/backend
   mvn spring-boot:run
   ```

### 前端启动（Vite）

1. 确保安装了 Node.js 16+（推荐 18+）
2. 执行以下命令启动前端开发服务器
   ```bash
   cd learning-platform/frontend
   npm install
   npm run dev
   ```
3. 默认开发端口为 `http://localhost:3019`，通过 Vite 代理将 `/api` 与 `/ai` 请求转发到 `http://localhost:8081`

## 文档

- [项目文档](./项目文档.md) - 详细的项目架构和功能说明
- [API文档](./API文档.md) - 后端API接口文档
- [部署文档](./部署文档.md) - 生产环境部署指南

## 开发团队

- 后端开发：XXX
- 前端开发：XXX
- 项目管理：XXX

## 许可证

本项目采用MIT许可证 - 详见[LICENSE](LICENSE)文件 