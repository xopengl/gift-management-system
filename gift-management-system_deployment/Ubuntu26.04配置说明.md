# Ubuntu 26.04 + MySQL 9.7 配置说明

## 一、配置文件清单

| 文件名 | 路径 | 说明 |
|--------|------|------|
| Dockerfile.backend-ubuntu26 | config/ | Ubuntu 26.04 后端Dockerfile |
| docker-compose-ubuntu26.yml | config/ | Docker Compose配置 |
| application-ubuntu26.yml | backend/src/main/resources/ | Spring Boot配置 |
| mysql-ubuntu26.cnf | config/ | MySQL 9.7配置文件 |
| check-env-ubuntu26.sh | scripts/ | 环境检查脚本 |
| Ubuntu26.04部署指南.md | gift-management-system_deployment/ | 详细部署文档 |

---

## 二、关键配置变更说明

### 2.1 MySQL 9.7 适配

#### 认证插件变更
```yaml
# MySQL 9.7 默认使用 caching_sha2_password
spring:
  datasource:
    url: jdbc:mysql://...?allowPublicKeyRetrieval=true&useInformationSchema=true
```

#### 移除Query Cache
MySQL 9.7 已移除Query Cache，改用：
- 连接池优化（HikariCP）
- 应用层缓存（Redis）
- 数据库索引优化

### 2.2 Ubuntu 26.04 适配

#### 基础镜像
```dockerfile
# 使用 Ubuntu 26.04 官方镜像
FROM ubuntu:26.04

# 安装OpenJDK 17
RUN apt-get update && apt-get install -y openjdk-17-jre
```

#### 时区和语言设置
```dockerfile
ENV TZ=Asia/Shanghai \
    LANG=zh_CN.UTF-8 \
    LANGUAGE=zh_CN:zh \
    LC_ALL=zh_CN.UTF-8

RUN locale-gen zh_CN.UTF-8
```

---

## 三、部署参数说明

### 3.1 环境变量

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| SERVER_PORT | 9090 | 后端服务端口 |
| MYSQL_HOST | 172.16.253.24 | MySQL服务器地址 |
| MYSQL_PORT | 3306 | MySQL端口 |
| MYSQL_DATABASE | gift_management | 数据库名 |
| MYSQL_USER | root | 数据库用户名 |
| MYSQL_PASSWORD | QWEasd12#$ | 数据库密码 |
| MYSQL_VERSION | 9.7 | MySQL版本标识 |
| REDIS_HOST | localhost | Redis地址 |
| REDIS_PORT | 6379 | Redis端口 |
| JVM_OPTS | -Xms512m -Xmx1024m | JVM参数 |
| SPRING_PROFILES_ACTIVE | ubuntu26 | Spring配置文件 |

### 3.2 Docker Compose服务

| 服务名 | 镜像 | 端口 | 说明 |
|--------|------|------|------|
| mysql | mysql:9.7 | 3306 | MySQL 9.7数据库 |
| backend | 自定义构建 | 9090 | Spring Boot后端 |
| frontend | 自定义构建 | 80 | Nginx前端 |
| redis | redis:7-alpine | 6379 | Redis缓存（可选） |

---

## 四、快速部署命令

### 4.1 一键检查环境

```bash
# 在Ubuntu 26.04服务器上执行
chmod +x /data/gift_management/scripts/check-env-ubuntu26.sh
./scripts/check-env-ubuntu26.sh
```

### 4.2 一键部署

```bash
# 进入配置目录
cd /data/gift_management/config

# 启动所有服务
docker compose -f docker-compose-ubuntu26.yml up -d

# 查看状态
docker compose -f docker-compose-ubuntu26.yml ps
```

### 4.3 查看日志

```bash
# 所有服务日志
docker compose -f docker-compose-ubuntu26.yml logs -f

# 后端日志
docker logs -f gift-management-backend

# MySQL日志
docker logs -f gift-management-mysql
```

---

## 五、MySQL 9.7 注意事项

### 5.1 认证方式

MySQL 9.7 默认使用 `caching_sha2_password` 认证插件，如果客户端连接失败：

```sql
-- 查看用户认证方式
SELECT user, host, plugin FROM mysql.user;

-- 如果需要，可以修改认证方式（不推荐）
ALTER USER 'root'@'%' IDENTIFIED WITH mysql_native_password BY 'QWEasd12#$';
FLUSH PRIVILEGES;
```

### 5.2 连接参数

JDBC连接字符串必须包含：
- `allowPublicKeyRetrieval=true` - 允许公钥检索
- `useInformationSchema=true` - 使用信息模式
- `nullCatalogMeansCurrent=true` - 空目录表示当前

### 5.3 性能优化

相比MySQL 8.0，9.7版本：
- 移除了Query Cache（使用连接池优化代替）
- 改进了InnoDB性能
- 增强了JSON支持

---

## 六、Ubuntu 26.04 注意事项

### 6.1 系统服务管理

```bash
# 使用systemctl管理服务
sudo systemctl start docker
sudo systemctl enable docker
sudo systemctl status docker
```

### 6.2 防火墙配置

```bash
# 检查防火墙状态
sudo ufw status

# 开放必要端口
sudo ufw allow 80/tcp
sudo ufw allow 9090/tcp
sudo ufw allow 3306/tcp

# 启用防火墙
sudo ufw enable
```

### 6.3 时区设置

```bash
# 设置时区为上海
sudo timedatectl set-timezone Asia/Shanghai

# 验证时区
timedatectl status
```

---

## 七、故障排查

### 7.1 容器启动失败

```bash
# 查看容器日志
docker logs gift-management-backend
docker logs gift-management-mysql

# 检查容器状态
docker ps -a
docker inspect gift-management-backend
```

### 7.2 数据库连接问题

```bash
# 进入MySQL容器
docker exec -it gift-management-mysql mysql -u root -p

# 检查用户权限
SELECT user, host FROM mysql.user;
SHOW GRANTS FOR 'root'@'%';
```

### 7.3 网络问题

```bash
# 检查网络
docker network ls
docker network inspect gift-management-network

# 测试容器间通信
docker exec gift-management-backend ping gift-management-mysql
```

---

## 八、升级说明

### 从其他版本升级

1. **备份数据**
   ```bash
   docker exec gift-management-mysql mysqldump -u root -p gift_management > backup.sql
   ```

2. **停止旧服务**
   ```bash
   docker compose -f docker-compose-old.yml down
   ```

3. **部署新版本**
   ```bash
   docker compose -f docker-compose-ubuntu26.yml up -d
   ```

4. **恢复数据**
   ```bash
   docker exec -i gift-management-mysql mysql -u root -p gift_management < backup.sql
   ```

---

## 九、联系支持

如有问题，请参考：
1. Ubuntu26.04部署指南.md - 详细部署步骤
2. 详细部署操作手册.md - 通用部署说明
3. 本配置说明文档
