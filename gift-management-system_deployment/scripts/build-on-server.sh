#!/bin/bash

# 红白事资金收支出管理系统 - 服务器端构建脚本
# 在Ubuntu 26.04服务器上执行
# 用法: ./build-on-server.sh

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 项目路径
PROJECT_ROOT="/data/gift_management"
BACKEND_DIR="$PROJECT_ROOT/backend"
FRONTEND_DIR="$PROJECT_ROOT/frontend"

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_pass() {
    echo -e "${GREEN}[PASS]${NC} $1"
}

log_fail() {
    echo -e "${RED}[FAIL]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

# 检查环境
check_environment() {
    log_info "检查构建环境..."
    
    # 检查Java
    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
        log_pass "Java版本: $JAVA_VERSION"
    else
        log_fail "Java未安装"
        exit 1
    fi
    
    # 检查Maven
    if command -v mvn &> /dev/null; then
        MVN_VERSION=$(mvn -version | head -1)
        log_pass "Maven: $MVN_VERSION"
    else
        log_fail "Maven未安装"
        log_info "安装命令: sudo apt install -y maven"
        exit 1
    fi
    
    # 检查Node.js
    if command -v node &> /dev/null; then
        NODE_VERSION=$(node --version)
        log_pass "Node.js: $NODE_VERSION"
    else
        log_fail "Node.js未安装"
        log_info "安装命令: sudo apt install -y nodejs npm"
        exit 1
    fi
    
    # 检查项目目录
    if [ ! -d "$BACKEND_DIR" ]; then
        log_fail "后端目录不存在: $BACKEND_DIR"
        exit 1
    fi
    
    if [ ! -d "$FRONTEND_DIR" ]; then
        log_fail "前端目录不存在: $FRONTEND_DIR"
        exit 1
    fi
    
    log_pass "环境检查通过"
}

# 构建后端
build_backend() {
    log_info "开始构建后端..."
    cd "$BACKEND_DIR"
    
    # 清理之前的构建
    log_info "清理之前的构建..."
    rm -rf target/
    
    # 执行Maven构建
    log_info "执行Maven构建（这可能需要几分钟）..."
    mvn clean package -DskipTests -B
    
    if [ $? -eq 0 ]; then
        log_pass "后端构建成功"
        
        # 复制JAR包到部署目录
        if [ -f "target/gift-management-1.0.0.jar" ]; then
            cp target/gift-management-1.0.0.jar "$PROJECT_ROOT/backend/"
            log_pass "JAR包已复制到: $PROJECT_ROOT/backend/"
        else
            log_fail "未找到构建产物"
            exit 1
        fi
    else
        log_fail "后端构建失败"
        exit 1
    fi
}

# 构建前端
build_frontend() {
    log_info "开始构建前端..."
    cd "$FRONTEND_DIR"
    
    # 清理之前的构建
    log_info "清理之前的构建..."
    rm -rf dist/
    rm -rf node_modules/
    
    # 安装依赖
    log_info "安装npm依赖（这可能需要几分钟）..."
    npm install
    
    if [ $? -ne 0 ]; then
        log_fail "npm install 失败"
        exit 1
    fi
    
    # 执行构建
    log_info "执行前端构建..."
    npm run build
    
    if [ $? -eq 0 ]; then
        log_pass "前端构建成功"
        
        # 复制构建产物到部署目录
        if [ -d "dist" ]; then
            mkdir -p "$PROJECT_ROOT/frontend/dist"
            cp -r dist/* "$PROJECT_ROOT/frontend/dist/"
            log_pass "前端资源已复制到: $PROJECT_ROOT/frontend/dist/"
        else
            log_fail "未找到构建产物"
            exit 1
        fi
    else
        log_fail "前端构建失败"
        exit 1
    fi
}

# 验证构建结果
verify_build() {
    log_info "验证构建结果..."
    
    # 检查后端JAR包
    if [ -f "$PROJECT_ROOT/backend/gift-management-1.0.0.jar" ]; then
        JAR_SIZE=$(du -h "$PROJECT_ROOT/backend/gift-management-1.0.0.jar" | cut -f1)
        log_pass "后端JAR包: $JAR_SIZE"
    else
        log_fail "后端JAR包不存在"
        exit 1
    fi
    
    # 检查前端资源
    if [ -f "$PROJECT_ROOT/frontend/dist/index.html" ]; then
        log_pass "前端资源: 存在"
    else
        log_fail "前端资源不存在"
        exit 1
    fi
    
    log_pass "构建验证通过"
}

# 主函数
main() {
    echo "========================================"
    echo "  红白事资金收支出管理系统 - 服务器构建"
    echo "========================================"
    echo ""
    
    check_environment
    
    echo ""
    echo "请选择构建选项:"
    echo "1) 构建后端"
    echo "2) 构建前端"
    echo "3) 构建全部"
    echo ""
    
    # 默认构建全部
    BUILD_OPTION="${1:-3}"
    
    case $BUILD_OPTION in
        1)
            build_backend
            ;;
        2)
            build_frontend
            ;;
        3)
            build_backend
            build_frontend
            ;;
        *)
            log_fail "无效的选项: $BUILD_OPTION"
            exit 1
            ;;
    esac
    
    verify_build
    
    echo ""
    echo "========================================"
    echo "  构建完成！"
    echo "========================================"
    echo ""
    echo "构建产物:"
    echo "  后端: $PROJECT_ROOT/backend/gift-management-1.0.0.jar"
    echo "  前端: $PROJECT_ROOT/frontend/dist/"
    echo ""
    echo "下一步:"
    echo "  启动服务: cd $PROJECT_ROOT/config && docker compose -f docker-compose-ubuntu26.yml up -d"
}

# 执行主函数
main "$@"
