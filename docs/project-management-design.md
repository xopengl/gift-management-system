# 红白事项目化管理功能设计方案

## 1. 数据库设计

### 1.1 项目表 (project)

```sql
CREATE TABLE project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '项目ID',
    project_code VARCHAR(50) NOT NULL UNIQUE COMMENT '项目编码',
    project_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    project_type TINYINT NOT NULL COMMENT '项目类型: 1-红事, 2-白事',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    description TEXT COMMENT '项目描述',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-已归档, 1-进行中',
    archive_time DATETIME COMMENT '归档时间',
    archive_by VARCHAR(50) COMMENT '归档人',
    archive_reason VARCHAR(255) COMMENT '归档原因',
    created_by VARCHAR(50) COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by VARCHAR(50) COMMENT '更新人',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
    INDEX idx_status (status),
    INDEX idx_type (project_type),
    INDEX idx_code (project_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';
```

### 1.2 项目操作日志表 (project_operation_log)

```sql
CREATE TABLE project_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    operation_type VARCHAR(20) NOT NULL COMMENT '操作类型: ARCHIVE-归档, UNARCHIVE-撤回归档',
    operation_by VARCHAR(50) NOT NULL COMMENT '操作人',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    operation_ip VARCHAR(50) COMMENT '操作IP',
    reason VARCHAR(255) COMMENT '操作原因',
    INDEX idx_project_id (project_id),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目操作日志表';
```

### 1.3 修改现有表

#### 礼金收入表添加项目关联
```sql
ALTER TABLE gift_income ADD COLUMN project_id BIGINT COMMENT '所属项目ID' AFTER id;
ALTER TABLE gift_income ADD INDEX idx_project_id (project_id);
```

#### 办事支出表添加项目关联
```sql
ALTER TABLE expense ADD COLUMN project_id BIGINT COMMENT '所属项目ID' AFTER id;
ALTER TABLE expense ADD INDEX idx_project_id (project_id);
```

## 2. API接口设计

### 2.1 项目基础管理接口

| 接口 | 方法 | 描述 |
|------|------|------|
| /api/project | POST | 创建项目 |
| /api/project/{id} | PUT | 更新项目 |
| /api/project/{id} | DELETE | 删除项目 |
| /api/project/{id} | GET | 获取项目详情 |
| /api/project/page | GET | 分页查询项目列表 |
| /api/project/list | GET | 获取所有进行中项目列表 |

### 2.2 项目归档接口

| 接口 | 方法 | 描述 |
|------|------|------|
| /api/project/{id}/archive | POST | 归档项目（需管理员密码） |
| /api/project/{id}/unarchive | POST | 撤回归档（需管理员密码） |
| /api/project/{id}/logs | GET | 获取项目操作日志 |

### 2.3 项目统计接口

| 接口 | 方法 | 描述 |
|------|------|------|
| /api/project/{id}/statistics | GET | 获取项目财务统计 |
| /api/project/{id}/overview | GET | 获取项目概览数据 |

## 3. 核心业务逻辑

### 3.1 项目状态管理

```
项目生命周期:
创建 -> 进行中 -> 归档
            ↑________↓ (撤回归档)
```

**状态规则：**
- 进行中项目：可添加/修改/删除关联的礼金收入和支出记录
- 已归档项目：
  - 禁止添加新记录
  - 禁止修改现有记录
  - 禁止删除记录
  - 允许查看和导出数据
  - 允许撤回归档（需管理员密码）

### 3.2 归档操作安全机制

1. **密码验证**：归档和撤回归档需要输入管理员密码
2. **操作日志**：记录操作人、时间、IP、原因
3. **二次确认**：前端需要确认弹窗

### 3.3 数据隔离

- 所有礼金收入和支出记录必须关联到具体项目
- 统计报表按项目维度展示
- 导出功能支持按项目筛选

## 4. 前端设计

### 4.1 项目切换组件

在页面顶部添加项目选择器：
- 下拉选择当前项目
- 显示项目状态标签（进行中/已归档）
- 快捷跳转到项目管理

### 4.2 项目管理页面

**项目列表：**
- 表格展示：项目编码、名称、类型、起止日期、状态
- 操作按钮：编辑、归档/撤回归档、删除
- 筛选条件：状态、类型、日期范围

**项目创建/编辑弹窗：**
- 项目编码（自动生成或手动输入）
- 项目名称
- 项目类型（红事/白事）
- 起止日期
- 项目描述

**归档确认弹窗：**
- 显示项目信息
- 输入管理员密码
- 填写归档原因
- 确认按钮

### 4.3 项目概览仪表盘

展示当前项目的：
- 礼金收入总额和笔数
- 办事支出总额和笔数
- 收支结余
- 最近5条收入记录
- 最近5条支出记录
- 分类统计图表

## 5. 开发优先级

### 第一阶段（核心功能）
1. 数据库表创建
2. 项目基础CRUD接口
3. 项目归档功能
4. 前端项目切换组件
5. 前端项目管理页面

### 第二阶段（数据关联）
6. 修改礼金收入和支出表，添加project_id
7. 修改现有接口支持项目筛选
8. 修改前端页面传递project_id

### 第三阶段（完善功能）
9. 项目概览仪表盘
10. 按项目维度统计数据
11. 按项目导出数据
12. 操作日志功能

## 6. 验收标准

- [ ] 可以创建、编辑、删除项目
- [ ] 项目可以正确归档和撤回归档
- [ ] 归档项目禁止修改数据
- [ ] 所有财务记录关联到项目
- [ ] 统计和导出支持项目维度
- [ ] 操作日志完整记录
- [ ] 管理员密码验证有效
