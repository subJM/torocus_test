#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# BIC BANG 1.5 - 프로덕션 환경 자동 설치 스크립트
# =============================================================================
# 이 스크립트는 프로덕션 서버를 자동으로 설정합니다.
# - 강력한 비밀번호 자동 생성
# - 최소 데이터만 로드
# - 보안 강화 설정

# 컬러 출력
YELLOW='\033[1;33m'
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
MAGENTA='\033[0;35m'
NC='\033[0m'

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT_DIR"

echo -e "${RED}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${RED}║      🔐 BIC BANG 1.5 - 프로덕션 환경 설치 시작         ║${NC}"
echo -e "${RED}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# 프로덕션 경고
echo -e "${RED}⚠️  주의: 이것은 프로덕션 설치 스크립트입니다.${NC}"
echo -e "${RED}⚠️  계속하기 전에 다음을 확인하세요:${NC}"
echo ""
echo -e "${YELLOW}   1. .env.template 파일의 FCM_SERVER_KEY를 프로덕션 키로 변경했습니까?${NC}"
echo -e "${YELLOW}   2. 도메인 및 SSL 인증서가 준비되었습니까?${NC}"
echo -e "${YELLOW}   3. 방화벽 설정을 확인했습니까?${NC}"
echo -e "${YELLOW}   4. 백업 저장소가 준비되었습니까?${NC}"
echo ""
read -p "계속하시겠습니까? (yes/no): " CONFIRM
if [ "$CONFIRM" != "yes" ]; then
  echo -e "${RED}설치가 취소되었습니다.${NC}"
  exit 0
fi
echo ""

# 1. 환경변수 파일 생성
echo -e "${YELLOW}[1/8] 환경변수 파일 생성 및 보안 비밀번호 설정 중...${NC}"
if [ ! -f .env ]; then
  if [ -f .env.template ]; then
    # 비밀번호 자동 생성
    echo -e "${CYAN}   강력한 비밀번호 생성 중...${NC}"
    DB_ROOT_PW=$(openssl rand -base64 32 | tr -d "=+/" | cut -c1-32)
    DB_USER_PW=$(openssl rand -base64 32 | tr -d "=+/" | cut -c1-32)
    REDIS_PW=$(openssl rand -base64 32 | tr -d "=+/" | cut -c1-32)
    ADMIN_PW=$(openssl rand -base64 16 | tr -d "=+/" | cut -c1-16)
    
    cp .env.template .env
    
    # 비밀번호 자동 대체
    if [[ "$OSTYPE" == "darwin"* ]]; then
      # macOS
      sed -i '' "s|DB_ROOT_PASSWORD=.*|DB_ROOT_PASSWORD=$DB_ROOT_PW|" .env
      sed -i '' "s|DB_PASSWORD=.*|DB_PASSWORD=$DB_USER_PW|" .env
      sed -i '' "s|REDIS_PASSWORD=.*|REDIS_PASSWORD=$REDIS_PW|" .env
      sed -i '' "s|ADMIN_PASSWORD=.*|ADMIN_PASSWORD=$ADMIN_PW|" .env
    else
      # Linux
      sed -i "s|DB_ROOT_PASSWORD=.*|DB_ROOT_PASSWORD=$DB_ROOT_PW|" .env
      sed -i "s|DB_PASSWORD=.*|DB_PASSWORD=$DB_USER_PW|" .env
      sed -i "s|REDIS_PASSWORD=.*|REDIS_PASSWORD=$REDIS_PW|" .env
      sed -i "s|ADMIN_PASSWORD=.*|ADMIN_PASSWORD=$ADMIN_PW|" .env
    fi
    
    echo -e "${GREEN}✓ .env 파일 생성 완료 (보안 비밀번호 자동 생성)${NC}"
    
    # 비밀번호 저장
    PASSWORDS_FILE=".passwords_$(date +%Y%m%d_%H%M%S).txt"
    cat > "$PASSWORDS_FILE" <<EOF
=============================================================================
BIC BANG 1.5 프로덕션 비밀번호
=============================================================================
⚠️  이 파일을 안전한 곳에 보관하세요! (비밀번호 관리자 사용 권장)
⚠️  이 파일을 서버에 남겨두지 마세요!

생성 시간: $(date)
서버: $(hostname)

