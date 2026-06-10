#!/bin/bash
# 同步本地修改的文件到服务器
# 使用方法: ./sync-to-server.sh <服务器IP> <用户名>

SERVER_IP=${1:-172.16.253.24}
USER=${2:-root}
REMOTE_DIR="/data/gift_management"

echo "===== 同步文件到服务器 ${SERVER_IP} ====="

# 后端文件
echo "同步后端文件..."
scp ../../backend/src/main/java/com/gift/management/controller/GiftIncomeController.java ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/java/com/gift/management/controller/
scp ../../backend/src/main/java/com/gift/management/controller/ExpenseController.java ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/java/com/gift/management/controller/
scp ../../backend/src/main/java/com/gift/management/service/GiftIncomeService.java ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/java/com/gift/management/service/
scp ../../backend/src/main/java/com/gift/management/service/ExpenseService.java ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/java/com/gift/management/service/
scp ../../backend/src/main/java/com/gift/management/service/impl/GiftIncomeServiceImpl.java ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/java/com/gift/management/service/impl/
scp ../../backend/src/main/java/com/gift/management/service/impl/ExpenseServiceImpl.java ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/java/com/gift/management/service/impl/
scp ../../backend/src/main/java/com/gift/management/mapper/GiftIncomeMapper.java ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/java/com/gift/management/mapper/
scp ../../backend/src/main/java/com/gift/management/mapper/ExpenseMapper.java ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/java/com/gift/management/mapper/
scp ../../backend/src/main/resources/mapper/GiftIncomeMapper.xml ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/resources/mapper/
scp ../../backend/src/main/resources/mapper/ExpenseMapper.xml ${USER}@${SERVER_IP}:${REMOTE_DIR}/backend/src/main/resources/mapper/

# 前端文件
echo "同步前端文件..."
scp ../../frontend/src/api/giftIncome.ts ${USER}@${SERVER_IP}:${REMOTE_DIR}/frontend/src/api/
scp ../../frontend/src/api/expense.ts ${USER}@${SERVER_IP}:${REMOTE_DIR}/frontend/src/api/
scp ../../frontend/src/views/GiftIncomeView.vue ${USER}@${SERVER_IP}:${REMOTE_DIR}/frontend/src/views/
scp ../../frontend/src/views/ExpenseView.vue ${USER}@${SERVER_IP}:${REMOTE_DIR}/frontend/src/views/
scp ../../frontend/src/views/DashboardView.vue ${USER}@${SERVER_IP}:${REMOTE_DIR}/frontend/src/views/

# 配置文件
echo "同步配置文件..."
scp ../config/Dockerfile.frontend ${USER}@${SERVER_IP}:${REMOTE_DIR}/config/
scp ../config/docker-compose-ubuntu26.yml ${USER}@${SERVER_IP}:${REMOTE_DIR}/config/

echo "===== 文件同步完成 ====="
echo ""
echo "请在服务器上执行以下命令完成部署："
echo "  cd ${REMOTE_DIR}/config"
echo "  docker compose -f docker-compose-ubuntu26.yml down"
echo "  docker builder prune -f"
echo "  docker compose -f docker-compose-ubuntu26.yml up -d --build --no-cache"
