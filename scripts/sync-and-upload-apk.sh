#!/bin/bash
# 서버 배포 및 APK 업로드 스크립트
# 주의: Android 소스 코드는 동기화하지 않습니다. APK만 업로드합니다.
set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

SERVER_HOST="${SERVER_HOST:-13.213.54.140}"
SERVER_USER="${SERVER_USER:-ubuntu}"
SSH_KEY="${SSH_KEY:-cnm.pem}"
PROJECT_PATH="${PROJECT_PATH:-/opt/torocus/app}"
LOCAL_PROJECT_PATH="$(cd "$(dirname "$0")/.." && pwd)"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}서버 배포 및 APK 업로드${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# SSH 키 확인
if [ ! -f "$SSH_KEY" ]; then
    echo -e "${RED}오류: SSH 키 파일을 찾을 수 없습니다: $SSH_KEY${NC}"
    exit 1
fi

# 서버 연결 테스트
echo -e "${YELLOW}[1/4] 서버 연결 테스트 중...${NC}"
if ! ssh -i "$SSH_KEY" -o ConnectTimeout=5 -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" "echo '연결 성공'" > /dev/null 2>&1; then
    echo -e "${RED}오류: 서버에 연결할 수 없습니다.${NC}"
    exit 1
fi
echo -e "${GREEN}서버 연결 성공!${NC}"
echo ""

# 서버 동기화 (Android 소스 제외)
echo -e "${YELLOW}[2/4] 서버에 소스 코드 동기화 중 (Android 제외)...${NC}"
rsync -avz --delete \
    -e "ssh -i $SSH_KEY -o StrictHostKeyChecking=no" \
    --exclude='.git' \
    --exclude='node_modules' \
    --exclude='target' \
    --exclude='build' \
    --exclude='dist' \
    --exclude='*.log' \
    --exclude='.env' \
    --exclude='android_app/' \
    --exclude='*.md' \
    --exclude='docs/' \
    --exclude='scripts/' \
    --exclude='sync-to-server.sh' \
    "$LOCAL_PROJECT_PATH/" \
    "$SERVER_USER@$SERVER_HOST:$PROJECT_PATH/" > /dev/null 2>&1
echo -e "${GREEN}동기화 완료! (Android 소스는 제외됨)${NC}"
echo ""

# 서버에서 배포 실행
echo -e "${YELLOW}[3/4] 서버에서 배포 스크립트 실행 중...${NC}"
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" << 'ENDSSH'
cd /opt/torocus/app
if [ -f deploy.sh ]; then
    chmod +x deploy.sh
    ./deploy.sh > /dev/null 2>&1
else
    echo "경고: deploy.sh를 찾을 수 없습니다."
fi
ENDSSH
echo -e "${GREEN}배포 완료!${NC}"
echo ""

# APK 업로드
echo -e "${YELLOW}[4/4] APK 파일 업로드 중...${NC}"
APK_FILE="$LOCAL_PROJECT_PATH/android_app/app/build/outputs/apk/release/bicbang_v3.1.10.apk"
if [ ! -f "$APK_FILE" ]; then
    echo -e "${RED}오류: APK 파일을 찾을 수 없습니다: $APK_FILE${NC}"
    echo -e "${YELLOW}APK를 빌드하려면: cd android_app && ./gradlew assembleRelease${NC}"
    exit 1
fi

# 서버에 downloads 디렉토리 생성
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" \
    "mkdir -p $PROJECT_PATH/downloads" > /dev/null 2>&1

# 기존 APK 파일 삭제
ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" \
    "rm -f $PROJECT_PATH/downloads/*.apk" > /dev/null 2>&1

# 새 APK 업로드
APK_NAME=$(basename "$APK_FILE")
scp -i "$SSH_KEY" -o StrictHostKeyChecking=no \
    "$APK_FILE" \
    "$SERVER_USER@$SERVER_HOST:$PROJECT_PATH/downloads/$APK_NAME"

# 업로드 확인
if ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" \
    "[ -f $PROJECT_PATH/downloads/$APK_NAME ]"; then
    echo -e "${GREEN}APK 업로드 완료!${NC}"
else
    echo -e "${RED}오류: APK 업로드 실패${NC}"
    exit 1
fi

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}완료!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo -e "${BLUE}다운로드 주소:${NC}"
echo -e "${GREEN}APK:${NC} http://$SERVER_HOST:9000/downloads/$APK_NAME"
echo -e "${GREEN}어드민:${NC} http://$SERVER_HOST/"
echo -e "${GREEN}API:${NC} http://$SERVER_HOST:9000/"
echo ""
echo -e "${YELLOW}참고:${NC}"
echo "  - Android 소스 코드는 서버에 동기화되지 않습니다"
echo "  - 서버에는 빌드된 APK만 업로드됩니다"
echo ""

