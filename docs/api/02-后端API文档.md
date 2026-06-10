# 后端API文档

## 基础信息

- **基础URL**: `/api`
- **数据格式**: JSON
- **字符编码**: UTF-8
- **认证方式**: JWT Token (待实现)

## 通用响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 响应状态码

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 1. 认证管理

### 1.1 用户登录

**接口地址**: `POST /auth/login`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | string | 是 | 用户名 |
| password | string | 是 | 密码 |

**请求示例**:
```json
{
  "username": "admin",
  "password": "123456"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "user": {
      "id": 1,
      "username": "admin",
      "realName": "系统管理员"
    }
  }
}
```

### 1.2 用户登出

**接口地址**: `POST /auth/logout`

**响应示例**:
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

### 1.3 获取当前用户信息

**接口地址**: `GET /auth/user`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin",
    "realName": "系统管理员"
  }
}
```

---

## 2. 项目管理

### 2.1 创建项目

**接口地址**: `POST /project`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| projectName | string | 是 | 项目名称 |
| projectType | integer | 是 | 项目类型：1-红事，2-白事 |
| startDate | string | 否 | 开始日期（YYYY-MM-DD） |
| endDate | string | 否 | 结束日期（YYYY-MM-DD） |
| description | string | 否 | 项目描述 |

**请求示例**:
```json
{
  "projectName": "张府婚礼",
  "projectType": 1,
  "startDate": "2026-05-30",
  "endDate": "2026-05-30",
  "description": "张府婚礼"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "projectCode": "XM20260527001",
    "projectName": "张府婚礼",
    "projectType": 1,
    "startDate": "2026-05-30",
    "endDate": "2026-05-30",
    "description": "张府婚礼",
    "status": 1,
    "createdBy": "admin",
    "createdTime": "2026-05-27T11:39:55"
  }
}
```

### 2.2 更新项目

**接口地址**: `PUT /project/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 项目ID |

**请求参数**: 同创建项目

**响应示例**: 同创建项目

### 2.3 删除项目

**接口地址**: `DELETE /project/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 项目ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 2.4 根据ID查询项目

**接口地址**: `GET /project/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 项目ID |

**响应示例**: 同创建项目

### 2.5 分页查询项目列表

**接口地址**: `GET /project/page`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| current | integer | 否 | 当前页码，默认1 |
| size | integer | 否 | 每页大小，默认20 |
| status | integer | 否 | 状态：0-已归档，1-进行中 |
| projectType | integer | 否 | 项目类型：1-红事，2-白事 |
| keyword | string | 否 | 关键词搜索（项目名称/编码） |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [...],
    "total": 10,
    "size": 20,
    "current": 1,
    "pages": 1
  }
}
```

### 2.6 查询所有进行中项目

**接口地址**: `GET /project/list/active`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "projectCode": "XM20260527001",
      "projectName": "张府婚礼",
      "projectType": 1,
      "status": 1
    }
  ]
}
```

### 2.7 归档项目

**接口地址**: `POST /project/{id}/archive`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 项目ID |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| reason | string | 否 | 归档原因 |

**响应示例**:
```json
{
  "code": 200,
  "message": "归档成功",
  "data": null
}
```

### 2.8 撤回归档

**接口地址**: `POST /project/{id}/unarchive`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 项目ID |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| reason | string | 否 | 撤回归档原因 |

**响应示例**:
```json
{
  "code": 200,
  "message": "撤回归档成功",
  "data": null
}
```

### 2.9 获取项目概览

**接口地址**: `GET /project/{id}/overview`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 项目ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "project": {...},
    "totalIncome": 10000.00,
    "incomeCount": 50,
    "totalExpense": 5000.00,
    "expenseCount": 20,
    "balance": 5000.00,
    "recentIncomes": [...],
    "recentExpenses": [...]
  }
}
```

---

## 3. 礼金收入管理

### 3.1 新增礼金收入

**接口地址**: `POST /gift-income`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| projectId | long | 否 | 所属项目ID |
| recordTime | string | 是 | 记录时间（YYYY-MM-DD HH:mm:ss） |
| guestName | string | 是 | 客人姓名 |
| relationship | string | 是 | 与主人关系 |
| amount | decimal | 是 | 礼金金额 |
| paymentType | integer | 是 | 支付方式：1-现金，2-转账，3-其他 |
| receiver | string | 是 | 收礼人 |
| remark | string | 否 | 备注 |

**请求示例**:
```json
{
  "projectId": 1,
  "recordTime": "2026-05-27 11:23:00",
  "guestName": "邻居一",
  "relationship": "邻居",
  "amount": 200.00,
  "paymentType": 1,
  "receiver": "收款员",
  "remark": ""
}
```

### 3.2 更新礼金收入

**接口地址**: `PUT /gift-income/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 记录ID |

**请求参数**: 同新增

### 3.3 删除礼金收入