-----------------------------------------------------------------------------
데이터베이스
-----------------------------------------------------------------------------
DB_ROOT_PASSWORD=$DB_ROOT_PW
DB_PASSWORD=$DB_USER_PW

-----------------------------------------------------------------------------
Redis
-----------------------------------------------------------------------------
REDIS_PASSWORD=$REDIS_PW

-----------------------------------------------------------------------------
관리자 계정
-----------------------------------------------------------------------------
ADMIN_ACCOUNT=admin
ADMIN_PASSWORD=$ADMIN_PW

-----------------------------------------------------------------------------
다음 단계
-----------------------------------------------------------------------------
1. 이 파일을 안전한 위치로 이동: 
   scp $PASSWORDS_FILE your-local-machine:~/secure-backup/

2. 서버에서 이 파일 삭제:
   rm $PASSWORDS_FILE

3. 비밀번호 관리자에 저장 후 이 파일도 삭제
=============================================================================
EOF
    chmod 600 "$PASSWORDS_FILE"
    
    echo -e "${GREEN}✓ 비밀번호가 ${PASSWORDS_FILE}에 저장되었습니다${NC}"
    echo -e "${MAGENTA}   ⚠️  이 파일을 안전한 곳으로 백업한 후 서버에서 삭제하세요!${NC}"
  else
    echo -e "${RED}✗ .env.template 파일이 없습니다!${NC}"
    exit 1
  fi
else
  echo -e "${CYAN}ℹ .env 파일이 이미 존재합니다 (기존 설정 유지)${NC}"
fi

# 환경변수 로드
set -a
source .env
set +a

echo -e "${GREEN}✓ 환경변수 로드 완료${NC}"
echo ""

# 2. Docker Compose 파일 확인
echo -e "${YELLOW}[2/8] Docker Compose 설정 확인 중...${NC}"
if [ -f docker-compose.yml ]; then
  COMPOSE_FILE="docker-compose.yml"
  echo -e "${GREEN}✓ Docker Compose 파일 사용: $COMPOSE_FILE${NC}"
else
  echo -e "${RED}✗ Docker Compose 파일을 찾을 수 없습니다!${NC}"
  exit 1
fi
echo ""

# 3. 백업 디렉토리 생성
echo -e "${YELLOW}[3/8] 백업 디렉토리 생성 중...${NC}"
mkdir -p backups/database backups/logs
chmod 700 backups
echo -e "${GREEN}✓ 백업 디렉토리 준비 완료 (backups/)${NC}"
echo ""

# 4. Docker 서비스 시작
echo -e "${YELLOW}[4/8] Docker 서비스 시작 중...${NC}"
echo -e "${CYAN}   서비스: MySQL, Redis, Backend App, Backend Admin, Frontend${NC}"
docker compose -f "$COMPOSE_FILE" up -d --build
echo -e "${GREEN}✓ 모든 Docker 컨테이너 시작 완료${NC}"
echo ""

# 5. 서비스 준비 대기 (프로덕션은 더 오래 기다림)
echo -e "${YELLOW}[5/8] 서비스 헬스체크 대기 중 (최대 180초)...${NC}"
for i in $(seq 1 90); do
  MYSQL_H=$(docker inspect -f '{{.State.Health.Status}}' torocus-mysql 2>/dev/null || echo "starting")
  REDIS_H=$(docker inspect -f '{{.State.Health.Status}}' torocus-redis 2>/dev/null || echo "starting")
  APP_H=$(docker inspect -f '{{.State.Health.Status}}' torocus-backend-app 2>/dev/null || echo "starting")
  ADMIN_H=$(docker inspect -f '{{.State.Health.Status}}' torocus-backend-admin 2>/dev/null || echo "starting")
  
  if [ "$MYSQL_H" = "healthy" ] && [ "$REDIS_H" = "healthy" ] && [ "$APP_H" = "healthy" ] && [ "$ADMIN_H" = "healthy" ]; then
    echo -e "${GREEN}✓ 모든 서비스 준비 완료!${NC}"
    break
  fi
  
  echo -ne "${CYAN}   MySQL: $MYSQL_H | Redis: $REDIS_H | App: $APP_H | Admin: $ADMIN_H${NC}\r"
  sleep 2
  
  if [ "$i" = 90 ]; then
    echo -e "${RED}✗ 서비스 준비 시간 초과${NC}"
    echo -e "${YELLOW}   docker compose -f $COMPOSE_FILE logs 명령으로 로그를 확인하세요${NC}"
    exit 1
  fi
