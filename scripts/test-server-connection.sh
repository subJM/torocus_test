#!/bin/bash

# =============================================================================
# 프로덕션 서버 연결 테스트 스크립트
# =============================================================================
# 이 스크립트는 프로덕션 서버의 접근 가능 여부를 테스트합니다.
# Android 앱의 로그인 문제 진단에 사용됩니다.

set -e

SERVER_IP="13.213.54.140"
GATEWAY_PORT="9000"
BACKEND_PORT="9001"
ADMIN_PORT="8002"

echo "=========================================="
echo "프로덕션 서버 연결 테스트"
echo "=========================================="
echo "서버 IP: $SERVER_IP"
echo "테스트 시간: $(date)"
echo ""

# 색상 정의
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 테스트 결과 카운터
PASSED=0
FAILED=0

# 테스트 함수
test_connection() {
    local name=$1
    local url=$2
    local expected_status=$3
    
    echo -n "테스트: $name ... "
    
    if response=$(curl -s -w "\n%{http_code}" --max-time 10 "$url" 2>&1); then
        http_code=$(echo "$response" | tail -n1)
        body=$(echo "$response" | sed '$d')
        
        if [ "$http_code" = "$expected_status" ] || [ "$http_code" = "200" ] || [ "$http_code" = "404" ]; then
            echo -e "${GREEN}✓ 성공${NC} (HTTP $http_code)"
            ((PASSED++))
            return 0
        else
            echo -e "${RED}✗ 실패${NC} (HTTP $http_code)"
            echo "  응답: $body"
            ((FAILED++))
            return 1
        fi
    else
        echo -e "${RED}✗ 연결 실패${NC}"
        echo "  오류: $response"
        ((FAILED++))
        return 1
    fi
}

# 1. Mobile Gateway (포트 9000) 테스트
echo "----------------------------------------"
echo "1. Mobile Gateway 테스트 (포트 9000)"
echo "----------------------------------------"
test_connection "Gateway 루트" "http://$SERVER_IP:$GATEWAY_PORT/" "200" || true
test_connection "Gateway Health" "http://$SERVER_IP:$GATEWAY_PORT/actuator/health" "200" || true

# 2. Backend App API (포트 9001) 테스트
echo ""
echo "----------------------------------------"
echo "2. Backend App API 테스트 (포트 9001)"
echo "----------------------------------------"
test_connection "Backend App Health" "http://$SERVER_IP:$BACKEND_PORT/actuator/health" "200" || true
test_connection "Backend App 루트" "http://$SERVER_IP:$BACKEND_PORT/" "200" || true

# 3. 로그인 API 엔드포인트 테스트
echo ""
echo "----------------------------------------"
echo "3. 로그인 API 엔드포인트 테스트"
echo "----------------------------------------"
echo -n "테스트: 로그인 API 엔드포인트 존재 확인 ... "

# Gateway를 통한 로그인 API 테스트 (POST 요청은 실제 로그인 없이 400/401 예상)
login_response=$(curl -s -w "\n%{http_code}" --max-time 10 -X POST \
    -H "Content-Type: application/x-www-form-urlencoded" \
    "http://$SERVER_IP:$GATEWAY_PORT/app/user/login" \
    -d "account=test&password=test&type=1" 2>&1)

login_http_code=$(echo "$login_response" | tail -n1)

if [ "$login_http_code" = "400" ] || [ "$login_http_code" = "401" ] || [ "$login_http_code" = "200" ]; then
    echo -e "${GREEN}✓ 엔드포인트 접근 가능${NC} (HTTP $login_http_code)"
    echo "  참고: 400/401 응답은 정상입니다 (인증 정보 없음)"
    ((PASSED++))
else
    echo -e "${RED}✗ 엔드포인트 접근 불가${NC} (HTTP $login_http_code)"
    ((FAILED++))
fi

# 4. Backend App 직접 접근 테스트
echo ""
echo "----------------------------------------"
echo "4. Backend App 직접 접근 테스트"
echo "----------------------------------------"
test_connection "Backend 직접 로그인 API" "http://$SERVER_IP:$BACKEND_PORT/app/user/login" "400" || true

# 5. 네트워크 연결 기본 테스트
echo ""
echo "----------------------------------------"
echo "5. 네트워크 기본 연결 테스트"
echo "----------------------------------------"
echo -n "테스트: 서버 핑 테스트 ... "
if ping -c 2 -W 2 "$SERVER_IP" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ 성공${NC}"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠ 부분 실패${NC} (ICMP가 차단되었을 수 있음, HTTP 테스트는 계속 진행)"
fi

echo -n "테스트: 포트 9000 열림 확인 ... "
if timeout 3 bash -c "echo > /dev/tcp/$SERVER_IP/$GATEWAY_PORT" 2>/dev/null; then
    echo -e "${GREEN}✓ 포트 열림${NC}"
    ((PASSED++))
else
    echo -e "${RED}✗ 포트 닫힘 또는 접근 불가${NC}"
    ((FAILED++))
fi

echo -n "테스트: 포트 9001 열림 확인 ... "
if timeout 3 bash -c "echo > /dev/tcp/$SERVER_IP/$BACKEND_PORT" 2>/dev/null; then
    echo -e "${GREEN}✓ 포트 열림${NC}"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠ 포트 닫힘${NC} (내부 네트워크만 접근 가능할 수 있음)"
fi

# 결과 요약
echo ""
echo "=========================================="
echo "테스트 결과 요약"
echo "=========================================="
echo -e "성공: ${GREEN}$PASSED${NC}"
echo -e "실패: ${RED}$FAILED${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ 모든 테스트 통과${NC}"
    echo "서버 연결이 정상입니다."
    exit 0
elif [ $FAILED -le 2 ]; then
    echo -e "${YELLOW}⚠ 일부 테스트 실패${NC}"
    echo "대부분의 연결은 정상이지만 일부 문제가 있을 수 있습니다."
    exit 1
else
    echo -e "${RED}✗ 여러 테스트 실패${NC}"
    echo "서버 연결에 문제가 있습니다. 다음을 확인하세요:"
    echo "  1. 서버가 실행 중인지 확인"
    echo "  2. 방화벽 설정 확인"
    echo "  3. 네트워크 연결 확인"
    exit 2
fi






