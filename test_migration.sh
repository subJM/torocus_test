#!/bin/bash
# 테스트 유저 주소 마이그레이션 테스트 스크립트

echo "=== 테스트 유저 주소 마이그레이션 ==="
echo ""

# 관리자 API 엔드포인트 (인증 필요할 수 있음)
ADMIN_API="http://localhost:8002/admin/userWallet/migrate/addresses?limit=10"

echo "API 호출: POST $ADMIN_API"
echo ""

# API 호출 (인증 토큰이 필요할 수 있음)
response=$(curl -s -X POST "$ADMIN_API" \
  -H "Content-Type: application/json" \
  -w "\nHTTP_CODE:%{http_code}")

http_code=$(echo "$response" | grep "HTTP_CODE" | cut -d: -f2)
body=$(echo "$response" | sed '/HTTP_CODE/d')

echo "HTTP Status: $http_code"
echo "Response: $body"
echo ""

if [ "$http_code" = "200" ]; then
    echo "✅ 마이그레이션 성공"
else
    echo "❌ 마이그레이션 실패 (인증 필요할 수 있음)"
    echo ""
    echo "대안: 백엔드 서비스를 직접 호출하거나"
    echo "     앱에서 각 유저가 로그인하면 자동으로 주소가 생성됩니다."
fi

