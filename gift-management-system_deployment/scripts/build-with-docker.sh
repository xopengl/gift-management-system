#!/bin/bash

# 使用Docker构建项目（无需本地安装Java/Maven/Node）
set -e

PROJECT_ROOT="/data/gift_management"

echo "========================================"
echo "  使用Docker构建项目"
echo "========================================"

# 构建后端
echo "[INFO] 构建后端..."
docker run --rm \
  -v "$PROJECT_ROOT/backend:/app" \
  -w /app \
  maven:3.9-eclipse-temurin-17-alpine \
  mvn clean package -DskipTests -B

# 复制JAR包
cp "$PROJECT_ROOT/backend/target/gift-management-1.0.0.jar" "$PROJECT_ROOT/backend/"
echo "[PASS] 后端构建完成"

# 构建前端
echo "[INFO] 构建前端..."
docker run --rm \
  -v "$PROJECT_ROOT/frontend:/app" \
  -w /app \
  node:18-alpine \
  sh -c "npm install && npm run build"

# 复制构建产物
mkdir -p "$PROJECT_ROOT/frontend/dist"
cp -r "$PROJECT_ROOT/frontend/dist"/* "$PROJECT_ROOT/frontend/dist/"
echo "[PASS] 前端构建完成"

echo ""
echo "========================================"
echo "  构建完成！"
echo "========================================"
echo ""
echo "构建产物:"
echo "  后端: $PROJECT_ROOT/backend/gift-management-1.0.0.jar"
echo "  前端: $PROJECT_ROOT/frontend/dist/"
