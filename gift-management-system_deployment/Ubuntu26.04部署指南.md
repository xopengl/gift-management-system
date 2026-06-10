# 红白事资金收支出管理系统 - Ubuntu 26.04 + MySQL 9.7 部署指南

**版本**: v1.0.0  
**适配环境**: Ubuntu 26.04 + Docker + MySQL 9.7  
**最后更新**: 2026-05-24

---

## 📋 目录

1. [环境说明](#一环境说明)
2. [准备工作](#二准备工作)
3. [环境检查](#三环境检查)
4. [构建应用](#四构建应用)
5. [部署服务](#五部署服务)
6. [验证部署](#六验证部署)
7. [常见问题](#七常见问题)

---

## 一、环境说明

### 1.1 服务器环境

| 组件 | 版本 | 说明 |
|------|------|------|
| 操作系统 | Ubuntu 26.04 LTS | 服务器系统 |
| Docker | 26.x+ | 容器运行时 |
| Docker Compose | 2.26+ | 容器编排工具 |
| MySQL | 9.7 | 数据库 |
| Java | 17 | 后端运行环境 |
| Node.js | 18+ | 前端构建环境 |

### 1.2 服务器配置

| 参数 | 值 |
|------|-----|
| 服务器IP | 172.16.253.24 |
| 后端端口 | 9090 |
| 前端端口 | 80 |
| MySQL端口 | 3306 |
| 部署路径 | /data/gift_management |

### 1.3 MySQL 9.7 特性说明

相比MySQL 8.0，9.7版本有以下变化：
- 默认认证插件：`caching_sha2_password`
- 移除Query Cache（使用其他优化方式）
- 改进的JSON支持
- 增强的安全特性

---

## 二、准备工作

### 2.1 本地开发环境准备

**Windows环境安装**:

1. **Java 17**
   ```powershell
   # 下载地址
   https://adoptium.net/temurin/releases/?version=17
   
   # 验证安装
   java -version
   # 预期输出: openjdk version "17.0.x"
   ```

2. **Maven 3.9+**
   ```powershell
   # 下载地址
   https://maven.apache.org/download.cgi
   
   # 验证安装
   mvn -version
   # 预期输出: Apache Maven 3.9.x
   ```

3. **Node.js 18+**
   ```powershell
   # 下载地址
   https://nodejs.org/en/download/
   
   # 验证安装
   node --version
   npm --version
   # 预期输出: v18.x.x 和 10.x.x
   ```

### 2.2 服务器环境准备

**Ubuntu 26.04 服务器**:

```bash
# SSH登录服务器
ssh user@172.16.253.24

# 更新系统
sudo apt update && sudo apt upgrade -y

# 安装基础工具
sudo apt install -y curl wget vim net-tools
```

**安装Docker**:

```bash
# 安装Docker（Ubuntu 26.04）
curl -fsSL https://get.docker.com | sh

# 启动Docker服务
sudo systemctl start docker
sudo systemctl enable docker

# 添加用户到docker组（免sudo）
sudo usermod -aG docker $USER
newgrp docker

# 验证安装
docker --version
# 预期输出: Docker version 26.x.x
```

**安装Docker Compose**:

```bash
# 安装Docker Compose
sudo apt install -y docker-compose-plugin

# 验证安装
docker compose version
# 预期输出: Docker Compose version v2.26.x
```

---

## 三、环境检查

### 3.1 本地环境检查

```powershell
# 打开PowerShell，执行以下检查

# 1. 检查Java
java -version

# 2. 检查Maven
mvn -version

# 3. 检查Node.js
node --version
npm --version

# 4. 检查项目路径
ls D:\trae\gift-management-system
```

**✅ 预期结果**: 所有命令都显示版本号，没有报错

### 3.2 服务器环境检查

```bash
# SSH登录服务器
ssh user@172.16.253.24

# 检查Docker
docker --version
docker compose version

# 检查端口占用
sudo netstat -tuln | grep -E ':(80|3306|9090)'

# 预期结果：端口未被占用
```

---

## 四、构建应用

### 4.1 构建后端

```powershell
# 1. 进入后端目录
cd D:\trae\gift-management-system\backend

# 2. 清理并构建
mvn clean package -DskipTests

# 3. 等待构建完成（3-5分钟）
# 看到 BUILD SUCCESS 表示成功

# 4. 验证JAR包
ls D:\trae\gift-management-system\backend\target\gift-management-backend.jar

# 预期结果：文件大小 > 50MB

# 重构更新：
cd /data/gift_management/config
docker compose -f docker-compose-ubuntu26.yml stop backend
docker rm xxx

# 1. 清除缓存
docker builder prune -f
# docker system prune -af
docker rmi config-backend:latest 2>/dev/null || true

# 2. 重新构建
docker compose -f docker-compose-ubuntu26.yml build --no-cache backend

# 3. 重启
docker compose -f docker-compose-ubuntu26.yml up -d --force-recreate backend

# 4. 查看日志
docker logs -f gift-management-backend
```

### 4.2 构建前端

```powershell
# 1. 进入前端目录
cd D:\trae\gift-management-system\frontend

# 2. 安装依赖
npm install

# 3. 执行构建
npm run build

# 4. 验证构建产物
ls D:\trae\gift-management-system\frontend\dist\index.html

# 预期结果：index.html 文件存在

# 重构更新：
cd /data/gift_management/config
docker compose -f docker-compose-ubuntu26.yml stop frontend
docker rm xxx

# 0. 清除缓存
docker builder prune -f
docker rmi config-frontend:latest 2>/dev/null || true

# 1. 重新构建前端
docker compose -f docker-compose-ubuntu26.yml build --no-cache frontend

# 2. 重启前端
docker compose -f docker-compose-ubuntu26.yml up -d --force-recreate frontend

# 3. 查看日志
docker logs -f gift-management-frontend
```

### 4.3 复制到部署目录

```powershell
# 1. 复制后端JAR包
Copy-Item D:\trae\gift-management-system\backend\target\gift-management-backend.jar `
    D:\trae\gift-management-system\gift-management-system_deployment\backend\

# 2. 复制前端构建产物
Copy-Item -Recurse D:\trae\gift-management-system\frontend\dist\* `
    D:\trae\gift-management-system\gift-management-system_deployment\frontend\dist\

# 3. 验证文件
ls D:\trae\gift-management-system\gift-management-system_deployment\backend\
ls D:\trae\gift-management-system\gift-management-system_deployment\frontend\dist\
```

---

## 五、部署服务

### 5.1 上传部署文件到服务器

```powershell
# 1. 压缩部署文件
Compress-Archive -Path D:\trae\gift-management-system\gift-management-system_deployment\* `
    -DestinationPath D:\trae\gift-management-deployment.zip -Force

# 2. 上传到服务器（使用SCP）
scp D:\trae\gift-management-deployment.zip user@172.16.253.24:/tmp/

# 或者使用PSCP（PuTTY）
pscp -P 22 D:\trae\gift-management-deployment.zip user@172.16.253.24:/tmp/
```

### 5.2 在服务器上解压部署

```bash
# SSH登录服务器
ssh user@172.16.253.24

# 进入/tmp目录
cd /tmp

# 解压文件
unzip gift-management-deployment.zip

# 创建部署目录
sudo mkdir -p /data/gift_management

# 移动文件
sudo mv gift-management-system_deployment/* /data/gift_management/

# 设置权限
sudo chown -R $USER:$USER /data/gift_management

# 验证文件结构
ls -la /data/gift_management/
```

### 5.3 启动Docker服务

```bash
# 进入配置目录
cd /data/gift_management/config

# 启动所有服务（后台运行）
docker compose -f docker-compose-ubuntu26.yml up -d

# 查看启动状态
docker compose -f docker-compose-ubuntu26.yml ps

# 预期结果：
# NAME                      STATUS          PORTS
gift-management-mysql       Up 10 seconds   0.0.0.0:3306->3306/tcp
gift-management-backend     Up 8 seconds    0.0.0.0:9090->9090/tcp
gift-management-frontend    Up 8 seconds    0.0.0.0:80->80/tcp
```

### 5.4 查看日志

```bash
# 查看所有服务日志
docker compose -f docker-compose-ubuntu26.yml logs -f

# 只查看后端日志
docker logs -f gift-management-backend

# 只查看MySQL日志
docker logs -f gift-management-mysql

# 只查看前端日志
docker logs -f gift-management-frontend


```

---

## 六、验证部署

### 6.1 检查服务状态

```bash
# 检查端口监听
sudo netstat -tuln | grep -E ':(80|3306|9090)'

# 预期结果：
# tcp   0   0 0.0.0.0:80      0.0.0.0:*   LISTEN
# tcp   0   0 0.0.0.0:3306    0.0.0.0:*   LISTEN
# tcp   0   0 0.0.0.0:9090    0.0.0.0:*   LISTEN
```

### 6.2 访问前端页面

打开浏览器，访问：`http://172.16.253.24`

**✅ 预期结果**: 显示登录页面

### 6.3 测试登录

- 用户名：`admin`
- 密码：`admin123`

**✅ 预期结果**: 登录成功，进入系统首页

### 6.4 测试后端API

```bash
# 测试API接口
curl http://172.16.253.24:9090/api/gift-income/statistics/total

# 预期结果：
# {"code":200,"message":"success","data":{"totalIncome":0,"totalExpense":0,"balance":0}}
```

### 6.5 验证数据库

```bash
# 进入MySQL容器
docker exec -it gift-management-mysql mysql -u root -p

# 输入密码：QWEasd12#$

# 查看数据库
SHOW DATABASES;

# 使用数据库
USE gift_management;

# 查看表
SHOW TABLES;

# 查看默认用户
SELECT username, real_name FROM sys_user WHERE username = 'admin';

# 退出
EXIT;
```

---

## 七、常见问题

### 问题1：Docker容器无法启动

**症状**:
```
Error response from daemon: driver failed programming external connectivity
```

**解决**:
```bash
# 检查端口占用
sudo netstat -tuln | grep -E ':(80|3306|9090)'

# 停止占用服务
sudo systemctl stop mysql
sudo systemctl stop nginx

# 重启Docker
sudo systemctl restart docker

# 重新启动容器
cd /data/gift_management/config
docker compose -f docker-compose-ubuntu26.yml down
docker compose -f docker-compose-ubuntu26.yml up -d
```

### 问题2：MySQL 9.7 连接失败

**症状**:
```
Communications link failure
```

**解决**:
```bash
# 检查MySQL容器状态
docker ps | grep mysql

# 查看MySQL日志
docker logs gift-management-mysql

# 检查认证插件配置
docker exec -it gift-management-mysql mysql -u root -p -e "SELECT user, plugin FROM mysql.user;"

# 预期结果：plugin 应该是 caching_sha2_password
```

### 问题3：后端无法连接数据库

**症状**:
```
Connection refused
```

**解决**:
```bash
# 等待MySQL完全启动（首次启动需要30-60秒）
sleep 30

# 检查MySQL健康状态
docker inspect --format='{{.State.Health.Status}}' gift-management-mysql

# 预期结果：healthy

# 如果还是失败，重启后端
docker restart gift-management-backend
```

### 问题4：Maven构建失败

**症状**:
```
Could not transfer artifact
```

**解决**:
```powershell
# 配置Maven阿里云镜像
# 编辑 ~/.m2/settings.xml

<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <name>Aliyun Maven</name>
      <url>https://maven.aliyun.com/repository/public</url>
      <mirrorOf>central</mirrorOf>
    </mirror>
  </mirrors>
</settings>

# 重新构建
mvn clean package -DskipTests -U
```

### 问题5：npm install 失败

**症状**:
```
npm ERR! code ETIMEDOUT
```

**解决**:
```powershell
# 配置淘宝镜像
npm config set registry https://registry.npmmirror.com

# 清除缓存
npm cache clean --force

# 重新安装
npm install
```

---

## 八、日常维护

### 8.1 查看日志

```bash
# 所有服务日志
cd /data/gift_management/config
docker compose -f docker-compose-ubuntu26.yml logs -f

# 特定服务日志
docker logs -f gift-management-backend
docker logs -f gift-management-mysql
docker logs -f gift-management-frontend

docker logs gift-management-backend 2>&1 | grep -A 10 "ERROR"
```

### 8.2 重启服务

```bash
# 重启所有服务
cd /data/gift_management/config
docker compose -f docker-compose-ubuntu26.yml restart

# 重启特定服务
docker restart gift-management-backend
docker restart gift-management-mysql
```

### 8.3 停止服务

```bash
# 停止所有服务
cd /data/gift_management/config
docker compose -f docker-compose-ubuntu26.yml down

# 停止并删除数据卷（慎用！）
docker compose -f docker-compose-ubuntu26.yml down -v
```

### 8.4 备份数据

```bash
# 备份数据库
docker exec gift-management-mysql mysqldump -u root -pQWEasd12#$ gift_management > backup_$(date +%Y%m%d).sql

# 备份部署文件
cd /data
tar -czvf gift_management_backup_$(date +%Y%m%d).tar.gz gift_management/
```

---

## 九、配置文件说明

### 9.1 后端配置文件

**application-ubuntu26.yml**:
- 适配MySQL 9.7的连接参数
- 支持环境变量覆盖
- Ubuntu 26.04特定优化

### 9.2 Docker Compose配置

**docker-compose-ubuntu26.yml**:
- MySQL 9.7 服务配置
- Ubuntu 26.04 基础镜像
- 健康检查配置

### 9.3 MySQL配置

**mysql-ubuntu26.cnf**:
- MySQL 9.7 优化参数
- 字符集配置
- 性能调优

---

## 十、联系支持

如果在部署过程中遇到问题：

1. 查看日志文件定位问题
2. 参考本指南的"常见问题"章节
3. 检查配置文件是否正确
4. 确认服务器环境是否满足要求

---

**文档版本**: v1.0.0  
**适配环境**: Ubuntu 26.04 + Docker + MySQL 9.7  
**最后更新**: 2026-05-24
