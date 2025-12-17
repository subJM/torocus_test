#!/bin/bash
# APK 배포 자동화 스크립트
# 사용법: ./scripts/deploy-apk.sh [version] [server_user] [server_host] [apk_path]

set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

# 버전 읽기
if [ -n "$1" ]; then
    VERSION="$1"
else
    if [ -f "android_app/version.properties" ]; then
        VERSION=$(grep "^VERSION_NAME=" android_app/version.properties | cut -d'=' -f2)
    else
        echo -e "${RED}오류: 버전을 찾을 수 없습니다.${NC}"
        exit 1
    fi
fi

# 서버 설정 (환경 변수 또는 기본값)
SERVER_USER="${2:-ubuntu}"
SERVER_HOST="${3:-your-server.com}"
APK_SERVER_PATH="${4:-/opt/torocus/app/static/}"

APK_FILE="android_app/app/build/outputs/apk/release/chronomancer_v${VERSION}.apk"
SSH_KEY="${SSH_KEY:-~/.ssh/id_rsa}"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}APK 배포 스크립트${NC}"
echo -e "${BLUE}========================================${NC}"
echo -e "${YELLOW}버전: ${VERSION}${NC}"
echo -e "${YELLOW}서버: ${SERVER_USER}@${SERVER_HOST}${NC}"
echo -e "${YELLOW}APK 경로: ${APK_FILE}${NC}"
echo ""

# APK 파일 확인
if [ ! -f "$APK_FILE" ]; then
    echo -e "${RED}오류: APK 파일을 찾을 수 없습니다: ${APK_FILE}${NC}"
    echo "먼저 Release 빌드를 실행하세요:"
    echo "  cd android_app && ./gradlew assembleRelease"
    exit 1
fi

echo -e "${GREEN}✓ APK 파일 확인 완료${NC}"

# 서버 연결 테스트
echo -e "${YELLOW}서버 연결 테스트 중...${NC}"
if ! ssh -i "$SSH_KEY" -o ConnectTimeout=5 -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" "echo '연결 성공'" > /dev/null 2>&1; then
    echo -e "${RED}오류: 서버에 연결할 수 없습니다.${NC}"
    echo "SSH 키와 서버 정보를 확인하세요."
    exit 1
fi

echo -e "${GREEN}✓ 서버 연결 성공${NC}"

# APK 업로드
echo -e "${YELLOW}APK 업로드 중...${NC}"
scp -i "$SSH_KEY" -o StrictHostKeyChecking=no "$APK_FILE" "$SERVER_USER@$SERVER_HOST:$APK_SERVER_PATH"

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ APK 업로드 완료${NC}"
else
    echo -e "${RED}✗ APK 업로드 실패${NC}"
    exit 1
fi

# 서버 버전 업데이트
echo -e "${YELLOW}서버 버전 업데이트 중...${NC}"
./scripts/update-server-version.sh "$VERSION"

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ 서버 버전 업데이트 완료${NC}"
else
    echo -e "${YELLOW}⚠ 서버 버전 업데이트 실패 (로컬 환경일 수 있음)${NC}"
fi

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}배포 완료: ${VERSION}${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo -e "${YELLOW}다음 단계:${NC}"
echo "1. 서버에서 downloadUrl 설정 확인"
echo "2. 앱 테스트"
echo "3. 모니터링 확인"

