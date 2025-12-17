#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# 푸시 알림 테스트 스크립트
# =============================================================================
# 실제 FCM 푸시 알림이 정상 작동하는지 테스트합니다.

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"

# 색상 정의
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║      📱 FCM 푸시 알림 테스트                            ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# =============================================================================
# 1. 환경 변수 확인
# =============================================================================
echo -e "${CYAN}[1/4] 환경 변수 확인 중...${NC}"

if [ ! -f .env ]; then
    echo -e "${RED}✗ .env 파일이 없습니다!${NC}"
    exit 1
fi

set -a
source .env
set +a

if [ -z "${FCM_SERVER_KEY:-}" ]; then
    echo -e "${RED}✗ FCM_SERVER_KEY가 설정되지 않았습니다!${NC}"
    exit 1
fi

echo -e "${GREEN}✓ FCM_SERVER_KEY 확인됨${NC}"
echo ""

# =============================================================================
# 2. Backend 서비스 확인
# =============================================================================
echo -e "${CYAN}[2/4] Backend 서비스 확인 중...${NC}"

BACKEND_URL="http://localhost:${BACKEND_APP_PORT:-9001}"
HEALTH_URL="${BACKEND_URL}/actuator/health"

if curl -sf "$HEALTH_URL" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Backend 서비스가 실행 중입니다${NC}"
else
    echo -e "${RED}✗ Backend 서비스에 연결할 수 없습니다!${NC}"
    echo -e "${YELLOW}  URL: ${BACKEND_URL}${NC}"
    echo -e "${YELLOW}  Docker 컨테이너가 실행 중인지 확인하세요: docker compose ps${NC}"
    exit 1
fi
echo ""

# =============================================================================
# 3. FCM 토큰 입력
# =============================================================================
echo -e "${CYAN}[3/4] FCM 토큰 입력${NC}"
echo -e "${YELLOW}Android 앱에서 FCM 토큰을 가져와서 입력하세요.${NC}"
echo -e "${YELLOW}Android Studio Logcat에서 'FCM: new token:' 로그를 확인하세요.${NC}"
echo ""
read -p "FCM 토큰을 입력하세요: " FCM_TOKEN

if [ -z "$FCM_TOKEN" ]; then
    echo -e "${RED}✗ FCM 토큰이 입력되지 않았습니다!${NC}"
    exit 1
fi

echo -e "${GREEN}✓ FCM 토큰 입력됨${NC}"
echo ""

# =============================================================================
# 4. 푸시 알림 전송 테스트
# =============================================================================
echo -e "${CYAN}[4/4] 푸시 알림 전송 테스트 중...${NC}"

# 직접 FCM API 호출 테스트
TEST_TITLE="Torocus 테스트 알림"
TEST_BODY="이것은 FCM 푸시 알림 테스트입니다. $(date '+%Y-%m-%d %H:%M:%S')"

echo -e "${CYAN}  FCM API로 직접 전송 테스트...${NC}"

RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
    -H "Authorization: key=${FCM_SERVER_KEY}" \
    -H "Content-Type: application/json" \
    -d "{
        \"to\": \"${FCM_TOKEN}\",
        \"notification\": {
            \"title\": \"${TEST_TITLE}\",
            \"body\": \"${TEST_BODY}\"
        },
        \"data\": {
            \"test\": \"true\",
            \"timestamp\": \"$(date +%s)\"
        }
    }" \
    https://fcm.googleapis.com/fcm/send 2>&1)

HTTP_CODE=$(echo "$RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✓ 푸시 알림 전송 성공! (HTTP 200)${NC}"
    
    # 응답 확인
    if echo "$RESPONSE_BODY" | grep -q '"success":1'; then
        echo -e "${GREEN}✓ FCM 서버에서 성공 응답을 받았습니다${NC}"
    elif echo "$RESPONSE_BODY" | grep -q '"success":0'; then
        ERROR_MSG=$(echo "$RESPONSE_BODY" | grep -o '"error":"[^"]*"' | cut -d'"' -f4 || echo "알 수 없는 오류")
        echo -e "${YELLOW}⚠ FCM 서버에서 실패 응답: ${ERROR_MSG}${NC}"
        
        if echo "$ERROR_MSG" | grep -q "InvalidRegistration\|NotRegistered"; then
            echo -e "${YELLOW}  → FCM 토큰이 유효하지 않거나 만료되었습니다.${NC}"
            echo -e "${YELLOW}  → Android 앱에서 새로운 토큰을 받아서 다시 시도하세요.${NC}"
        elif echo "$ERROR_MSG" | grep -q "InvalidApiKey"; then
            echo -e "${RED}  → FCM Server Key가 유효하지 않습니다!${NC}"
            echo -e "${RED}  → Firebase Console에서 올바른 키를 확인하세요.${NC}"
        fi
    fi
    
    echo ""
    echo -e "${CYAN}응답 내용:${NC}"
    echo "$RESPONSE_BODY" | python3 -m json.tool 2>/dev/null || echo "$RESPONSE_BODY"
    
elif [ "$HTTP_CODE" = "401" ]; then
    echo -e "${RED}✗ FCM 인증 실패 (HTTP 401)${NC}"
    echo -e "${RED}  FCM Server Key가 유효하지 않거나 만료되었습니다!${NC}"
    echo -e "${YELLOW}  Firebase Console에서 새로운 키를 확인하세요.${NC}"
    exit 1
else
    echo -e "${RED}✗ 푸시 알림 전송 실패 (HTTP ${HTTP_CODE})${NC}"
    echo -e "${YELLOW}응답: ${RESPONSE_BODY}${NC}"
    exit 1
fi

echo ""

# =============================================================================
# 결과 요약
# =============================================================================
echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║      ✅ 푸시 알림 테스트 완료                          ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

echo -e "${GREEN}📱 다음 단계:${NC}"
echo -e "  1. Android 앱이 백그라운드에 있는지 확인"
echo -e "  2. 알림이 수신되는지 확인"
echo -e "  3. 알림을 탭하여 앱이 열리는지 확인"
echo ""

echo -e "${CYAN}💡 팁:${NC}"
echo -e "  - 알림이 수신되지 않으면 Android 앱의 알림 권한을 확인하세요"
echo -e "  - Android 13+ 에서는 알림 권한이 필요합니다"
echo -e "  - FCM 토큰이 만료되었을 수 있으니 앱을 재시작해보세요"
echo ""

