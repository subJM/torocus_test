#!/bin/bash
# 서버에서 SQL 실행 스크립트 (단독 실행용)
set -e

SERVER_HOST="${SERVER_HOST:-54.199.131.139}"
SERVER_USER="${SERVER_USER:-ubuntu}"
SSH_KEY="${SSH_KEY:-bicbang.pem}"
PROJECT_PATH="${PROJECT_PATH:-/opt/torocus/app}"

echo "서버에서 SQL 실행 중..."

# 서버에 디렉토리 생성
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" \
    "mkdir -p $PROJECT_PATH/sql/optimization" > /dev/null 2>&1

# SQL 파일 업로드
scp -i "$SSH_KEY" -o StrictHostKeyChecking=no \
    sql/optimization/add_indexes.sql \
    "$SERVER_USER@$SERVER_HOST:$PROJECT_PATH/sql/optimization/add_indexes.sql"

# SQL 실행
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" bash << 'EOF'
cd /opt/torocus/app
# .env 파일에서 DB_ROOT_PASSWORD 추출
if [ -f .env ]; then
    DB_ROOT_PASSWORD=$(grep "^DB_ROOT_PASSWORD=" .env | cut -d'=' -f2 | tr -d '"' | tr -d "'" | head -1)
else
    echo "경고: .env 파일을 찾을 수 없습니다."
    exit 1
fi

if [ -z "$DB_ROOT_PASSWORD" ]; then
    echo "경고: DB_ROOT_PASSWORD를 찾을 수 없습니다."
    exit 1
fi

# Docker 컨테이너를 통해 MySQL에 접속하여 SQL 실행
echo "SQL 실행 중..."
docker exec -i torocus-mysql mysql -uroot -p"$DB_ROOT_PASSWORD" torocus < sql/optimization/add_indexes.sql
echo "인덱스 최적화 SQL 실행 완료!"
EOF

echo "완료!"

