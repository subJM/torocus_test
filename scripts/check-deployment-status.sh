#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# 배포 상태 확인 스크립트
# =============================================================================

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
echo -e "${BLUE}║      📊 배포 상태 확인                                    ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Docker Compose 명령어 확인
if command -v docker compose &> /dev/null; then
    DOCKER_COMPOSE_CMD="docker compose"
else
    DOCKER_COMPOSE_CMD="docker-compose"
fi

# =============================================================================
# 1. 컨테이너 상태
# =============================================================================
echo -e "${CYAN}[1/4] 컨테이너 상태${NC}"
$DOCKER_COMPOSE_CMD ps
echo ""

# =============================================================================
# 2. 서비스 헬스 체크
# =============================================================================
echo -e "${CYAN}[2/4] 서비스 헬스 체크${NC}"

SERVICES=(
    "torocus-mysql:MySQL"
    "torocus-redis:Redis"
    "torocus-backend-app:Backend App"
    "torocus-backend-admin:Backend Admin"
    "torocus-frontend:Frontend"
)

for service_info in "${SERVICES[@]}"; do
    IFS=':' read -r container_name display_name <<< "$service_info"
    
    if docker ps --format '{{.Names}}' | grep -q "^${container_name}$"; then
        HEALTH=$(docker inspect -f '{{.State.Health.Status}}' "$container_name" 2>/dev/null || echo "no-healthcheck")
        STATUS=$(docker inspect -f '{{.State.Status}}' "$container_name" 2>/dev/null || echo "unknown")
        
        if [ "$STATUS" = "running" ]; then
            if [ "$HEALTH" = "healthy" ]; then
                echo -e "${GREEN}✓ ${display_name}: 실행 중 (healthy)${NC}"
            elif [ "$HEALTH" = "no-healthcheck" ]; then
                echo -e "${GREEN}✓ ${display_name}: 실행 중${NC}"
            else
                echo -e "${YELLOW}⚠ ${display_name}: 실행 중 (${HEALTH})${NC}"
            fi
        else
            echo -e "${RED}✗ ${display_name}: ${STATUS}${NC}"
        fi
    else
        echo -e "${RED}✗ ${display_name}: 컨테이너 없음${NC}"
    fi
done

echo ""

# =============================================================================
# 3. 포트 확인
# =============================================================================
echo -e "${CYAN}[3/4] 포트 확인${NC}"

if [ -f .env ]; then
    set -a
    source .env
    set +a
    
    PORTS=(
        "${BACKEND_APP_PORT:-9001}:Backend App"
        "${BACKEND_ADMIN_PORT:-8002}:Backend Admin"
        "${FRONTEND_PORT:-8060}:Frontend"
        "9000:Mobile Gateway"
    )
    
    for port_info in "${PORTS[@]}"; do
        IFS=':' read -r port display_name <<< "$port_info"
        
        if command -v lsof &> /dev/null; then
            if lsof -ti:${port} &>/dev/null; then
                echo -e "${GREEN}✓ ${display_name} (포트 ${port}): 사용 중${NC}"
            else
                echo -e "${YELLOW}⚠ ${display_name} (포트 ${port}): 사용 안 함${NC}"
            fi
        elif command -v ss &> /dev/null; then
            if ss -tuln | grep -q ":${port} "; then
                echo -e "${GREEN}✓ ${display_name} (포트 ${port}): 사용 중${NC}"
            else
                echo -e "${YELLOW}⚠ ${display_name} (포트 ${port}): 사용 안 함${NC}"
            fi
        else
            echo -e "${CYAN}ℹ ${display_name} (포트 ${port}): 확인 불가${NC}"
        fi
    done
fi

echo ""

# =============================================================================
# 4. FCM 설정 확인
# =============================================================================
echo -e "${CYAN}[4/4] FCM 설정 확인${NC}"

if docker ps --format '{{.Names}}' | grep -q "^torocus-backend-app$"; then
    if docker exec torocus-backend-app env 2>/dev/null | grep -q "FCM_SERVER_KEY"; then
        FCM_KEY=$(docker exec torocus-backend-app env 2>/dev/null | grep "FCM_SERVER_KEY" | cut -d'=' -f2)
        if [ ! -z "$FCM_KEY" ]; then
            KEY_LENGTH=${#FCM_KEY}
            echo -e "${GREEN}✓ FCM_SERVER_KEY가 컨테이너에 설정되어 있습니다 (길이: ${KEY_LENGTH}자)${NC}"
        else
            echo -e "${RED}✗ FCM_SERVER_KEY가 비어있습니다${NC}"
        fi
    else
        echo -e "${RED}✗ FCM_SERVER_KEY가 컨테이너에 없습니다${NC}"
    fi
else
    echo -e "${YELLOW}⚠ Backend 앱 컨테이너가 실행 중이지 않습니다${NC}"
fi

echo ""

# =============================================================================
# 결과 요약
# =============================================================================
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${BLUE}📊 배포 상태 요약${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

RUNNING_COUNT=$(docker ps --format '{{.Names}}' 2>/dev/null | grep -c "torocus-" || echo "0")
TOTAL_COUNT=6

# 숫자로 변환 (공백 제거)
RUNNING_COUNT=$(echo "$RUNNING_COUNT" | tr -d ' ')

if [ "$RUNNING_COUNT" -eq "$TOTAL_COUNT" ] 2>/dev/null; then
    echo -e "${GREEN}✅ 모든 서비스가 실행 중입니다! (${RUNNING_COUNT}/${TOTAL_COUNT})${NC}"
    echo ""
    echo -e "${CYAN}다음 단계:${NC}"
    echo -e "  1. FCM 설정 검증: ${CYAN}./scripts/verify-fcm-setup.sh${NC}"
    echo -e "  2. 푸시 알림 테스트: ${CYAN}./scripts/test-push-notification.sh${NC}"
    echo -e "  3. 로그 확인: ${CYAN}docker compose logs -f${NC}"
elif [ "$RUNNING_COUNT" -gt 0 ]; then
    echo -e "${YELLOW}⚠ 일부 서비스가 실행 중입니다 (${RUNNING_COUNT}/${TOTAL_COUNT})${NC}"
    echo -e "${CYAN}  로그를 확인하세요: ${CYAN}docker compose logs${NC}"
else
    echo -e "${RED}✗ 서비스가 실행되지 않았습니다${NC}"
    echo -e "${CYAN}  배포를 다시 시도하세요: ${CYAN}./scripts/deploy-production.sh${NC}"
fi

echo ""

