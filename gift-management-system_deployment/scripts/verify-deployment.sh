#!/bin/bash

# 红白事资金收支出管理系统 - 部署验证脚本
# 用于验证部署文件的完整性和正确性

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 部署目录
DEPLOY_DIR="/opt/gift-management-system_deployment"

# 计数器
CHECKS_PASSED=0
CHECKS_FAILED=0

# 打印信息
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[PASS]${NC} $1"
    ((CHECKS_PASSED++))
}

print_error() {
    echo -e "${RED}[FAIL]${NC} $1"
    ((CHECKS_FAILED++))
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

# 检查文件是否存在
check_file_exists() {
    local file=$1
    local description=$2
    
    if [ -f "$file" ]; then
        print_success "$description 存在: $file"
        return 0
    else
        print_error "$description 不存在: $file"
        return 1
    fi
}

# 检查目录是否存在
check_dir_exists() {
    local dir=$1
    local description=$2
    
    if [ -d "$dir" ]; then
        print_success "$description 存在: $dir"
        return 0
    else
        print_error "$description 不存在: $dir"
        return 1
    fi
}

# 检查文件权限
check_file_permission() {
    local file=$1
    local expected_perm=$2
    
    if [ ! -f "$file" ]; then
        return 1
    fi
    
    local actual_perm=$(stat -c "%a" "$file" 2>/dev/null || stat -f "%Lp" "$file" 2>/dev/null)
    
    if [ "$actual_perm" = "$expected_perm" ]; then
        print_success "文件权限正确: $file ($actual_perm)"
        return 0
    else
        print_warning "文件权限不匹配: $file (当前: $actual_perm, 期望: $expected_perm)"
        return 1
    fi
}

# 检查目录权限
check_dir_permission() {
    local dir=$1
    local expected_perm=$2
    
    if [ ! -d "$dir" ]; then
        return 1
    fi
    
    local actual_perm=$(stat -c "%a" "$dir" 2>/dev/null || stat -f "%Lp" "$dir" 2>/dev/null)
    
    if [ "$actual_perm" = "$expected_perm" ]; then
        print_success "目录权限正确: $dir ($actual_perm)"
        return 0
    else
        print_warning "目录权限不匹配: $dir (当前: $actual_perm, 期望: $expected_perm)"
        return 1
    fi
}

# 检查JAR包有效性
check_jar_validity() {
    local jar_file=$1
    
    if [ ! -f "$jar_file" ]; then
        return 1
    fi
    
    # 检查文件大小（JAR包通常大于1MB）
    local file_size=$(stat -f%z "$jar_file" 2>/dev/null || stat -c%s "$jar_file" 2>/dev/null)
    
    if [ "$file_size" -lt 1024 ]; then
        print_error "JAR包文件过小，可能不是有效的JAR文件: $jar_file (${file_size} bytes)"
        return 1
    fi
    
    # 检查是否为有效的ZIP/JAR文件
    if unzip -t "$jar_file" > /dev/null 2>&1; then
        print_success "JAR包文件有效: $jar_file ($(numfmt --to=iec $file_size))"
        return 0
    else
        print_error "JAR包文件损坏或无效: $jar_file"
        return 1
    fi
}

# 检查前端资源完整性
check_frontend_resources() {
    local dist_dir=$1
    local has_error=0
    
    # 检查关键文件
    local required_files=(
        "index.html"
        "assets/index-abc123.js"
        "assets/index-abc123.css"
    )
    
    for file in "${required_files[@]}"; do
        if [ ! -f "$dist_dir/$file" ]; then
            print_error "前端资源缺失: $file"
            has_error=1
        fi
    done
    
    if [ $has_error -eq 0 ]; then
        print_success "前端资源完整"
        
        # 统计文件数量
        local file_count=$(find "$dist_dir" -type f | wc -l)
        print_info "前端文件总数: $file_count"
    fi
    
    return $has_error
}

# 主验证流程
main() {
    echo "========================================"
    echo "  部署文件完整性验证"
    echo "========================================"
    echo ""
    
    print_info "开始验证部署目录: $DEPLOY_DIR"
    echo ""
    
    # 1. 检查部署根目录
    echo "【1/7】检查部署目录结构..."
    check_dir_exists "$DEPLOY_DIR" "部署根目录"
    check_dir_exists "$DEPLOY_DIR/backend" "后端目录"
    check_dir_exists "$DEPLOY_DIR/frontend" "前端目录"
    check_dir_exists "$DEPLOY_DIR/database" "数据库目录"
    check_dir_exists "$DEPLOY_DIR/config" "配置目录"
    check_dir_exists "$DEPLOY_DIR/scripts" "脚本目录"
    check_dir_exists "$DEPLOY_DIR/logs" "日志目录"
    echo ""
    
    # 2. 检查后端文件
    echo "【2/7】检查后端部署文件..."
    check_file_exists "$DEPLOY_DIR/backend/gift-management-backend.jar" "后端JAR包"
    check_jar_validity "$DEPLOY_DIR/backend/gift-management-backend.jar"
    echo ""
    
    # 3. 检查前端文件
    echo "【3/7】检查前端部署文件..."
    check_dir_exists "$DEPLOY_DIR/frontend/dist" "前端dist目录"
    check_file_exists "$DEPLOY_DIR/frontend/dist/index.html" "前端入口文件"
    check_frontend_resources "$DEPLOY_DIR/frontend/dist"
    echo ""
    
    # 4. 检查数据库文件
    echo "【4/7】检查数据库文件..."
    check_file_exists "$DEPLOY_DIR/database/init_database_v1.0.0.sql" "数据库初始化脚本"
    
    # 检查SQL文件内容
    if [ -f "$DEPLOY_DIR/database/init_database_v1.0.0.sql" ]; then
        if grep -q "CREATE DATABASE" "$DEPLOY_DIR/database/init_database_v1.0.0.sql"; then
            print_success "数据库脚本内容有效"
        else
            print_error "数据库脚本内容可能不完整"
        fi
    fi
    echo ""
    
    # 5. 检查配置文件
    echo "【5/7】检查配置文件..."
    check_file_exists "$DEPLOY_DIR/config/application.yml" "后端配置文件"
    check_file_exists "$DEPLOY_DIR/config/nginx.conf" "Nginx配置文件"
    check_file_exists "$DEPLOY_DIR/config/docker-compose.yml" "Docker Compose配置"
    check_file_exists "$DEPLOY_DIR/config/Dockerfile.backend" "后端Dockerfile"
    check_file_exists "$DEPLOY_DIR/config/Dockerfile.frontend" "前端Dockerfile"
    check_file_exists "$DEPLOY_DIR/.env" "环境变量配置"
    echo ""
    
    # 6. 检查脚本文件
    echo "【6/7】检查部署脚本..."
    check_file_exists "$DEPLOY_DIR/scripts/deploy.sh" "部署脚本"
    check_file_exists "$DEPLOY_DIR/scripts/verify-deployment.sh" "验证脚本"
    
    # 检查脚本可执行权限
    if [ -x "$DEPLOY_DIR/scripts/deploy.sh" ]; then
        print_success "部署脚本具有可执行权限"
    else
        print_warning "部署脚本缺少可执行权限，请执行: chmod +x $DEPLOY_DIR/scripts/deploy.sh"
    fi
    echo ""
    
    # 7. 检查目录权限
    echo "【7/7】检查目录权限..."
    check_dir_permission "$DEPLOY_DIR" "755"
    check_dir_permission "$DEPLOY_DIR/logs" "755"
    echo ""
    
    # 汇总结果
    echo "========================================"
    echo "  验证结果汇总"
    echo "========================================"
    echo -e "通过: ${GREEN}$CHECKS_PASSED${NC}"
    echo -e "失败: ${RED}$CHECKS_FAILED${NC}"
    echo ""
    
    if [ $CHECKS_FAILED -eq 0 ]; then
        echo -e "${GREEN}✓ 所有检查项通过，部署文件准备就绪！${NC}"
        echo ""
        echo "下一步操作:"
        echo "  1. 将部署包上传到服务器"
        echo "  2. 执行部署脚本: sudo ./scripts/deploy.sh deploy"
        echo "  3. 访问系统: http://your-server-ip"
        exit 0
    else
        echo -e "${RED}✗ 存在 $CHECKS_FAILED 个检查项失败，请修复后再部署${NC}"
        echo ""
        echo "常见问题:"
        echo "  - JAR包文件过小：需要替换为真实的Maven构建产物"
        echo "  - 前端资源缺失：需要执行 npm run build 生成dist目录"
        echo "  - 权限不足：执行 chmod -R 755 /opt/gift-management-system_deployment"
        exit 1
    fi
}

# 执行主函数
main "$@"
