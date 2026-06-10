#!/bin/bash

# 红白事资金收支出管理系统 - Ubuntu 26.04 环境检查脚本
# 用途: 检查服务器环境是否满足部署要求

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 计数器
CHECKS_PASSED=0
CHECKS_FAILED=0
CHECKS_WARNING=0

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_pass() {
    echo -e "${GREEN}[PASS]${NC} $1"
    ((CHECKS_PASSED++))
}

log_fail() {
    echo -e "${RED}[FAIL]${NC} $1"
    ((CHECKS_FAILED++))
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
    ((CHECKS_WARNING++))
}

# 打印Banner
print_banner() {
    echo "========================================"
    echo "  Ubuntu 26.04 环境检查工具"
    echo "  红白事资金收支出管理系统"
    echo "========================================"
    echo ""
}

# 检查操作系统版本
check_os_version() {
    log_info "检查操作系统版本..."
    
    if [ -f /etc/os-release ]; then
        . /etc/os-release
        if [[ "$VERSION_ID" == "26.04" ]] && [[ "$NAME" == *"Ubuntu"* ]]; then
            log_pass "操作系统: $NAME $VERSION_ID"
        else
            log_warn "操作系统: $NAME $VERSION_ID (推荐 Ubuntu 26.04)"
        fi
    else
        log_fail "无法识别操作系统"
    fi
}

# 检查Docker版本
check_docker() {
    log_info "检查Docker..."
    
    if command -v docker &> /dev/null; then
        DOCKER_VERSION=$(docker --version | awk '{print $3}' | sed 's/,//')
        log_pass "Docker版本: $DOCKER_VERSION"
        
        # 检查Docker服务状态
        if systemctl is-active --quiet docker; then
            log_pass "Docker服务: 运行中"
        else
            log_fail "Docker服务: 未运行"
            log_info "启动命令: sudo systemctl start docker"
        fi
        
        # 检查Docker Compose
        if docker compose version &> /dev/null; then
            COMPOSE_VERSION=$(docker compose version | awk '{print $4}')
            log_pass "Docker Compose: $COMPOSE_VERSION"
        else
            log_fail "Docker Compose: 未安装"
            log_info "安装命令: sudo apt install -y docker-compose-plugin"
        fi
    else
        log_fail "Docker: 未安装"
        log_info "安装命令: curl -fsSL https://get.docker.com | sh"
    fi
}

# 检查MySQL版本
check_mysql() {
    log_info "检查MySQL..."
    
    # 检查本地MySQL
    if command -v mysql &> /dev/null; then
        MYSQL_VERSION=$(mysql --version | awk '{print $5}' | sed 's/,//')
        log_warn "本地MySQL版本: $MYSQL_VERSION (将使用Docker中的MySQL 9.7)"
    fi
    
    # 检查MySQL端口
    if netstat -tuln 2>/dev/null | grep -q ":3306 "; then
        log_warn "端口3306已被占用 (可能是本地MySQL)"
        log_info "建议: 停止本地MySQL或修改Docker Compose中的端口映射"
    else
        log_pass "端口3306: 可用"
    fi
}

# 检查端口占用
check_ports() {
    log_info "检查端口占用..."
    
    local ports=(80 3306 9090)
    
    for port in "${ports[@]}"; do
        if netstat -tuln 2>/dev/null | grep -q ":$port "; then
            log_warn "端口 $port 已被占用"
            log_info "占用进程: $(sudo lsof -i :$port 2>/dev/null | grep LISTEN | awk '{print $1}' | head -1)"
        else
            log_pass "端口 $port: 可用"
        fi
    done
}

