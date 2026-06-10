#!/bin/bash

# 红白事资金收支出管理系统 - 部署脚本
# 适用于Ubuntu 24.04 Server

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 项目配置
PROJECT_NAME="gift-management-system"
DEPLOY_DIR="/opt/${PROJECT_NAME}_deployment"
BACKUP_DIR="/opt/backups"
LOG_FILE="/var/log/gift-management-deploy.log"

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1" | tee -a $LOG_FILE
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1" | tee -a $LOG_FILE
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1" | tee -a $LOG_FILE
}

# 检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        log_error "$1 未安装，请先安装"
        exit 1
    fi
}

# 环境检查
check_environment() {
    log_info "开始检查部署环境..."
    
    # 检查Docker
    check_command docker
    DOCKER_VERSION=$(docker --version)
    log_info "Docker版本: $DOCKER_VERSION"
    
    # 检查Docker Compose
    check_command docker-compose
    COMPOSE_VERSION=$(docker-compose --version)
    log_info "Docker Compose版本: $COMPOSE_VERSION"
    
    # 检查MySQL（如果使用外部MySQL）
    if command -v mysql &> /dev/null; then
        MYSQL_VERSION=$(mysql --version)
        log_info "MySQL版本: $MYSQL_VERSION"
    else
        log_warn "未检测到MySQL客户端，将使用Docker部署MySQL"
    fi
    
    # 检查端口占用
    log_info "检查端口占用情况..."
    for port in 80 8080 3306; do
        if netstat -tuln | grep -q ":$port "; then
            log_warn "端口 $port 已被占用"
        else
            log_info "端口 $port 可用"
        fi
    done
    
    log_info "环境检查完成"
}

# 创建部署目录
setup_directories() {
    log_info "创建部署目录..."
    
    # 创建主目录
    sudo mkdir -p $DEPLOY_DIR
    sudo mkdir -p $DEPLOY_DIR/{frontend,backend,database,config,scripts,logs}
    sudo mkdir -p $DEPLOY_DIR/logs/{backend,nginx,mysql}
    sudo mkdir -p $BACKUP_DIR
    
    # 设置权限
    sudo chmod -R 755 $DEPLOY_DIR
    sudo chown -R $USER:$USER $DEPLOY_DIR
    
    log_info "部署目录创建完成: $DEPLOY_DIR"
}

# 备份现有部署
backup_deployment() {
    if [ -d "$DEPLOY_DIR" ] && [ "$(ls -A $DEPLOY_DIR)" ]; then
        BACKUP_NAME="backup_$(date +%Y%m%d_%H%M%S).tar.gz"
        log_info "备份现有部署到 $BACKUP_DIR/$BACKUP_NAME"
        sudo tar -czf $BACKUP_DIR/$BACKUP_NAME -C $(dirname $DEPLOY_DIR) $(basename $DEPLOY_DIR)
        log_info "备份完成"
    fi
}

# 部署应用
deploy_application() {
    log_info "开始部署应用..."
    
    cd $DEPLOY_DIR
    
    # 加载环境变量
    if [ -f ".env" ]; then
        log_info "加载环境变量..."
        source .env
    fi
    
    # 停止现有服务
    log_info "停止现有服务..."
    docker-compose down --remove-orphans 2>/dev/null || true
    
    # 拉取最新镜像（如果使用镜像仓库）
    # docker-compose pull
    
    # 构建并启动服务
    log_info "构建并启动服务..."
    docker-compose up -d --build
    
    # 等待服务启动
    log_info "等待服务启动..."
    sleep 10
    
    # 检查服务状态
    log_info "检查服务状态..."
    docker-compose ps
    
    log_info "应用部署完成"
}

