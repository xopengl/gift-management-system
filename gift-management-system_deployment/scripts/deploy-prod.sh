#!/bin/bash

# 红白事资金收支出管理系统 - 生产环境部署脚本
# 服务器：172.16.253.24
# 部署路径：/data/gift_management

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 配置参数
SERVER_IP="172.16.253.24"
SERVER_PORT="9090"
DEPLOY_PATH="/data/gift_management"
MYSQL_PORT="3306"
MYSQL_DATABASE="gift_management"
MYSQL_USER="root"
MYSQL_PASSWORD="QWEasd12#\$"

# 日志文件
LOG_FILE="/var/log/gift-management-deploy.log"

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1" | tee -a $LOG_FILE
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1" | tee -a $LOG_FILE
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1" | tee -a $LOG_FILE
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1" | tee -a $LOG_FILE
}

# 检查环境
check_environment() {
    log_info "开始检查部署环境..."
    
    # 检查Docker
    if ! command -v docker &> /dev/null; then
        log_error "Docker未安装，请先安装Docker"
        exit 1
    fi
    log_info "Docker版本: $(docker --version)"
    
    # 检查Docker Compose
    if ! command -v docker-compose &> /dev/null; then
        log_error "Docker Compose未安装，请先安装Docker Compose"
        exit 1
    fi
    log_info "Docker Compose版本: $(docker-compose --version)"
    
    # 检查端口占用
    log_info "检查端口占用情况..."
    for port in 80 $SERVER_PORT; do
        if netstat -tuln 2>/dev/null | grep -q ":$port "; then
            log_warn "端口 $port 已被占用"
        else
            log_info "端口 $port 可用"
        fi
    done
    
    # 检查MySQL连接
    log_info "检查MySQL连接..."
    if mysql -h $SERVER_IP -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD -e "SELECT 1;" > /dev/null 2>&1; then
        log_success "MySQL连接正常"
    else
        log_error "无法连接到MySQL，请检查数据库配置"
        exit 1
    fi
    
    log_success "环境检查完成"
}

# 创建部署目录
setup_directories() {
    log_info "创建部署目录..."
    
    # 创建主目录
    sudo mkdir -p $DEPLOY_PATH
    sudo mkdir -p $DEPLOY_PATH/{backend,frontend,database,config,scripts,logs}
    sudo mkdir -p $DEPLOY_PATH/logs/{backend,nginx,mysql}
    sudo mkdir -p $DEPLOY_PATH/frontend/dist
    
    # 设置权限
    sudo chmod -R 755 $DEPLOY_PATH
    sudo chown -R $USER:$USER $DEPLOY_PATH
    
    log_success "部署目录创建完成: $DEPLOY_PATH"
}

# 部署后端
deploy_backend() {
    log_info "部署后端服务..."
    
    # 检查JAR包
    if [ ! -f "$DEPLOY_PATH/backend/gift-management-backend.jar" ]; then
        log_error "后端JAR包不存在: $DEPLOY_PATH/backend/gift-management-backend.jar"
        exit 1
    fi
    
    # 复制配置文件
    cp $DEPLOY_PATH/config/application-prod.yml $DEPLOY_PATH/config/application.yml
    
    log_success "后端部署准备完成"
}

# 部署前端
deploy_frontend() {
    log_info "部署前端服务..."
    
    # 检查前端资源
    if [ ! -f "$DEPLOY_PATH/frontend/dist/index.html" ]; then
        log_error "前端资源不存在: $DEPLOY_PATH/frontend/dist/index.html"
        exit 1
    fi
    
    log_success "前端部署准备完成"
}

# 初始化数据库
init_database() {
    log_info "初始化数据库..."
    
    # 检查数据库是否存在
    DB_EXISTS=$(mysql -h $SERVER_IP -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD -e "SHOW DATABASES LIKE '$MYSQL_DATABASE';" 2>/dev/null | grep -c $MYSQL_DATABASE)
    
    if [ $DB_EXISTS -eq 0 ]; then
        log_info "创建数据库 $MYSQL_DATABASE..."
        mysql -h $SERVER_IP -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD -e "CREATE DATABASE $MYSQL_DATABASE CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    fi
    
    # 执行初始化脚本
    log_info "执行数据库初始化脚本..."
    mysql -h $SERVER_IP -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE < $DEPLOY_PATH/database/init_database_v1.0.0.sql
    
    log_success "数据库初始化完成"
}

# 启动服务
start_services() {
    log_info "启动服务..."
    
    cd $DEPLOY_PATH/config
    
    # 停止现有服务
    docker-compose -f docker-compose-prod.yml down 2>/dev/null || true
    
    # 启动服务
    docker-compose -f docker-compose-prod.yml up -d
    
    # 等待服务启动
    log_info "等待服务启动..."
    sleep 15
    
    # 检查服务状态
    docker-compose -f docker-compose-prod.yml ps
    
    log_success "服务启动完成"
}

# 验证部署
verify_deployment() {
    log_info "验证部署..."
    
    # 测试前端访问
    if curl -s -o /dev/null -w "%{http_code}" http://$SERVER_IP | grep -q "200"; then
        log_success "前端页面访问正常: http://$SERVER_IP"
    else
        log_error "前端页面访问失败"
    fi
    
    # 测试后端API
    if curl -s -o /dev/null -w "%{http_code}" http://$SERVER_IP:$SERVER_PORT/api/gift-income/statistics/total | grep -q "200"; then
        log_success "后端API接口正常: http://$SERVER_IP:$SERVER_PORT/api"
    else
        log_error "后端API接口异常"
    fi
    
    log_success "部署验证完成"
}

# 显示部署信息
show_deployment_info() {
    echo ""
    echo "========================================"
    echo "  部署成功！"
    echo "========================================"
    echo ""
    echo "访问地址:"
    echo "  - 前端页面: http://$SERVER_IP"
    echo "  - 后端API: http://$SERVER_IP:$SERVER_PORT/api"
    echo ""
    echo "数据库信息:"
    echo "  - 主机: $SERVER_IP:$MYSQL_PORT"
    echo "  - 数据库: $MYSQL_DATABASE"
    echo "  - 用户名: $MYSQL_USER"
    echo ""
    echo "默认账号:"
    echo "  - 用户名: admin"
    echo "  - 密码: admin123"
    echo ""
    echo "管理命令:"
    echo "  - 查看日志: cd $DEPLOY_PATH/config && docker-compose -f docker-compose-prod.yml logs -f"
    echo "  - 停止服务: cd $DEPLOY_PATH/config && docker-compose -f docker-compose-prod.yml down"
    echo "  - 重启服务: cd $DEPLOY_PATH/config && docker-compose -f docker-compose-prod.yml restart"
    echo ""
    echo "日志文件: $LOG_FILE"
    echo "========================================"
}

# 主函数
main() {
    echo "========================================"
    echo "  红白事资金收支出管理系统 - 生产环境部署"
    echo "  服务器: $SERVER_IP"
    echo "========================================"
    echo ""
    
    START_TIME=$(date +%s)
    
    check_environment
    setup_directories
    deploy_backend
    deploy_frontend
    init_database
    start_services
    verify_deployment
    
    END_TIME=$(date +%s)
    DURATION=$((END_TIME - START_TIME))
    
    log_success "部署完成，耗时: ${DURATION}秒"
    show_deployment_info
}

# 执行主函数
main "$@"
