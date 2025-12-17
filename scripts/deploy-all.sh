#!/bin/bash
# 전체 배포 스크립트: SQL 실행, 서버 동기화, APK 업로드
# 사용법: ./scripts/deploy-all.sh [SSH_KEY_PATH]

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
SSH_KEY="${1:-bicbang.pem}"
PROJECT_PATH="${PROJECT_PATH:-/opt/torocus/app}"
LOCAL_PROJECT_PATH="$(cd "$(dirname "$0")/.." && pwd)"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}전체 배포 프로세스 시작${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# SSH 키 확인
if [ ! -f "$SSH_KEY" ]; then
    echo -e "${RED}오류: SSH 키 파일을 찾을 수 없습니다: $SSH_KEY${NC}"
    echo "사용법: $0 [SSH_KEY_PATH]"
    echo "예시: $0 ~/.ssh/bicbang.pem"
    exit 1
fi

# 서버 연결 테스트
echo -e "${YELLOW}[1/5] 서버 연결 테스트 중...${NC}"
if ! ssh -i "$SSH_KEY" -o ConnectTimeout=5 -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" "echo '연결 성공'" > /dev/null 2>&1; then
    echo -e "${RED}오류: 서버에 연결할 수 없습니다.${NC}"
    exit 1
fi
echo -e "${GREEN}서버 연결 성공!${NC}"
echo ""

# SQL 실행
echo -e "${YELLOW}[2/5] 데이터베이스 인덱스 최적화 SQL 실행 중...${NC}"
scp -i "$SSH_KEY" -o StrictHostKeyChecking=no \
    "$LOCAL_PROJECT_PATH/sql/optimization/add_indexes.sql" \
    "$SERVER_USER@$SERVER_HOST:$PROJECT_PATH/sql/optimization/add_indexes.sql" > /dev/null 2>&1

ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" << 'ENDSSH'
cd /opt/torocus/app
# .env 파일에서 DB_ROOT_PASSWORD 추출
DB_ROOT_PASSWORD=$(grep "^DB_ROOT_PASSWORD=" .env | cut -d'=' -f2 | tr -d '"' | tr -d "'")
if [ -z "$DB_ROOT_PASSWORD" ]; then
    echo "경고: DB_ROOT_PASSWORD를 찾을 수 없습니다. docker-compose.yml에서 확인하세요."
    exit 1
fi
# Docker 컨테이너를 통해 MySQL에 접속하여 SQL 실행
docker exec -i torocus-mysql mysql -uroot -p"$DB_ROOT_PASSWORD" torocus < sql/optimization/add_indexes.sql 2>&1 | grep -v "Warning" || true
echo "인덱스 최적화 SQL 실행 완료!"
ENDSSH
echo -e "${GREEN}SQL 실행 완료!${NC}"
echo ""

# 서버 동기화
echo -e "${YELLOW}[3/5] 서버에 소스 코드 동기화 중...${NC}"
rsync -avz --delete \
    -e "ssh -i $SSH_KEY -o StrictHostKeyChecking=no" \
    --exclude='.git' \
    --exclude='node_modules' \
    --exclude='target' \
    --exclude='build' \
    --exclude='dist' \
    --exclude='*.log' \
    --exclude='.env' \
    --exclude='android_app/app/build' \
    --exclude='android_app/app/release' \
    "$LOCAL_PROJECT_PATH/" \
    "$SERVER_USER@$SERVER_HOST:$PROJECT_PATH/" > /dev/null 2>&1
echo -e "${GREEN}동기화 완료!${NC}"
echo ""

# 서버에서 배포 실행
echo -e "${YELLOW}[4/5] 서버에서 배포 스크립트 실행 중...${NC}"
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" << 'ENDSSH'
cd /opt/torocus/app
chmod +x deploy.sh
./deploy.sh
ENDSSH
echo -e "${GREEN}배포 완료!${NC}"
echo ""

# APK 업로드
echo -e "${YELLOW}[5/5] APK 파일 업로드 중...${NC}"
APK_FILE="$LOCAL_PROJECT_PATH/android_app/app/build/outputs/apk/release/bicbang_v3.1.10.apk"
if [ ! -f "$APK_FILE" ]; then
    echo -e "${RED}오류: APK 파일을 찾을 수 없습니다: $APK_FILE${NC}"
    exit 1
fi

# 서버에 downloads 디렉토리 생성
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" \
    "mkdir -p $PROJECT_PATH/downloads" > /dev/null 2>&1

# 기존 APK 파일 삭제
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" \
    "rm -f $PROJECT_PATH/downloads/*.apk" > /dev/null 2>&1

# 새 APK 업로드
scp -i "$SSH_KEY" -o StrictHostKeyChecking=no \
    "$APK_FILE" \
    "$SERVER_USER@$SERVER_HOST:$PROJECT_PATH/downloads/bicbang_v3.1.10.apk" > /dev/null 2>&1

# Nginx가 참조하는 경로에도 복사 (필요한 경우)
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" << 'ENDSSH'
mkdir -p /opt/torocus/app/downloads
cp /opt/torocus/app/downloads/bicbang_v3.1.10.apk /opt/torocus/app/downloads/ 2>/dev/null || true
ENDSSH

echo -e "${GREEN}APK 업로드 완료!${NC}"
echo ""

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}전체 배포 완료!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo -e "${BLUE}다운로드 주소:${NC}"
echo -e "${GREEN}APK:${NC} http://$SERVER_HOST:9000/downloads/bicbang_v3.1.10.apk"
echo -e "${GREEN}어드민:${NC} http://$SERVER_HOST/"
echo -e "${GREEN}API:${NC} http://$SERVER_HOST:9000/"
echo ""

