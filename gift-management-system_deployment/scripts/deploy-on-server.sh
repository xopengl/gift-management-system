#!/bin/bash
# 在服务器上执行的部署脚本
# 使用方法: cd /data/gift_management/config && bash ../scripts/deploy-on-server.sh

set -e

echo "===== 开始部署红白事资金管理系统 ====="
echo ""

# 进入配置目录
cd /data/gift_management/config

echo "1. 停止现有容器..."
docker compose -f docker-compose-ubuntu26.yml down

echo ""
echo "2. 清除Docker构建缓存..."
docker builder prune -f

echo ""
echo "3. 重新构建并启动服务..."
docker compose -f docker-compose-ubuntu26.yml up -d --build --no-cache

echo ""
echo "4. 等待服务启动..."
sleep 10

echo ""
echo "5. 检查服务状态..."
echo "后端服务状态:"
docker ps | grep gift-management-backend
echo ""
echo "前端服务状态:"
docker ps | grep gift-management-frontend

echo ""
echo "===== 部署完成 ====="
echo ""
echo "访问地址: http://172.16.253.24"
echo ""
echo "查看后端日志:"
echo "  docker logs -f gift-management-backend"
echo ""
echo "查看前端日志:"
echo "  docker logs -f gift-management-frontend"