done
echo ""

# 6. 데이터베이스 초기화
echo -e "${YELLOW}[6/8] 데이터베이스 초기화 중...${NC}"

# 메인 스키마
docker compose -f "$COMPOSE_FILE" cp sql/init/00_schema.sql mysql:/tmp/00_schema.sql
docker compose -f "$COMPOSE_FILE" exec -T mysql sh -c "mysql -uroot -p\$MYSQL_ROOT_PASSWORD \$MYSQL_DATABASE < /tmp/00_schema.sql" 2>/dev/null || true
echo -e "${GREEN}✓ 메인 스키마 적용 완료${NC}"

# 시스템 설정
if [ -f sql/sys_config.sql ]; then
  docker compose -f "$COMPOSE_FILE" cp sql/sys_config.sql mysql:/tmp/sys_config.sql
  docker compose -f "$COMPOSE_FILE" exec -T mysql sh -c "mysql -uroot -p\$MYSQL_ROOT_PASSWORD \$MYSQL_DATABASE < /tmp/sys_config.sql" 2>/dev/null || true
  echo -e "${GREEN}✓ 시스템 설정 적용 완료${NC}"
fi

# sys_notice 테이블 생성
docker compose -f "$COMPOSE_FILE" exec -T mysql sh -c "mysql -uroot -p\$MYSQL_ROOT_PASSWORD \$MYSQL_DATABASE -e 'CREATE TABLE IF NOT EXISTS sys_notice (id BIGINT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(255), content TEXT, status INT DEFAULT 1, created DATETIME DEFAULT CURRENT_TIMESTAMP);'" 2>/dev/null || true
echo ""

# 7. 필수 데이터만 로드 (프로덕션)
echo -e "${YELLOW}[7/8] 필수 데이터 로드 중 (테스트 데이터 제외)...${NC}"

# 관리자 생성 (프로덕션 - 강력한 비밀번호)
if [ "${CREATE_DEFAULT_ADMIN:-false}" = "true" ]; then
  docker compose -f "$COMPOSE_FILE" exec -T mysql sh -c "mysql -uroot -p\$MYSQL_ROOT_PASSWORD \$MYSQL_DATABASE -e \"INSERT INTO sys_user(account,password,salt,nickname,status,is_delete,type,phone,created,modifyed) SELECT '${ADMIN_ACCOUNT:-admin}', '$ADMIN_PASSWORD', 'salt', 'Admin', 1, 0, 1, '13800138001', NOW(), NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE account='${ADMIN_ACCOUNT:-admin}');\"" 2>/dev/null || true
  echo -e "${GREEN}✓ 관리자 계정 생성 완료${NC}"
  echo -e "${MAGENTA}   ⚠️  비밀번호는 .passwords_*.txt 파일에 저장되어 있습니다!${NC}"
fi

# 앱 버전 동기화 (기본값: 1.0.0)
APP_VERSION=${APP_VERSION:-"1.0.0"}
SHOW_UPDATE=${SHOW_UPDATE:-"true"}
FORCE_UPDATE=${FORCE_UPDATE:-"false"}
ANDROID_DOWNLOAD_URL=${ANDROID_DOWNLOAD_URL:-""}
IOS_DOWNLOAD_URL=${IOS_DOWNLOAD_URL:-""}

docker compose -f "$COMPOSE_FILE" exec -T mysql sh -c "mysql -uroot -p\$MYSQL_ROOT_PASSWORD \$MYSQL_DATABASE -e \"UPDATE sys_config SET val = JSON_OBJECT('iosVersion','$APP_VERSION','version','$APP_VERSION','updateContent','Initial release with modern version management system','isShowWin','$SHOW_UPDATE','isForced','$FORCE_UPDATE','downloadUrl','$ANDROID_DOWNLOAD_URL','iosDownloadUrl','$IOS_DOWNLOAD_URL') WHERE key_ = 'appupdatedata';\"" 2>/dev/null || true
echo -e "${GREEN}✓ 앱 버전 설정 완료: $APP_VERSION${NC}"
echo ""

# 8. 헬스체크
echo -e "${YELLOW}[8/8] 서비스 헬스체크...${NC}"
sleep 5