**接口地址**: `DELETE /gift-income/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 记录ID |

### 3.4 分页查询礼金收入

**接口地址**: `GET /gift-income/page`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| current | integer | 否 | 当前页码，默认1 |
| size | integer | 否 | 每页大小，默认20 |
| startDate | string | 否 | 开始日期（YYYY-MM-DD） |
| endDate | string | 否 | 结束日期（YYYY-MM-DD） |
| guestName | string | 否 | 客人姓名（模糊查询） |
| relationship | string | 否 | 关系 |
| paymentType | integer | 否 | 支付方式 |
| receiver | string | 否 | 收礼人 |
| projectId | long | 否 | 项目ID |

### 3.5 导出礼金收入Excel

**接口地址**: `GET /gift-income/export`

**查询参数**: 同分页查询

**响应**: 文件流（Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet）

### 3.6 按支付方式统计

**接口地址**: `GET /gift-income/statistics/payment-type`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| projectId | long | 否 | 项目ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "paymentType": 1, "paymentTypeName": "现金", "count": 30, "amount": 5000.00 },
    { "paymentType": 2, "paymentTypeName": "转账", "count": 20, "amount": 3000.00 }
  ]
}
```

### 3.7 按关系统计

**接口地址**: `GET /gift-income/statistics/relationship`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| projectId | long | 否 | 项目ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "relationship": "亲戚", "count": 20, "amount": 8000.00 },
    { "relationship": "朋友", "count": 15, "amount": 3000.00 }
  ]
}
```

### 3.8 获取今日收入统计

**接口地址**: `GET /gift-income/statistics/today`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "count": 10,
    "amount": 2000.00
  }
}
```

### 3.9 获取最近收入记录

**接口地址**: `GET /gift-income/recent`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| limit | integer | 否 | 记录数量，默认5 |
| projectId | long | 否 | 项目ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "guestName": "邻居一",
      "amount": 200.00,
      "recordTime": "2026-05-27 11:23:00"
    }
  ]
}
```

---

## 4. 办事支出管理

### 4.1 新增支出

**接口地址**: `POST /expense`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| projectId | long | 否 | 所属项目ID |
| expenseTime | string | 是 | 支出时间（YYYY-MM-DD HH:mm:ss） |
| amount | decimal | 是 | 支出金额 |
| purpose | string | 是 | 支出用途 |
| categoryId | long | 否 | 分类ID |
| payee | string | 是 | 领用人 |
| remark | string | 否 | 备注 |

**请求示例**:
```json
{
  "projectId": 1,
  "expenseTime": "2026-05-27 11:24:00",
  "amount": 240.00,
  "purpose": "买烟",
  "categoryId": 1,
  "payee": "采购员",
  "remark": "支付宝，2条烟"
}
```

### 4.2 更新支出

**接口地址**: `PUT /expense/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 记录ID |

**请求参数**: 同新增

### 4.3 删除支出

**接口地址**: `DELETE /expense/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 记录ID |

### 4.4 分页查询支出

**接口地址**: `GET /expense/page`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| current | integer | 否 | 当前页码，默认1 |
| size | integer | 否 | 每页大小，默认20 |
| startDate | string | 否 | 开始日期（YYYY-MM-DD） |
| endDate | string | 否 | 结束日期（YYYY-MM-DD） |
| purpose | string | 否 | 用途（模糊查询） |
| categoryId | long | 否 | 分类ID |
| payee | string | 否 | 领用人 |
| projectId | long | 否 | 项目ID |

### 4.5 导出支出Excel

**接口地址**: `GET /expense/export`

**查询参数**: 同分页查询

**响应**: 文件流

### 4.6 按分类统计

**接口地址**: `GET /expense/statistics/category`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| projectId | long | 否 | 项目ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "categoryId": 1, "categoryName": "酒水饮料", "count": 10, "amount": 2000.00 },
    { "categoryId": 2, "categoryName": "糖果礼品", "count": 5, "amount": 1000.00 }
  ]
}
```

### 4.7 获取今日支出统计

**接口地址**: `GET /expense/statistics/today`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "count": 5,
    "amount": 1000.00
  }
}
```

### 4.8 获取最近支出记录

**接口地址**: `GET /expense/recent`

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| limit | integer | 否 | 记录数量，默认5 |
| projectId | long | 否 | 项目ID |

---

## 5. 支出分类管理

### 5.1 新增分类

**接口地址**: `POST /expense-category`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| categoryName | string | 是 | 分类名称 |
| sort | integer | 否 | 排序号 |

### 5.2 更新分类

**接口地址**: `PUT /expense-category/{id}`

### 5.3 删除分类

**接口地址**: `DELETE /expense-category/{id}`

### 5.4 查询所有分类

**接口地址**: `GET /expense-category/list`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    { "id": 1, "categoryName": "酒水饮料", "sort": 1 },
    { "id": 2, "categoryName": "糖果礼品", "sort": 2 }
  ]
}
```

---

## 6. 系统配置

### 6.1 获取系统配置

**接口地址**: `GET /config`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "systemName": "红白事资金收支出管理系统",
    "version": "1.0.0"
  }
}
```

### 6.2 更新系统配置

**接口地址**: `PUT /config`

---

## 附录：数据字典

### 项目类型

| 值 | 说明 |
|----|------|
| 1 | 红事（喜庆） |
| 2 | 白事（丧葬） |

### 项目状态

| 值 | 说明 |
|----|------|
| 0 | 已归档 |
| 1 | 进行中 |

### 支付方式

| 值 | 说明 |
|----|------|
| 1 | 现金 |
| 2 | 转账 |
| 3 | 其他 |

### 操作类型

| 值 | 说明 |
|----|------|
| 1 | 创建 |
| 2 | 更新 |
| 3 | 删除 |
| 4 | 归档 |
| 5 | 撤回归档 |

---

**文档版本**: v1.0.0  
**最后更新**: 2026-05-27
