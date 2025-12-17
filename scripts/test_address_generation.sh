#!/bin/bash
# 테스트 유저 주소 생성 스크립트
# 백엔드 API를 통해 각 유저의 주소를 생성합니다.

BASE_URL="http://localhost:9001"
COINS=("USDT_TRC20" "TRX" "CNM" "BNB")
USER_IDS=(20000001 20000002 20000003)

echo "=== 테스트 유저 주소 생성 시작 ==="

for USER_ID in "${USER_IDS[@]}"; do
    echo ""
    echo "--- 유저 ID: $USER_ID ---"
    
    for COIN in "${COINS[@]}"; do
        echo "  코인: $COIN"
        # 주소 생성 API 호출 (세션 ID는 테스트용으로 빈 값 사용)
        RESPONSE=$(curl -s -X POST "$BASE_URL/app/userWallet/address/generate" \
            -H "Content-Type: application/x-www-form-urlencoded" \
            -H "sessionId: test-session-$USER_ID" \
            -d "coinType=$COIN" 2>&1)
        
        if echo "$RESPONSE" | grep -q "success\|address"; then
            echo "    ✅ 성공"
        else
            echo "    ❌ 실패: $RESPONSE"
        fi
        sleep 0.5
    done
done

echo ""
echo "=== 주소 생성 완료 ==="
echo "데이터베이스에서 확인:"
echo "SELECT user_id, coin_type, external_address FROM deposit_address_mapping WHERE user_id >= 20000001 ORDER BY user_id, coin_type;"

