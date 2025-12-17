#!/bin/bash
# 서버에서 인덱스 SQL 실행 스크립트
# 사용법: ./scripts/execute-indexes-on-server.sh

set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 기본 설정
SERVER_HOST="${SERVER_HOST:-54.199.131.139}"
SERVER_USER="${SERVER_USER:-ubuntu}"
SSH_KEY="${SSH_KEY:-bicbang.pem}"
PROJECT_PATH="${PROJECT_PATH:-/opt/torocus/app}"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}서버 데이터베이스 인덱스 최적화 실행${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# SSH 키 확인
if [ ! -f "$SSH_KEY" ]; then
    echo -e "${RED}오류: SSH 키 파일을 찾을 수 없습니다: $SSH_KEY${NC}"
    echo "SSH 키 파일 경로를 확인하거나 --key 옵션으로 지정하세요."
    exit 1
fi

# 서버 연결 테스트
echo -e "${YELLOW}서버 연결 테스트 중...${NC}"
if ! ssh -i "$SSH_KEY" -o ConnectTimeout=5 -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" "echo '연결 성공'" > /dev/null 2>&1; then
    echo -e "${RED}오류: 서버에 연결할 수 없습니다.${NC}"
    exit 1
fi

echo -e "${GREEN}서버 연결 성공!${NC}"
echo ""

# SQL 파일을 서버에 업로드
echo -e "${YELLOW}SQL 파일 업로드 중...${NC}"
scp -i "$SSH_KEY" -o StrictHostKeyChecking=no \
    sql/optimization/add_indexes.sql \
    "$SERVER_USER@$SERVER_HOST:$PROJECT_PATH/sql/optimization/add_indexes.sql"

echo -e "${GREEN}SQL 파일 업로드 완료!${NC}"
echo ""

# 서버에서 SQL 실행
echo -e "${YELLOW}서버에서 SQL 실행 중...${NC}"
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" << 'ENDSSH'
cd /opt/torocus/app

# Docker 컨테이너를 통해 MySQL에 접속하여 SQL 실행
docker exec -i torocus-mysql mysql -uroot -p"${DB_ROOT_PASSWORD}" torocus < sql/optimization/add_indexes.sql

echo "인덱스 최적화 SQL 실행 완료!"
ENDSSH

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}인덱스 최적화 완료!${NC}"
echo -e "${GREEN}========================================${NC}"

