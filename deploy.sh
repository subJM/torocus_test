#!/bin/bash
# Torocus AWS EC2 배포 스크립트
# 사용법: ./deploy.sh

set -e

echo "=========================================="
echo "Torocus 배포 시작"
echo "=========================================="

# 환경 변수 확인
if [ ! -f .env ]; then
    echo "경고: .env 파일이 없습니다. .env.template을 복사하여 .env 파일을 생성하세요."
    echo "cp .env.template .env"
    echo "그리고 .env 파일에 실제 값을 입력하세요."
    exit 1
fi

# 디스크 공간 확인
echo "디스크 공간 확인 중..."
DISK_USAGE=$(df -h / | tail -1 | awk '{print $5}' | sed 's/%//')
if [ "$DISK_USAGE" -gt 85 ]; then
    echo "경고: 디스크 사용량이 ${DISK_USAGE}%입니다. Docker 빌드 캐시를 정리합니다..."
    docker builder prune -af > /dev/null 2>&1 || true
    docker image prune -af > /dev/null 2>&1 || true
    echo "정리 완료. 현재 디스크 사용량:"
    df -h / | tail -1
fi

# Docker Compose로 빌드 및 실행
echo "Docker 이미지 빌드 중..."
docker compose -f docker-compose.yml build --no-cache

echo "기존 컨테이너 중지 및 제거..."
docker compose -f docker-compose.yml down

echo "새 컨테이너 시작..."
docker compose -f docker-compose.yml up -d

echo "컨테이너 상태 확인..."
docker compose -f docker-compose.yml ps

echo "로그 확인 (최근 50줄)..."
docker compose -f docker-compose.yml logs --tail=50

echo "=========================================="
echo "배포 완료!"
echo "=========================================="
echo "컨테이너 로그 확인: docker compose -f docker-compose.yml logs -f"
echo "컨테이너 상태 확인: docker compose -f docker-compose.yml ps"


