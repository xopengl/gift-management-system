#!/bin/sh

# 红白事资金收支出管理系统 - Docker启动脚本
# 支持通过环境变量动态配置应用参数

set -e

# 颜色输出（如果在终端中）
if [ -t 1 ]; then
    RED='\033[0;31m'
    GREEN='\033[0;32m'
    YELLOW='\033[1;33m'
    BLUE='\033[0;34m'
    NC='\033[0m'
else
    RED=''
    GREEN=''
    YELLOW=''
    BLUE=''
    NC=''
fi

# 日志函数
log_info() {
    echo "${BLUE}[INFO]${NC} $1"
}

log_warn() {
    echo "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo "${RED}[ERROR]${NC} $1"
}

log_success() {
    echo "${GREEN}[SUCCESS]${NC} $1"
}

# 打印Banner
cat << "EOF"
╔═══════════════════════════════════════════════════════════════╗
║                                                               ║
║     红白事资金收支出管理系统 - Gift Management System         ║
║                                                               ║
║     Version: 1.0.0                                            ║
║                                                               ║
╚═══════════════════════════════════════════════════════════════╝
EOF

echo ""
log_info "启动时间: $(date '+%Y-%m-%d %H:%M:%S')"
log_info "Java版本: $(java -version 2>&1 | head -n 1)"
echo ""

# 配置参数（支持环境变量覆盖）
SERVER_PORT="${SERVER_PORT:-9090}"
SERVER_CONTEXT_PATH="${SERVER_CONTEXT_PATH:-/api}"
MYSQL_HOST="${MYSQL_HOST:-172.16.253.24}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_DATABASE="${MYSQL_DATABASE:-gift_management}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-QWEasd12#$}"
REDIS_HOST="${REDIS_HOST:-localhost}"
REDIS_PORT="${REDIS_PORT:-6379}"
LOG_LEVEL="${LOG_LEVEL:-INFO}"
JVM_OPTS="${JVM_OPTS:--Xms512m -Xmx1024m -XX:+UseG1GC}"
SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-prod}"

# 打印配置信息
log_info "========== 应用配置 =========="
log_info "服务器端口: $SERVER_PORT"
log_info "上下文路径: $SERVER_CONTEXT_PATH"
log_info "MySQL主机: $MYSQL_HOST:$MYSQL_PORT"
log_info "数据库名: $MYSQL_DATABASE"
log_info "Redis主机: $REDIS_HOST:$REDIS_PORT"
log_info "日志级别: $LOG_LEVEL"
log_info "激活的Profile: $SPRING_PROFILES_ACTIVE"
log_info "JVM参数: $JVM_OPTS"
echo ""

# 检查外部配置文件
if [ -f "/app/config/application.yml" ]; then
    log_info "检测到外部配置文件: /app/config/application.yml"
    EXTERNAL_CONFIG="--spring.config.location=classpath:/,/app/config/"
else
    log_info "使用默认配置（无外部配置文件）"
    EXTERNAL_CONFIG=""
fi

# 等待数据库就绪（使用bash内置功能检查端口）
if [ "$WAIT_FOR_DB" = "true" ]; then
    log_info "等待数据库连接..."
    for i in $(seq 1 30); do
        # 使用bash内置的/dev/tcp检查端口
        if timeout 2 bash -c "cat < /dev/null > /dev/tcp/$MYSQL_HOST/$MYSQL_PORT" 2>/dev/null; then
            log_success "数据库连接正常"
            break
        fi
        log_warn "等待数据库... ($i/30)"
        sleep 2
    done
fi

# 构建启动参数
JAVA_OPTS="$JVM_OPTS \
    -Djava.security.egd=file:/dev/./urandom \
    -Dspring.profiles.active=$SPRING_PROFILES_ACTIVE \
    -Dserver.port=$SERVER_PORT \
    -Dserver.servlet.context-path=$SERVER_CONTEXT_PATH \
    -Dspring.datasource.url=jdbc:mysql://$MYSQL_HOST:$MYSQL_PORT/$MYSQL_DATABASE?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true \
    -Dspring.datasource.username=$MYSQL_USER \
    -Dspring.datasource.password=$MYSQL_PASSWORD \
    -Dspring.redis.host=$REDIS_HOST \
    -Dspring.redis.port=$REDIS_PORT \
    -Dlogging.level.root=$LOG_LEVEL"

# 如果有外部配置，添加到参数
if [ -n "$EXTERNAL_CONFIG" ]; then
    JAVA_OPTS="$JAVA_OPTS $EXTERNAL_CONFIG"
fi

# 创建日志目录
mkdir -p /app/logs

log_info "========== 启动应用 =========="
log_info "启动命令: java $JAVA_OPTS -jar /app/gift-management.jar"
echo ""

# 启动应用
exec java $JAVA_OPTS \
    -jar /app/gift-management.jar \
    "$@"
