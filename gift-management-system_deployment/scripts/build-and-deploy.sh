#!/bin/bash

# 红白事资金收支出管理系统 - 构建和部署脚本
# 支持完整的前后端构建流程

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 配置参数
PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SERVER_IP="172.16.253.24"
DEPLOY_PATH="/data/gift_management"

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

# 检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        log_error "$1 未安装"
        return 1
    fi
    return 0
}

# 构建后端
build_backend() {
    log_info "========== 开始构建后端 =========="
    
    cd "$PROJECT_ROOT/../backend"
    
    # 检查Maven
    if ! check_command mvn; then
        log_error "请先安装Maven"
        exit 1
    fi
    
    log_info "清理并构建后端项目..."
    mvn clean package -DskipTests -B
    
    if [ ! -f "target/gift-management-backend.jar" ]; then
        log_error "后端构建失败，JAR包未生成"
        exit 1
    fi
    
    # 复制到部署目录
    log_info "复制JAR包到部署目录..."
    mkdir -p "$PROJECT_ROOT/backend"
    cp target/gift-management-backend.jar "$PROJECT_ROOT/backend/"
    
    log_success "后端构建完成"
    ls -lh "$PROJECT_ROOT/backend/gift-management-backend.jar"
}

# 构建前端
build_frontend() {
    log_info "========== 开始构建前端 =========="
    
    cd "$PROJECT_ROOT/../frontend"
    
    # 检查Node.js
    if ! check_command node; then
        log_error "请先安装Node.js"
        exit 1
    fi
    
    # 检查npm或pnpm
    if command -v pnpm &> /dev/null; then
        PKG_MANAGER="pnpm"
    elif command -v npm &> /dev/null; then
        PKG_MANAGER="npm"
    else
        log_error "请先安装npm或pnpm"
        exit 1
    fi
    
    log_info "使用包管理器: $PKG_MANAGER"
    
    # 安装依赖
    log_info "安装前端依赖..."
    if [ "$PKG_MANAGER" = "pnpm" ]; then
        pnpm install
    else
        npm install
    fi
    
    # 执行构建
    log_info "构建前端项目..."
    if [ "$PKG_MANAGER" = "pnpm" ]; then
        pnpm run build
    else
        npm run build
    fi
    
    if [ ! -d "dist" ] || [ ! -f "dist/index.html" ]; then
        log_error "前端构建失败，dist目录未生成"
        exit 1
    fi
    
    # 复制到部署目录
    log_info "复制构建产物到部署目录..."
    mkdir -p "$PROJECT_ROOT/frontend/dist"
    rm -rf "$PROJECT_ROOT/frontend/dist/*"
    cp -r dist/* "$PROJECT_ROOT/frontend/dist/"
    
    log_success "前端构建完成"
    log_info "构建产物大小:"
    du -sh "$PROJECT_ROOT/frontend/dist"
    log_info "文件数量:"
    find "$PROJECT_ROOT/frontend/dist" -type f | wc -l
}

# 构建Docker镜像
build_docker_images() {
    log_info "========== 构建Docker镜像 =========="
    
    cd "$PROJECT_ROOT/config"
    
    # 检查Docker
    if ! check_command docker; then
        log_warn "Docker未安装，跳过镜像构建"
        return
    fi
    
    # 构建后端镜像
    log_info "构建后端Docker镜像..."
    docker build -f Dockerfile.backend -t gift-management-backend:latest "$PROJECT_ROOT/../backend"
    
    # 构建前端镜像
    log_info "构建前端Docker镜像..."
    docker build -f Dockerfile.frontend -t gift-management-frontend:latest "$PROJECT_ROOT/../frontend"
    
    log_success "Docker镜像构建完成"
    docker images | grep gift-management
}

# 部署到服务器
deploy_to_server() {
    log_info "========== 部署到服务器 =========="
    
    log_info "服务器: $SERVER_IP"
    log_info "部署路径: $DEPLOY_PATH"
    
    # 检查SSH连接
    log_info "检查服务器连接..."
    if ! ssh -o ConnectTimeout=5 "$SERVER_IP" "echo '连接成功'" &> /dev/null; then
        log_error "无法连接到服务器 $SERVER_IP"
        log_info "请确保:"
        log_info "1. SSH密钥已配置"
        log_info "2. 服务器可访问"
        log_info "3. 使用正确的用户名"
        exit 1
    fi
    
    # 创建部署目录
    log_info "创建部署目录..."
    ssh "$SERVER_IP" "sudo mkdir -p $DEPLOY_PATH && sudo chown \$USER:\$USER $DEPLOY_PATH"
    
    # 上传文件
    log_info "上传部署文件..."
    rsync -avz --progress \
        --exclude='*.log' \
        --exclude='node_modules' \
        --exclude='target' \
        "$PROJECT_ROOT/" "$SERVER_IP:$DEPLOY_PATH/"
    
    log_success "文件上传完成"
    
    # 执行远程部署
    log_info "在服务器上执行部署..."
    ssh "$SERVER_IP" "cd $DEPLOY_PATH && sudo chmod +x scripts/deploy-prod.sh && sudo ./scripts/deploy-prod.sh"
    
    log_success "部署完成"
}

# 验证构建产物
verify_build() {
    log_info "========== 验证构建产物 =========="
    
    local has_error=0
    
    # 检查后端的JAR包
    if [ -f "$PROJECT_ROOT/backend/gift-management-backend.jar" ]; then
        log_success "后端JAR包存在"
        ls -lh "$PROJECT_ROOT/backend/gift-management-backend.jar"
        
        # 验证JAR包完整性
        if unzip -t "$PROJECT_ROOT/backend/gift-management-backend.jar" > /dev/null 2>&1; then
            log_success "JAR包完整性检查通过"
        else
            log_error "JAR包可能损坏"
            has_error=1
        fi
    else
        log_error "后端JAR包不存在"
        has_error=1
    fi
    
    # 检查前端构建产物
    if [ -f "$PROJECT_ROOT/frontend/dist/index.html" ]; then
        log_success "前端构建产物存在"
        log_info "文件统计:"
        find "$PROJECT_ROOT/frontend/dist" -type f | wc -l
        
        # 检查关键文件
        local required_files=("index.html" "assets")
        for file in "${required_files[@]}"; do
            if [ -e "$PROJECT_ROOT/frontend/dist/$file" ]; then
                log_success "关键文件存在: $file"
            else
                log_error "关键文件缺失: $file"
                has_error=1
            fi
        done
    else
        log_error "前端构建产物不存在"
        has_error=1
    fi
    
    if [ $has_error -eq 0 ]; then
        log_success "所有构建产物验证通过"
        return 0
    else
        log_error "构建产物验证失败"
        return 1
    fi
}

# 显示使用说明
show_usage() {
    cat << EOF
用法: $0 [选项] [命令]

命令:
    backend     仅构建后端
    frontend    仅构建前端
    docker      构建Docker镜像
    deploy      部署到服务器
    all         执行完整流程（构建+部署）
    verify      验证构建产物

选项:
    -h, --help  显示帮助信息

示例:
    $0 backend          # 仅构建后端
    $0 frontend         # 仅构建前端
    $0 all              # 构建并部署
    $0 verify           # 验证构建产物

EOF
}

# 主函数
main() {
    echo "========================================"
    echo "  红白事资金收支出管理系统"
    echo "  构建和部署脚本"
    echo "========================================"
    echo ""
    
    # 检查参数
    if [ $# -eq 0 ]; then
        show_usage
        exit 1
    fi
    
    case "$1" in
        backend)
            build_backend
            ;;
        frontend)
            build_frontend
            ;;
        docker)
            build_docker_images
            ;;
        deploy)
            deploy_to_server
            ;;
        all)
            build_backend
            build_frontend
            verify_build
            build_docker_images
            deploy_to_server
            ;;
        verify)
            verify_build
            ;;
        -h|--help)
            show_usage
            ;;
        *)
            log_error "未知命令: $1"
            show_usage
            exit 1
            ;;
    esac
    
    echo ""
    log_success "操作完成"
}

# 执行主函数
main "$@"
