# 后端部署目录

## 文件说明

此目录用于存放后端应用部署文件。

## 必需文件

1. **gift-management-backend.jar** - 后端Spring Boot应用JAR包
   - 来源：通过 `mvn clean package` 构建生成
   - 路径：`backend/target/gift-management-backend.jar`
   - 部署前请确保JAR包已正确构建

2. **Dockerfile.backend** - Docker构建文件（已在config目录提供）

## 部署步骤

### 方式一：直接放置JAR包

```bash
# 将构建好的JAR包复制到此目录
cp /path/to/gift-management-backend.jar .

# 设置文件权限
chmod 644 gift-management-backend.jar
```

### 方式二：使用Docker构建

```bash
# 从项目根目录构建
cd /path/to/gift-management-system/backend
mvn clean package -DskipTests

# 复制JAR包到部署目录
cp target/gift-management-backend.jar /opt/gift-management-system_deployment/backend/
```

## 验证JAR包

```bash
# 检查JAR包是否存在
ls -lh gift-management-backend.jar

# 验证JAR包完整性
jar tf gift-management-backend.jar | head -20

# 测试启动（可选）
java -jar gift-management-backend.jar --spring.profiles.active=dev
```

## 注意事项

1. JAR包大小通常在50-100MB之间
2. 确保JAR包包含所有依赖（使用spring-boot-maven-plugin打包）
3. 生产环境建议使用Docker部署
