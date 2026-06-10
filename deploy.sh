#!/bin/bash
# ==============================================
#  校园任务悬赏平台 - 云端一键部署
#  使用: bash deploy.sh
# ==============================================

set -e

# ========== 服务器配置 ==========
SERVER_HOST="8.137.184.245"
SERVER_USER="admin"
DEPLOY_DIR="/opt/campus-task"

# 生产环境配置
VITE_API_BASE_URL="http://8.137.184.245:8080"
VITE_WS_URL="ws://8.137.184.245:8080"
DB_URL="jdbc:mysql://127.0.0.1:3306/campus_task_reward_platform?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai"
DB_USERNAME="campus"
DB_PASSWORD="Campus2026!"
REDIS_HOST="127.0.0.1"
REDIS_PORT="6379"
JWT_SECRET="Wk9sdf256Kj789PqwertyZXCVBnM0912"
MAIL_USERNAME="3462828189@qq.com"
MAIL_PASSWORD="ciqncwltbcokdcaf"
CORS_ORIGINS="http://8.137.184.245:8080"
# ================================

echo "========================================"
echo "  校园任务悬赏平台 - 云端部署"
echo "========================================"

# ========== 构建前端 ==========
echo "[1/3] 构建前端..."
cd campus-task/task
npm install --silent 2>/dev/null || npm install
VITE_API_BASE_URL=$VITE_API_BASE_URL VITE_WS_URL=$VITE_WS_URL npx vite build
echo "前端构建完成"

# ========== 复制前端到后端 ==========
echo "[2/3] 复制前端..."
rm -rf ../../task/src/main/resources/static/*
cp -r dist/* ../../task/src/main/resources/static/

# ========== 构建后端JAR ==========
echo "[3/3] 构建后端JAR..."
cd ../../task
./mvnw clean package -DskipTests -q
echo "JAR: target/task-0.0.1-SNAPSHOT.jar"

# ========== 部署到服务器 ==========
echo ""
echo "上传JAR到服务器..."
ssh $SERVER_USER@$SERVER_HOST "mkdir -p $DEPLOY_DIR/uploads/avatars"
scp target/task-0.0.1-SNAPSHOT.jar $SERVER_USER@$SERVER_HOST:$DEPLOY_DIR/

echo "写入启动脚本..."
ssh $SERVER_USER@$SERVER_HOST "cat > $DEPLOY_DIR/run.sh << 'SCRIPT'
#!/bin/bash
cd $DEPLOY_DIR
sudo pkill -f 'java.*task' 2>/dev/null || true
sleep 2
nohup java -jar \\
  -Dserver.port=8080 \\
  '-DDB_URL=$DB_URL' \\
  -DDB_USERNAME=$DB_USERNAME \\
  -DDB_PASSWORD='$DB_PASSWORD' \\
  -DREDIS_HOST=$REDIS_HOST \\
  -DREDIS_PORT=$REDIS_PORT \\
  -DJWT_SECRET='$JWT_SECRET' \\
  -DMAIL_USERNAME='$MAIL_USERNAME' \\
  -DMAIL_PASSWORD='$MAIL_PASSWORD' \\
  -DCORS_ORIGINS='$CORS_ORIGINS' \\
  task-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
sleep 8
if pgrep -f 'java.*task' > /dev/null; then
  echo '✓ 启动成功'
else
  echo '✗ 启动失败'; tail -30 app.log
fi
SCRIPT
chmod +x $DEPLOY_DIR/run.sh"

echo "启动应用..."
ssh $SERVER_USER@$SERVER_HOST "bash $DEPLOY_DIR/run.sh"

echo ""
echo "========================================"
echo "  部署完成！"
echo "  访问: http://$SERVER_HOST:8080"
echo "========================================"
