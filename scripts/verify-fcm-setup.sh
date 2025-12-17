#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# FCM 설정 검증 스크립트
# =============================================================================

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"

echo "🔍 FCM 설정 검증 시작..."
echo ""

# 색상 정의
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

ERROR_COUNT=0
WARNING_COUNT=0

# =============================================================================
# 1. .env 파일 확인
# =============================================================================
echo -e "${CYAN}[1/6] .env 파일 확인${NC}"

if [ ! -f .env ]; then
    echo -e "${RED}✗ .env 파일이 없습니다!${NC}"
    ERROR_COUNT=$((ERROR_COUNT + 1))
else
    echo -e "${GREEN}✓ .env 파일 존재${NC}"
    
    if grep -q "^FCM_SERVER_KEY=" .env; then
        FCM_KEY=$(grep "^FCM_SERVER_KEY=" .env | cut -d'=' -f2)
        if [ -z "$FCM_KEY" ]; then
            echo -e "${RED}✗ FCM_SERVER_KEY가 비어있습니다!${NC}"
            ERROR_COUNT=$((ERROR_COUNT + 1))
        else
            KEY_LENGTH=${#FCM_KEY}
            echo -e "${GREEN}✓ FCM_SERVER_KEY 설정됨 (길이: ${KEY_LENGTH}자)${NC}"
            if [ "$KEY_LENGTH" -lt 40 ]; then
                echo -e "${YELLOW}⚠ FCM Server Key가 너무 짧습니다. 올바른 키인지 확인하세요.${NC}"
                WARNING_COUNT=$((WARNING_COUNT + 1))
            fi
        fi
    else
        echo -e "${RED}✗ FCM_SERVER_KEY가 .env 파일에 없습니다!${NC}"
        ERROR_COUNT=$((ERROR_COUNT + 1))
    fi
fi
echo ""

# =============================================================================
# 2. Backend 설정 파일 확인
# =============================================================================
echo -e "${CYAN}[2/6] Backend 설정 파일 확인${NC}"

APP_YML="torocus_backend/torocus-starter-app/src/main/resources/application-docker.yml"
if [ -f "$APP_YML" ]; then
    if grep -q "fcm:" "$APP_YML" && grep -q "FCM_SERVER_KEY" "$APP_YML"; then
        echo -e "${GREEN}✓ application-docker.yml에 FCM 설정이 있습니다${NC}"
    else
        echo -e "${RED}✗ application-docker.yml에 FCM 설정이 없습니다!${NC}"
        ERROR_COUNT=$((ERROR_COUNT + 1))
    fi
else
    echo -e "${YELLOW}⚠ application-docker.yml 파일을 찾을 수 없습니다${NC}"
    WARNING_COUNT=$((WARNING_COUNT + 1))
fi

# FcmPushServiceImpl 확인
FCM_SERVICE="torocus_backend/torocus-service/src/main/java/com/brsx/torocus/service/impl/FcmPushServiceImpl.java"
if [ -f "$FCM_SERVICE" ]; then
    if grep -q "@Value.*fcm.server.key" "$FCM_SERVICE"; then
        echo -e "${GREEN}✓ FcmPushServiceImpl이 올바르게 설정되어 있습니다${NC}"
    else
        echo -e "${RED}✗ FcmPushServiceImpl에 FCM 설정이 없습니다!${NC}"
        ERROR_COUNT=$((ERROR_COUNT + 1))
    fi
else
    echo -e "${RED}✗ FcmPushServiceImpl 파일을 찾을 수 없습니다!${NC}"
    ERROR_COUNT=$((ERROR_COUNT + 1))
fi
echo ""

# =============================================================================
# 3. Android 앱 설정 확인
# =============================================================================
echo -e "${CYAN}[3/6] Android 앱 설정 확인${NC}"

GOOGLE_SERVICES="android_app/app/google-services.json"
if [ -f "$GOOGLE_SERVICES" ]; then
    echo -e "${GREEN}✓ google-services.json 파일이 있습니다${NC}"
    
    # 프로젝트 정보 확인
    if grep -q "project_id" "$GOOGLE_SERVICES"; then
        PROJECT_ID=$(grep -o '"project_id": "[^"]*"' "$GOOGLE_SERVICES" | cut -d'"' -f4)
        echo -e "${GREEN}  프로젝트 ID: ${PROJECT_ID}${NC}"
    fi
    
    if grep -q "package_name" "$GOOGLE_SERVICES"; then
        PACKAGE_NAME=$(grep -o '"package_name": "[^"]*"' "$GOOGLE_SERVICES" | cut -d'"' -f4)
        if [ "$PACKAGE_NAME" = "com.torocus23" ]; then
            echo -e "${GREEN}  패키지명: ${PACKAGE_NAME} ✓${NC}"
        else
            echo -e "${YELLOW}  패키지명: ${PACKAGE_NAME} (예상: com.torocus23)${NC}"
            WARNING_COUNT=$((WARNING_COUNT + 1))
        fi
    fi
else
    echo -e "${RED}✗ google-services.json 파일이 없습니다!${NC}"
    ERROR_COUNT=$((ERROR_COUNT + 1))
fi

# build.gradle 확인
BUILD_GRADLE="android_app/app/build.gradle"
if [ -f "$BUILD_GRADLE" ]; then
    if grep -q "com.google.gms.google-services" "$BUILD_GRADLE"; then
        echo -e "${GREEN}✓ build.gradle에 Google Services 플러그인이 적용되어 있습니다${NC}"
    else
        echo -e "${RED}✗ build.gradle에 Google Services 플러그인이 없습니다!${NC}"
        ERROR_COUNT=$((ERROR_COUNT + 1))
    fi
else
    echo -e "${YELLOW}⚠ build.gradle 파일을 찾을 수 없습니다${NC}"
    WARNING_COUNT=$((WARNING_COUNT + 1))
fi
echo ""

# =============================================================================
# 4. 푸시 기능 사용 위치 확인
# =============================================================================
echo -e "${CYAN}[4/6] 푸시 기능 사용 위치 확인${NC}"

PUSH_FILES=(
    "torocus_backend/torocus-service/src/main/java/com/brsx/torocus/task/SendPushTask.java"
    "torocus_backend/torocus-service/src/main/java/com/brsx/torocus/task/LinkMsgTask.java"
)

FOUND_COUNT=0
for file in "${PUSH_FILES[@]}"; do
    if [ -f "$file" ]; then
        if grep -q "fcmPushService\|FcmPushService" "$file"; then
            echo -e "${GREEN}✓ $(basename "$file")에서 FCM 사용${NC}"
            FOUND_COUNT=$((FOUND_COUNT + 1))
        fi
    fi
done

if [ "$FOUND_COUNT" -gt 0 ]; then
    echo -e "${GREEN}✓ 총 ${FOUND_COUNT}개 파일에서 FCM 푸시 기능 사용${NC}"
else
    echo -e "${YELLOW}⚠ FCM 푸시 기능을 사용하는 파일을 찾을 수 없습니다${NC}"
    WARNING_COUNT=$((WARNING_COUNT + 1))
fi
echo ""

# =============================================================================
# 5. Docker 환경 변수 확인 (Docker 사용 시)
# =============================================================================
echo -e "${CYAN}[5/6] Docker 환경 변수 확인${NC}"

if command -v docker &> /dev/null && docker ps &> /dev/null; then
    if docker ps | grep -q "torocus-backend-app"; then
        echo -e "${GREEN}✓ Backend 앱 컨테이너가 실행 중입니다${NC}"
        
        # 컨테이너 내부 환경 변수 확인
        if docker exec torocus-backend-app env | grep -q "FCM_SERVER_KEY"; then
            echo -e "${GREEN}✓ 컨테이너에 FCM_SERVER_KEY 환경 변수가 설정되어 있습니다${NC}"
        else
            echo -e "${YELLOW}⚠ 컨테이너에 FCM_SERVER_KEY 환경 변수가 없습니다${NC}"
            echo -e "${YELLOW}  컨테이너를 재시작해야 할 수 있습니다: docker compose restart backend-app${NC}"
            WARNING_COUNT=$((WARNING_COUNT + 1))
        fi
    else
        echo -e "${YELLOW}⚠ Backend 앱 컨테이너가 실행 중이지 않습니다${NC}"
        WARNING_COUNT=$((WARNING_COUNT + 1))
    fi
else
    echo -e "${CYAN}ℹ Docker가 설치되어 있지 않거나 실행 중이 아닙니다 (로컬 개발 환경일 수 있음)${NC}"
fi
echo ""

# =============================================================================
# 6. FCM API 연결 테스트 (선택사항)
# =============================================================================
echo -e "${CYAN}[6/6] FCM API 연결 테스트${NC}"

if [ -f .env ] && grep -q "^FCM_SERVER_KEY=" .env; then
    FCM_KEY=$(grep "^FCM_SERVER_KEY=" .env | cut -d'=' -f2)
    if [ ! -z "$FCM_KEY" ]; then
        echo -e "${CYAN}  FCM API 연결 테스트 중...${NC}"
        
        # 간단한 테스트 요청 (실제 토큰 없이)
        RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
            -H "Authorization: key=${FCM_KEY}" \
            -H "Content-Type: application/json" \
            -d '{"to":"invalid_token_for_testing"}' \
            https://fcm.googleapis.com/fcm/send 2>/dev/null || echo "ERROR")
        
        HTTP_CODE=$(echo "$RESPONSE" | tail -n1)
        
        if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "400" ]; then
            # 400은 토큰이 잘못되었을 때이지만, API 연결은 성공한 것
            echo -e "${GREEN}✓ FCM API 연결 성공 (HTTP ${HTTP_CODE})${NC}"
            echo -e "${GREEN}  FCM Server Key가 유효합니다${NC}"
        elif [ "$HTTP_CODE" = "401" ]; then
            echo -e "${RED}✗ FCM API 인증 실패 (HTTP 401)${NC}"
            echo -e "${RED}  FCM Server Key가 유효하지 않거나 만료되었습니다!${NC}"
            ERROR_COUNT=$((ERROR_COUNT + 1))
        else
            echo -e "${YELLOW}⚠ FCM API 연결 테스트 실패 (HTTP ${HTTP_CODE})${NC}"
            echo -e "${YELLOW}  네트워크 문제이거나 FCM 서버 문제일 수 있습니다${NC}"
            WARNING_COUNT=$((WARNING_COUNT + 1))
        fi
    fi