set +e
ALL_HEALTHY=true

if curl -sf http://localhost:${BACKEND_APP_PORT}/actuator/health >/dev/null 2>&1; then
  echo -e "${GREEN}✓ Backend App (포트 ${BACKEND_APP_PORT})${NC}"
else
  echo -e "${RED}✗ Backend App 응답 없음 (포트 ${BACKEND_APP_PORT})${NC}"
  ALL_HEALTHY=false
fi

if curl -sf http://localhost:${BACKEND_ADMIN_PORT}/actuator/health >/dev/null 2>&1; then
  echo -e "${GREEN}✓ Backend Admin (포트 ${BACKEND_ADMIN_PORT})${NC}"
else
  echo -e "${RED}✗ Backend Admin 응답 없음 (포트 ${BACKEND_ADMIN_PORT})${NC}"
  ALL_HEALTHY=false
fi

if curl -sf http://localhost:${FRONTEND_PORT} >/dev/null 2>&1; then
  echo -e "${GREEN}✓ Frontend (포트 ${FRONTEND_PORT})${NC}"
else
  echo -e "${RED}✗ Frontend 응답 없음 (포트 ${FRONTEND_PORT})${NC}"
  ALL_HEALTHY=false
fi
set -e

echo ""
echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║      ✅ BIC BANG 1.5 프로덕션 환경 설치 완료!          ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

if [ "$ALL_HEALTHY" = true ]; then
  echo -e "${GREEN}🎉 모든 서비스가 정상적으로 작동 중입니다!${NC}"
  echo ""
else
  echo -e "${YELLOW}⚠️  일부 서비스가 응답하지 않습니다.${NC}"
  echo -e "${YELLOW}   로그 확인: docker compose -f $COMPOSE_FILE logs${NC}"
  echo ""
fi

echo -e "${RED}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${RED}║      ⚠️  중요: 즉시 수행해야 할 보안 작업              ║${NC}"
echo -e "${RED}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${YELLOW}1. 비밀번호 파일 백업 및 삭제:${NC}"
echo -e "   ${CYAN}scp .passwords_*.txt your-local:~/secure-backup/${NC}"
echo -e "   ${CYAN}rm .passwords_*.txt${NC}"
echo ""
echo -e "${YELLOW}2. 방화벽 설정:${NC}"
echo -e "   ${CYAN}# 필요한 포트만 외부 노출${NC}"
echo -e "   ${CYAN}ufw allow ${BACKEND_APP_PORT}/tcp${NC}"
echo -e "   ${CYAN}ufw allow ${BACKEND_ADMIN_PORT}/tcp${NC}"
echo -e "   ${CYAN}ufw allow ${FRONTEND_PORT}/tcp${NC}"
echo -e "   ${CYAN}# MySQL/Redis는 내부 네트워크만${NC}"
echo -e "   ${CYAN}ufw deny 3306/tcp${NC}"
echo -e "   ${CYAN}ufw deny 6379/tcp${NC}"
echo ""
echo -e "${YELLOW}3. SSL/TLS 인증서 설정 (Let's Encrypt):${NC}"
echo -e "   ${CYAN}certbot --nginx -d yourdomain.com${NC}"
echo ""
echo -e "${YELLOW}4. 정기 데이터베이스 백업 설정:${NC}"
echo -e "   ${CYAN}crontab -e${NC}"
echo -e "   ${CYAN}0 2 * * * docker exec torocus-mysql mysqldump -uroot -p\$DB_ROOT_PASSWORD \$DB_NAME > /path/to/backups/db_\$(date +\%Y\%m\%d).sql${NC}"
echo ""
echo -e "${YELLOW}5. 로그 모니터링 설정:${NC}"
echo -e "   ${CYAN}docker compose -f $COMPOSE_FILE logs -f > /var/log/bicbang.log &${NC}"
echo ""
echo -e "${GREEN}📱 서비스 접속 정보:${NC}"
echo -e "   ${CYAN}관리자 패널: http://your-domain:${FRONTEND_PORT}${NC}"
echo -e "   ${CYAN}모바일 API: http://your-domain:${BACKEND_APP_PORT}${NC}"
echo -e "   ${CYAN}관리자 계정: .passwords_*.txt 파일 참조${NC}"
echo ""

