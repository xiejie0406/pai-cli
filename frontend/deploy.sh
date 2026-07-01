#!/bin/bash
# PaiCLI Web 前端 CentOS 部署脚本
# 用法：bash deploy.sh <服务器IP> <SSH用户名>
# 示例：bash deploy.sh 1.2.3.4 root

set -e

SERVER_IP="${1:?请传入服务器IP，例如: bash deploy.sh 1.2.3.4 root}"
SSH_USER="${2:-root}"
REMOTE_DIR="/opt/paicli-web"
PORT=3000

echo "===== 1. 本地构建前端 ====="
cd "$(dirname "$0")"
npm install
npm run build

echo "===== 2. 上传 dist/ 到服务器 ====="
ssh "${SSH_USER}@${SERVER_IP}" "mkdir -p ${REMOTE_DIR}"
scp -r dist/* "${SSH_USER}@${SERVER_IP}:${REMOTE_DIR}/"

echo "===== 3. 服务器安装 serve 并启动 ====="
ssh "${SSH_USER}@${SERVER_IP}" bash << EOF
  # 安装 Node.js（如果没有）
  if ! command -v node &>/dev/null; then
    curl -fsSL https://rpm.nodesource.com/setup_20.x | bash -
    yum install -y nodejs
  fi

  # 全局安装 serve
  npm install -g serve 2>/dev/null || true

  # 停掉旧进程
  pkill -f "serve.*${REMOTE_DIR}" 2>/dev/null || true
  sleep 1

  # 开放防火墙端口
  firewall-cmd --permanent --add-port=${PORT}/tcp 2>/dev/null || true
  firewall-cmd --reload 2>/dev/null || true

  # 后台启动
  nohup serve -s ${REMOTE_DIR} -l ${PORT} \
    > /var/log/paicli-web.log 2>&1 &

  echo "前端已启动，PID: $!"
EOF

echo ""
echo "===== 部署完成 ====="
echo "访问地址：http://${SERVER_IP}:${PORT}"
echo "日志：ssh ${SSH_USER}@${SERVER_IP} tail -f /var/log/paicli-web.log"
