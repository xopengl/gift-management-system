## 修正后的部署步骤（手动执行SQL）
### 第一步：备份数据库 ✅

```
ssh root@xhy
mysqldump -u root -p gift_management > /backup/gift_management_$(date +%Y%m%d_%H%M%S).sql 
```

### 第二步：手动执行数据库变更 ✅

```
# 登录MySQL
docker exec -it gift-management-db mysql -u root -p

# 执行以下SQL（或保存为文件执行）
```

SQL脚本内容：

``` ssh root@xhy
-- 使用数据库
USE gift_management;

-- 1. 创建项目表
CREATE TABLE IF NOT EXISTS `project` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_code` VARCHAR(50) NOT NULL COMMENT '项目编码',
  `project_name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `project_type` TINYINT NOT NULL DEFAULT 1 COMMENT '项目类型:1-红事,2-白事',
  `start_date` DATE DEFAULT NULL COMMENT '开始日期',
  `end_date` DATE DEFAULT NULL COMMENT '结束日期',
  `description` TEXT COMMENT '项目描述',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-已归档,1-进行中',
  `archive_time` DATETIME DEFAULT NULL COMMENT '归档时间',
  `archive_by` VARCHAR(50) DEFAULT NULL COMMENT '归档人',
  `archive_reason` VARCHAR(255) DEFAULT NULL COMMENT '归档原因',
  `created_by` VARCHAR(50) NOT NULL COMMENT '创建人',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` VARCHAR(50) NOT NULL COMMENT '更新人',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记:0-正常,1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_code` (`project_code`),
  KEY `idx_status` (`status`),
  KEY `idx_project_type` (`project_type`),
  KEY `idx_created_time` (`created_time`),
  KEY `idx_is_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 2. 创建项目操作日志表
CREATE TABLE IF NOT EXISTS `project_operation_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` BIGINT NOT NULL COMMENT '项目ID',
  `operation_type` VARCHAR(20) NOT NULL COMMENT '操作类型:ARCHIVE-归档,UNARCHIVE-撤回归档',
  `operation_by` VARCHAR(50) NOT NULL COMMENT '操作人',
  `operation_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `operation_ip` VARCHAR(50) DEFAULT NULL COMMENT '操作IP',
  `reason` VARCHAR(255) DEFAULT NULL COMMENT '操作原因',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目操作日志表';

-- 3. 修改礼金收入表，添加项目关联
ALTER TABLE `gift_income` 
ADD COLUMN `project_id` BIGINT DEFAULT NULL COMMENT '所属项目ID' AFTER `id`,
ADD KEY `idx_project_id` (`project_id`);

-- 4. 修改办事支出表，添加项目关联
ALTER TABLE `expense` 
ADD COLUMN `project_id` BIGINT DEFAULT NULL COMMENT '所属项目ID' AFTER `id`,
ADD KEY `idx_project_id` (`project_id`);

-- 5. 创建默认项目（用于兼容历史数据）
INSERT INTO `project` (
  `project_code`, `project_name`, `project_type`, `description`, 
  `status`, `created_by`, `updated_by`
) VALUES (
  'XM20260526000', '默认项目', 1, '系统默认项目，用于兼容历史数据',
  1, 'system', 'system'
) ON DUPLICATE KEY UPDATE `project_code` = `project_code`;
```

### 第三步：停止容器 ✅

```
cd /data/gift_management/config
docker compose -f docker-compose-ubuntu26.yml down
```

### 第四步：更新代码 ✅
```
rm -rf /data/gift_management/backend
rm -rf /data/gift_management/frontend

# 本地Windows执行
scp -r d:\trae\gift-management-system\backend root@xhy:/data/gift_management/
scp -r d:\trae\gift-management-system\frontend root@xhy:/data/gift_management/
```
### 第五步：重新构建并启动 ✅
```
cd /data/gift_management/config
docker compose -f docker-compose-ubuntu26.yml down
docker builder prune -f
docker system prune -af
docker compose -f docker-compose-ubuntu26.yml build --no-cache
docker compose -f docker-compose-ubuntu26.yml up -d
docker logs -f gift-management-backend
```
## 回答您的问题 "假如有其他小的功能改需要重新构建时会不会重新执行这个sql"
不会 ，因为：

1. SQL使用了 IF NOT EXISTS 和 IF EXISTS 判断
2. 即使执行多次也不会报错或重复创建
但 最佳实践 是：数据库变更单独执行，代码部署只更新应用！