# 初始化数据库
init_database() {
    log_info "初始化数据库..."
    
    # 等待MySQL启动
    log_info "等待MySQL启动..."
    sleep 15
    
    # 检查MySQL是否就绪
    MAX_RETRIES=30
    RETRY_COUNT=0
    
    while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
        if docker-compose exec -T mysql mysqladmin ping -h localhost -u root -p${MYSQL_ROOT_PASSWORD:-root123} --silent; then
            log_info "MySQL已就绪"
            break
        fi
        RETRY_COUNT=$((RETRY_COUNT + 1))
        log_warn "等待MySQL启动... ($RETRY_COUNT/$MAX_RETRIES)"
        sleep 5
    done
    
    if [ $RETRY_COUNT -eq $MAX_RETRIES ]; then
        log_error "MySQL启动超时"
        exit 1
    fi
    
    log_info "数据库初始化完成"
}

# 验证部署
verify_deployment() {
    log_info "开始验证部署..."
    
    # 检查容器状态
    log_info "检查容器状态..."
    docker-compose ps
    
    # 测试前端访问
    log_info "测试前端页面访问..."
    if curl -s -o /dev/null -w "%{http_code}" http://localhost | grep -q "200"; then
        log_info "前端页面访问正常"
    else
        log_error "前端页面访问失败"
    fi
    
    # 测试后端API
    log_info "测试后端API接口..."
    if curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/actuator/health | grep -q "200"; then
        log_info "后端API接口正常"
    else
        log_warn "后端健康检查接口未响应（可能未配置actuator）"
    fi
    
    # 测试数据库连接
    log_info "测试数据库连接..."
    if docker-compose exec -T mysql mysql -u root -p${MYSQL_ROOT_PASSWORD:-root123} -e "SELECT 1;" gift_management > /dev/null 2>&1; then
        log_info "数据库连接正常"
    else
        log_error "数据库连接失败"
    fi
    
    log_info "部署验证完成"
}

# 显示部署信息
show_deployment_info() {
    echo ""
    echo "========================================"
    echo "  部署成功！"
    echo "========================================"
    echo ""
    echo "访问地址:"
    echo "  - 前端页面: http://$(hostname -I | awk '{print $1}')"
    echo "  - 后端API: http://$(hostname -I | awk '{print $1}'):8080/api"
    echo ""
    echo "管理命令:"
    echo "  - 查看日志: docker-compose logs -f"
    echo "  - 停止服务: docker-compose down"
    echo "  - 重启服务: docker-compose restart"
    echo "  - 查看状态: docker-compose ps"
    echo ""
    echo "默认账号:"
    echo "  - 用户名: admin"
    echo "  - 密码: admin123"
    echo ""
    echo "日志文件: $LOG_FILE"
    echo "========================================"
}

# 主函数
main() {
    echo "========================================"
    echo "  红白事资金收支出管理系统 - 部署脚本"
    echo "========================================"
    echo ""
    
    # 记录开始时间
    START_TIME=$(date +%s)
    
    # 执行部署步骤
    check_environment
    backup_deployment
    setup_directories
    deploy_application
    init_database
    verify_deployment
    
    # 计算耗时
    END_TIME=$(date +%s)
    DURATION=$((END_TIME - START_TIME))
    
    log_info "部署完成，耗时: ${DURATION}秒"
    show_deployment_info
}

# 处理命令行参数
case "${1:-}" in
    check)
        check_environment
        ;;
    deploy)
        main
        ;;
    verify)
        verify_deployment
        ;;
    stop)
        log_info "停止服务..."
        cd $DEPLOY_DIR && docker-compose down
        ;;
    restart)
        log_info "重启服务..."
        cd $DEPLOY_DIR && docker-compose restart
        ;;
    logs)
        cd $DEPLOY_DIR && docker-compose logs -f
        ;;
    backup)
        backup_deployment
        ;;
    *)
        echo "用法: $0 {check|deploy|verify|stop|restart|logs|backup}"
        echo ""
        echo "命令说明:"
        echo "  check   - 检查部署环境"
        echo "  deploy  - 执行完整部署"
        echo "  verify  - 验证部署状态"
        echo "  stop    - 停止所有服务"
        echo "  restart - 重启所有服务"
        echo "  logs    - 查看服务日志"
        echo "  backup  - 备份当前部署"
        exit 1
        ;;
esac
