#!/bin/bash
# 서버 버전 업데이트 스크립트
# 사용법: ./scripts/update-server-version.sh [version]

set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 버전 읽기 (인자 또는 version.properties에서)
if [ -n "$1" ]; then
    VERSION="$1"
else
    # version.properties에서 읽기
    if [ -f "android_app/version.properties" ]; then
        VERSION=$(grep "^VERSION_NAME=" android_app/version.properties | cut -d'=' -f2)
    else
        echo -e "${RED}오류: 버전을 찾을 수 없습니다.${NC}"
        echo "사용법: $0 [version] 또는 android_app/version.properties 파일이 필요합니다."
        exit 1
    fi
fi

# 버전 형식 검증 (MAJOR.MINOR.PATCH)
if [[ ! $VERSION =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo -e "${RED}오류: 잘못된 버전 형식입니다. MAJOR.MINOR.PATCH 형식을 사용하세요 (예: 1.0.0)${NC}"
    exit 1
fi

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}서버 버전 업데이트${NC}"
echo -e "${BLUE}========================================${NC}"
echo -e "${YELLOW}업데이트할 버전: ${VERSION}${NC}"
echo ""

# Docker Compose 파일 확인
COMPOSE_FILE="docker-compose.yml"
if [ ! -f "$COMPOSE_FILE" ]; then
    echo -e "${RED}오류: docker-compose.yml 파일을 찾을 수 없습니다.${NC}"
    exit 1
fi

# MySQL 컨테이너 확인
if ! docker compose -f "$COMPOSE_FILE" ps mysql | grep -q "Up"; then
    echo -e "${RED}오류: MySQL 컨테이너가 실행 중이 아닙니다.${NC}"
    echo "다음 명령으로 시작하세요: docker compose -f $COMPOSE_FILE up -d mysql"
    exit 1
fi

echo -e "${YELLOW}MySQL 컨테이너 확인 완료${NC}"

# SQL 실행
echo -e "${YELLOW}버전 정보 업데이트 중...${NC}"

# 환경 변수 로드
if [ -f .env ]; then
    export $(grep -v '^#' .env | xargs)
fi

# SQL 실행
docker compose -f "$COMPOSE_FILE" exec -T mysql sh -c "mysql -uroot -p\${MYSQL_ROOT_PASSWORD} \${MYSQL_DATABASE}" <<EOF
UPDATE \`sys_config\` 
SET \`val\` = '{"iosVersion":"${VERSION}","version":"${VERSION}","updateContent":"Version ${VERSION} - Modern version management system","isShowWin":"true","isForced":"false","downloadUrl":"","iosDownloadUrl":""}' 
WHERE \`key_\` = 'appupdatedata';
SELECT \`id\`, \`name\`, \`key_\`, \`val\` FROM \`sys_config\` WHERE \`key_\` = 'appupdatedata';
EOF

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✓ 버전 업데이트 완료: ${VERSION}${NC}"
    echo -e "${GREEN}========================================${NC}"
else
    echo -e "${RED}✗ 버전 업데이트 실패${NC}"
    exit 1
fi

