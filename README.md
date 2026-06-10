# 红白事资金收支出管理系统

## 项目概述

本系统是一个专为农村红白喜事设计的资金管理平台，实现礼金收入、办事支出的全流程数字化管理，支持数据公示、统计分析和主题切换等功能。

## 技术架构

### 后端技术栈
- **Spring Boot 3.x** - 核心框架
- **MyBatis-Plus** - ORM框架
- **MySQL 8.0** - 数据库
- **JWT** - 身份认证
- **Maven** - 构建工具

### 前端技术栈
- **Vue 3** - 前端框架
- **TypeScript** - 类型系统
- **Element Plus** - UI组件库
- **ECharts** - 图表库
- **Pinia** - 状态管理
- **Vue Router** - 路由管理
- **Vite** - 构建工具

## 功能模块

### 1. 礼金收入管理
- 礼金记录的增删改查
- 支持按时间、姓名、关系、支付方式筛选
- 批量导入导出功能
- 实时统计今日/累计收入

### 2. 办事支出管理
- 支出记录的增删改查
- 农村办事场景支持（食材采购、一条龙服务等）
- 支出分类管理
- 供应商和发票信息管理

### 3. 数据公示
- 公开透明的收支明细展示
- 自动刷新功能（30秒间隔）
- 分类统计图表
- 无需登录即可查看

### 4. 统计报表
- 收支趋势分析
- 按关系/分类汇总统计
- 可视化图表展示
- 数据导出功能

### 5. 主题切换
- **喜庆红事主题** - 中国红+金色，适用于婚礼
- **肃穆白事主题** - 深灰蓝+银灰，适用于丧葬
- **典雅通用主题** - 靛蓝+翠绿+朱红，日常管理

## 项目结构

```
gift-management-system/
├── backend/                    # 后端项目
│   ├── src/main/java/
│   │   └── com/gift/management/
│   │       ├── config/         # 配置类
│   │       ├── controller/     # 控制器
│   │       ├── dto/            # 数据传输对象
│   │       ├── entity/         # 实体类
│   │       ├── mapper/         # 数据访问层
│   │       ├── service/        # 服务层
│   │       └── vo/             # 视图对象
│   ├── src/main/resources/
│   │   └── mapper/             # MyBatis映射文件
│   └── pom.xml                 # Maven配置
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── components/         # 公共组件
│   │   ├── router/             # 路由配置
│   │   ├── stores/             # Pinia状态管理
│   │   ├── styles/             # 样式文件
│   │   ├── types/              # TypeScript类型
│   │   ├── utils/              # 工具函数
│   │   └── views/              # 页面视图
│   ├── package.json
│   └── vite.config.ts
├── database/
│   └── init.sql                # 数据库初始化脚本
└── docs/
    └── 需求规格说明书.md        # 需求文档
```

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

### 后端启动

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将运行在 http://localhost:8080

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将运行在 http://localhost:3000

### 数据库初始化

1. 创建数据库：
```sql
CREATE DATABASE gift_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行初始化脚本：
```bash
mysql -u root -p gift_management < database/init.sql
```

### 默认账号
- 用户名：admin
- 密码：admin123

## 系统截图

（待补充）

## 开发计划

- [x] 需求分析与设计
- [x] 数据库设计
- [x] 后端框架搭建
- [x] 礼金收入管理模块
- [x] 办事支出管理模块
- [x] 用户权限管理模块
- [x] 数据公示模块
- [x] 前端框架搭建
- [x] 登录与主题切换
- [x] 礼金管理页面
- [x] 支出管理页面
- [x] 数据公示页面
- [x] 统计报表页面
- [ ] 数据导出功能
- [ ] 移动端适配
- [ ] 系统测试与优化

## 贡献指南

欢迎提交Issue和Pull Request。

## 许可证

MIT License
