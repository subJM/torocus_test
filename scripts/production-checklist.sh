#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# 프로덕션 배포 전 체크리스트 스크립트
# =============================================================================
# 프로덕션 서버에 배포하기 전에 모든 필수 사항을 확인합니다.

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
echo -e "${BLUE}║      ✅ 프로덕션 배포 전 체크리스트                      ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

CHECK_COUNT=0
PASS_COUNT=0
FAIL_COUNT=0

# 체크 함수
check_item() {
    CHECK_COUNT=$((CHECK_COUNT + 1))
    if [ "$1" = "true" ] || [ "$1" = "0" ]; then
        echo -e "${GREEN}✓ [$CHECK_COUNT] $2${NC}"
        PASS_COUNT=$((PASS_COUNT + 1))
        return 0
    else
        echo -e "${RED}✗ [$CHECK_COUNT] $2${NC}"
        FAIL_COUNT=$((FAIL_COUNT + 1))
        return 1
    fi
}

# =============================================================================
# 1. 필수 파일 확인
# =============================================================================
echo -e "${CYAN}[1/7] 필수 파일 확인${NC}"

check_item "$([ -f .env ] && echo true || echo false)" ".env 파일 존재"
check_item "$([ -f docker-compose.yml ] && echo true || echo false)" "docker-compose.yml 파일 존재"
check_item "$([ -f android_app/app/google-services.json ] && echo true || echo false)" "google-services.json 파일 존재"
check_item "$([ -f scripts/deploy-production.sh ] && echo true || echo false)" "배포 스크립트 존재"
check_item "$([ -f scripts/verify-fcm-setup.sh ] && echo true || echo false)" "FCM 검증 스크립트 존재"

echo ""

# =============================================================================
# 2. 환경 변수 확인
# =============================================================================
echo -e "${CYAN}[2/7] 환경 변수 확인${NC}"

if [ -f .env ]; then
    set -a
    source .env
    set +a
    
    check_item "$([ ! -z "${FCM_SERVER_KEY:-}" ] && echo true || echo false)" "FCM_SERVER_KEY 설정"
    check_item "$([ ! -z "${DB_ROOT_PASSWORD:-}" ] && echo true || echo false)" "DB_ROOT_PASSWORD 설정"
    check_item "$([ ! -z "${DB_PASSWORD:-}" ] && echo true || echo false)" "DB_PASSWORD 설정"
    check_item "$([ ! -z "${REDIS_PASSWORD:-}" ] && echo true || echo false)" "REDIS_PASSWORD 설정"
    check_item "$([ ! -z "${BACKEND_APP_PORT:-}" ] && echo true || echo false)" "BACKEND_APP_PORT 설정"
    check_item "$([ ! -z "${BACKEND_ADMIN_PORT:-}" ] && echo true || echo false)" "BACKEND_ADMIN_PORT 설정"
    check_item "$([ ! -z "${FRONTEND_PORT:-}" ] && echo true || echo false)" "FRONTEND_PORT 설정"
else
    echo -e "${RED}✗ .env 파일이 없어 환경 변수를 확인할 수 없습니다${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi

echo ""

# =============================================================================
# 3. Docker 환경 확인
# =============================================================================
echo -e "${CYAN}[3/7] Docker 환경 확인${NC}"

if command -v docker &> /dev/null; then
    check_item "true" "Docker 설치됨"
    DOCKER_VERSION=$(docker --version 2>/dev/null || echo "")
    echo -e "${CYAN}  버전: ${DOCKER_VERSION}${NC}"
else
    check_item "false" "Docker 설치됨"
fi

if command -v docker compose &> /dev/null || command -v docker-compose &> /dev/null; then
    check_item "true" "Docker Compose 설치됨"
else
    check_item "false" "Docker Compose 설치됨"
fi

echo ""

# =============================================================================
# 4. FCM 설정 확인
# =============================================================================
echo -e "${CYAN}[4/7] FCM 설정 확인${NC}"

if [ -f android_app/app/google-services.json ]; then
    if grep -q "project_id" android_app/app/google-services.json; then
        PROJECT_ID=$(grep -o '"project_id": "[^"]*"' android_app/app/google-services.json | cut -d'"' -f4)
        check_item "true" "Firebase 프로젝트 ID: ${PROJECT_ID}"
    else
        check_item "false" "Firebase 프로젝트 ID 확인"
    fi
    
    if grep -q "package_name" android_app/app/google-services.json; then
        PACKAGE_NAME=$(grep -o '"package_name": "[^"]*"' android_app/app/google-services.json | cut -d'"' -f4)
        if [ "$PACKAGE_NAME" = "com.torocus23" ]; then
            check_item "true" "패키지명: ${PACKAGE_NAME}"
        else
            check_item "false" "패키지명 불일치 (예상: com.torocus23, 실제: ${PACKAGE_NAME})"
        fi
    else
        check_item "false" "패키지명 확인"
    fi
else
    check_item "false" "google-services.json 파일 확인"
fi