# 检查系统资源
check_resources() {
    log_info "检查系统资源..."
    
    # 检查CPU
    CPU_CORES=$(nproc)
    if [ $CPU_CORES -ge 2 ]; then
        log_pass "CPU核心数: $CPU_CORES"
    else
        log_warn "CPU核心数: $CPU_CORES (推荐2核及以上)"
    fi
    
    # 检查内存
    TOTAL_MEM=$(free -m | awk '/^Mem:/{print $2}')
    if [ $TOTAL_MEM -ge 4096 ]; then
        log_pass "内存: ${TOTAL_MEM}MB"
    else
        log_warn "内存: ${TOTAL_MEM}MB (推荐4GB及以上)"
    fi
    
    # 检查磁盘空间
    DISK_SPACE=$(df -BG / | awk 'NR==2 {print $4}' | sed 's/G//')
    if [ $DISK_SPACE -ge 20 ]; then
        log_pass "磁盘空间: ${DISK_SPACE}GB"
    else
        log_warn "磁盘空间: ${DISK_SPACE}GB (推荐20GB及以上)"
    fi
}

# 检查网络连接
check_network() {
    log_info "检查网络连接..."
    
    if ping -c 1 8.8.8.8 &> /dev/null; then
        log_pass "外网连接: 正常"
    else
        log_warn "外网连接: 异常 (无法访问互联网)"
    fi
    
    if ping -c 1 172.16.253.24 &> /dev/null; then
        log_pass "服务器IP: 172.16.253.24 可访问"
    else
        log_warn "服务器IP: 172.16.253.24 无法访问"
    fi
}

# 检查目录权限
check_directories() {
    log_info "检查目录权限..."
    
    if [ -d "/data" ]; then
        if [ -w "/data" ]; then
            log_pass "/data目录: 存在且可写"
        else
            log_fail "/data目录: 存在但不可写"
            log_info "修复命令: sudo chown -R $USER:$USER /data"
        fi
    else
        log_info "/data目录: 不存在，将在部署时创建"
    fi
}

# 检查SELinux/AppArmor
check_security() {
    log_info "检查安全模块..."
    
    # 检查AppArmor (Ubuntu)
    if command -v aa-status &> /dev/null; then
        if sudo aa-status | grep -q "apparmor module is loaded"; then
            log_warn "AppArmor: 已启用 (可能需要配置配置文件)"
        else
            log_pass "AppArmor: 未启用或已配置"
        fi
    fi
    
    # 检查防火墙
    if command -v ufw &> /dev/null; then
        UFW_STATUS=$(sudo ufw status | head -1)
        if [[ "$UFW_STATUS" == *"active"* ]]; then
            log_warn "UFW防火墙: 已启用"
            log_info "需要开放端口: sudo ufw allow 80/tcp && sudo ufw allow 9090/tcp"
        else
            log_pass "UFW防火墙: 未启用"
        fi
    fi
}

# 显示检查结果
show_summary() {
    echo ""
    echo "========================================"
    echo "  环境检查完成"
    echo "========================================"
    echo ""
    echo -e "通过: ${GREEN}$CHECKS_PASSED${NC}"
    echo -e "警告: ${YELLOW}$CHECKS_WARNING${NC}"
    echo -e "失败: ${RED}$CHECKS_FAILED${NC}"
    echo ""
    
    if [ $CHECKS_FAILED -eq 0 ]; then
        if [ $CHECKS_WARNING -eq 0 ]; then
            echo -e "${GREEN}✓ 环境检查全部通过，可以进行部署！${NC}"
        else
            echo -e "${YELLOW}⚠ 环境基本满足要求，但有一些警告需要注意${NC}"
        fi
        echo ""
        echo "下一步操作:"
        echo "  1. 构建应用: ./scripts/build-and-deploy.sh all"
        echo "  2. 或参考部署指南: Ubuntu26.04部署指南.md"
        return 0
    else
        echo -e "${RED}✗ 环境检查未通过，请修复上述问题后再部署${NC}"
        return 1
    fi
}

# 主函数
main() {
    print_banner
    
    check_os_version
    check_docker
    check_mysql
    check_ports
    check_resources
    check_network
    check_directories
    check_security
    
    show_summary
}

# 执行主函数
main "$@"