else
    echo -e "${CYAN}ℹ FCM Server Key가 없어 연결 테스트를 건너뜁니다${NC}"
fi
echo ""

# =============================================================================
# 결과 요약
# =============================================================================
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📊 검증 결과 요약"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

if [ "$ERROR_COUNT" -eq 0 ] && [ "$WARNING_COUNT" -eq 0 ]; then
    echo -e "${GREEN}✅ 모든 검증 항목이 통과되었습니다!${NC}"
    echo -e "${GREEN}FCM 설정이 올바르게 구성되어 있습니다.${NC}"
    echo ""
    echo -e "${CYAN}다음 단계:${NC}"
    echo "  1. Backend 서버가 실행 중인지 확인"
    echo "  2. Android 앱에서 FCM 토큰이 수신되는지 확인"
    echo "  3. 실제 푸시 알림 전송 테스트"
    exit 0
elif [ "$ERROR_COUNT" -eq 0 ]; then
    echo -e "${YELLOW}⚠ 경고 ${WARNING_COUNT}개 발견${NC}"
    echo -e "${GREEN}✓ 치명적인 오류는 없습니다${NC}"
    echo ""
    echo -e "${CYAN}권장 사항:${NC}"
    echo "  - 위의 경고 사항을 확인하고 필요시 수정하세요"
    exit 0
else
    echo -e "${RED}✗ 오류 ${ERROR_COUNT}개 발견${NC}"
    if [ "$WARNING_COUNT" -gt 0 ]; then
        echo -e "${YELLOW}⚠ 경고 ${WARNING_COUNT}개 발견${NC}"
    fi
    echo ""
    echo -e "${RED}다음 사항을 확인하세요:${NC}"
    echo "  1. .env 파일에 FCM_SERVER_KEY가 올바르게 설정되어 있는지"
    echo "  2. Backend 설정 파일이 올바른지"
    echo "  3. Android 앱의 google-services.json이 올바른지"
    echo ""
    echo -e "${CYAN}자세한 내용은 docs/FIREBASE_SETUP_GUIDE.md를 참고하세요${NC}"
    exit 1
fi