if [ -f .env ] && grep -q "^FCM_SERVER_KEY=" .env; then
    FCM_KEY=$(grep "^FCM_SERVER_KEY=" .env | cut -d'=' -f2)
    if [ ! -z "$FCM_KEY" ]; then
        KEY_LENGTH=${#FCM_KEY}
        if [ "$KEY_LENGTH" -ge 40 ]; then
            check_item "true" "FCM Server Key 설정됨 (길이: ${KEY_LENGTH}자)"
        else
            check_item "false" "FCM Server Key가 너무 짧습니다 (길이: ${KEY_LENGTH}자)"
        fi
    else
        check_item "false" "FCM Server Key가 비어있습니다"
    fi
else
    check_item "false" "FCM Server Key 설정 확인"
fi

echo ""

# =============================================================================
# 5. Backend 설정 확인
# =============================================================================
echo -e "${CYAN}[5/7] Backend 설정 확인${NC}"

APP_YML="torocus_backend/torocus-starter-app/src/main/resources/application-docker.yml"
if [ -f "$APP_YML" ]; then
    if grep -q "fcm:" "$APP_YML" && grep -q "FCM_SERVER_KEY" "$APP_YML"; then
        check_item "true" "application-docker.yml에 FCM 설정 있음"
    else
        check_item "false" "application-docker.yml에 FCM 설정 없음"
    fi
else
    check_item "false" "application-docker.yml 파일 확인"
fi

FCM_SERVICE="torocus_backend/torocus-service/src/main/java/com/brsx/torocus/service/impl/FcmPushServiceImpl.java"
if [ -f "$FCM_SERVICE" ]; then
    if grep -q "@Value.*fcm.server.key" "$FCM_SERVICE"; then
        check_item "true" "FcmPushServiceImpl 설정 확인"
    else
        check_item "false" "FcmPushServiceImpl 설정 확인"
    fi
else
    check_item "false" "FcmPushServiceImpl 파일 확인"
fi

echo ""

# =============================================================================
# 6. 스크립트 실행 권한 확인
# =============================================================================
echo -e "${CYAN}[6/7] 스크립트 실행 권한 확인${NC}"

SCRIPTS=(
    "scripts/deploy-production.sh"
    "scripts/verify-fcm-setup.sh"
    "scripts/test-push-notification.sh"
    "scripts/monitor-fcm-logs.sh"
    "start.sh"
)

for script in "${SCRIPTS[@]}"; do
    if [ -f "$script" ]; then
        if [ -x "$script" ]; then
            check_item "true" "$(basename "$script") 실행 권한"
        else
            echo -e "${YELLOW}  ⚠ $script에 실행 권한 부여 중...${NC}"
            chmod +x "$script"
            check_item "true" "$(basename "$script") 실행 권한 (부여됨)"
        fi
    else
        check_item "false" "$(basename "$script") 파일 존재"
    fi
done

echo ""

# =============================================================================
# 7. 네트워크 및 포트 확인
# =============================================================================
echo -e "${CYAN}[7/7] 네트워크 및 포트 확인${NC}"

if [ -f .env ]; then
    set -a
    source .env
    set +a
    
    PORTS=(
        "${BACKEND_APP_PORT:-9001}"
        "${BACKEND_ADMIN_PORT:-8002}"
        "${FRONTEND_PORT:-8060}"
        "9000"
    )
    
    for port in "${PORTS[@]}"; do
        if command -v netstat &> /dev/null; then
            if netstat -tuln 2>/dev/null | grep -q ":${port} "; then
                check_item "false" "포트 ${port}이 이미 사용 중입니다"
            else
                check_item "true" "포트 ${port} 사용 가능"
            fi
        elif command -v ss &> /dev/null; then
            if ss -tuln 2>/dev/null | grep -q ":${port} "; then
                check_item "false" "포트 ${port}이 이미 사용 중입니다"
            else
                check_item "true" "포트 ${port} 사용 가능"
            fi
        else
            check_item "true" "포트 ${port} 확인 (netstat/ss 없음)"
        fi
    done
fi

echo ""

# =============================================================================
# 결과 요약
# =============================================================================
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${BLUE}📊 체크리스트 결과 요약${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo -e "총 체크 항목: ${CYAN}${CHECK_COUNT}${NC}"
echo -e "통과: ${GREEN}${PASS_COUNT}${NC}"
echo -e "실패: ${RED}${FAIL_COUNT}${NC}"
echo ""

if [ "$FAIL_COUNT" -eq 0 ]; then
    echo -e "${GREEN}✅ 모든 체크 항목이 통과되었습니다!${NC}"
    echo -e "${GREEN}프로덕션 배포를 진행할 수 있습니다.${NC}"
    echo ""
    echo -e "${CYAN}다음 단계:${NC}"
    echo -e "  1. ${CYAN}./scripts/deploy-production.sh${NC} 실행"
    echo -e "  2. ${CYAN}./scripts/verify-fcm-setup.sh${NC} 실행"
    echo -e "  3. ${CYAN}./scripts/test-push-notification.sh${NC} 실행"
    exit 0
else
    echo -e "${RED}✗ ${FAIL_COUNT}개의 항목이 실패했습니다.${NC}"
    echo -e "${YELLOW}위의 실패 항목을 수정한 후 다시 실행하세요.${NC}"
    exit 1
fi

