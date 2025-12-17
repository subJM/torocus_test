#!/bin/bash
# 테스트 유저 주소 생성 스크립트
# 앱 API를 통해 각 유저의 주소를 생성합니다.

echo "=== 테스트 유저 주소 생성 ==="
echo ""

# 테스트 유저 ID 목록
USER_IDS=(20000004 20000005 20000006)
COINS=("USDT_TRC20" "TRX" "CNM" "BNB")

APP_API_BASE="http://localhost:9001/app/userWallet"

# 각 유저에 대해 주소 생성
for USER_ID in "${USER_IDS[@]}"; do
    echo "--- 유저 ID: $USER_ID ---"
    
    # 각 코인에 대해 주소 생성
    for COIN in "${COINS[@]}"; do
        echo "  코인: $COIN"
        
        # 주소 생성 API 호출 (세션 ID는 임시로 사용)
        response=$(curl -s -X POST "$APP_API_BASE/address/generate" \
            -H "Content-Type: application/x-www-form-urlencoded" \
            -H "sessionId: test-session-$USER_ID" \
            -d "coinType=$COIN" \
            -w "\nHTTP_CODE:%{http_code}")
        
        http_code=$(echo "$response" | grep "HTTP_CODE" | cut -d: -f2)
        body=$(echo "$response" | sed '/HTTP_CODE/d')
        
        if [ "$http_code" = "200" ]; then
            echo "    ✅ 성공: $body"
        else
            echo "    ❌ 실패 (HTTP $http_code): $body"
        fi
    done
    echo ""
done

echo "=== 주소 생성 완료 ==="
echo ""
echo "생성된 주소 확인:"
docker-compose exec mysql mysql -uroot -p'torocus_root_pass_2024' torocus -e "
SELECT dam.user_id, u.nickname, dam.coin_type, dam.external_address, dam.created 
FROM deposit_address_mapping dam 
LEFT JOIN user u ON dam.user_id = u.id 
WHERE u.phone IN (13800138001, 13800138002, 13800138003) 
ORDER BY dam.user_id, dam.coin_type;
" 2>&1 | grep -v "Warning"

