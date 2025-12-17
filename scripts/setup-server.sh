#!/bin/bash
# 서버 환경 설정 스크립트
# Docker, Docker Compose, Java, Node.js 설치

set -e

echo "=========================================="
echo "서버 환경 설정 시작"
echo "=========================================="

# 시스템 업데이트
echo "[1/6] 시스템 패키지 업데이트 중..."
sudo apt-get update -y
sudo apt-get upgrade -y

# 필수 패키지 설치
echo "[2/6] 필수 패키지 설치 중..."
sudo apt-get install -y \
    ca-certificates \
    curl \
    gnupg \
    lsb-release \
    apt-transport-https \
    software-properties-common \
    wget \
    unzip

# Docker 설치
if ! command -v docker &> /dev/null; then
    echo "[3/6] Docker 설치 중..."
    sudo install -m 0755 -d /etc/apt/keyrings
    curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
    sudo chmod a+r /etc/apt/keyrings/docker.gpg
    
    echo \
      "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
      $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
    
    sudo apt-get update -y
    sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
    
    # Docker Compose v2 설치 확인
    sudo docker compose version
    
    # ubuntu 사용자를 docker 그룹에 추가
    sudo usermod -aG docker ubuntu
    
    echo "✓ Docker 설치 완료"
else
    echo "✓ Docker가 이미 설치되어 있습니다"
fi

# Java 17 설치
if ! command -v java &> /dev/null || ! java -version 2>&1 | grep -q "17"; then
    echo "[4/6] Java 17 설치 중..."
    sudo apt-get install -y openjdk-17-jdk
    echo "✓ Java 17 설치 완료"
    java -version
else
    echo "✓ Java가 이미 설치되어 있습니다"
    java -version
fi

# Node.js 16 설치 (프론트엔드 빌드용)
if ! command -v node &> /dev/null; then
    echo "[5/6] Node.js 16 설치 중..."
    curl -fsSL https://deb.nodesource.com/setup_16.x | sudo -E bash -
    sudo apt-get install -y nodejs
    echo "✓ Node.js 설치 완료"
    node --version
    npm --version
else
    echo "✓ Node.js가 이미 설치되어 있습니다"
    node --version
fi

# 프로젝트 디렉토리 생성
echo "[6/6] 프로젝트 디렉토리 준비 중..."
PROJECT_DIR="/opt/torocus/app"
sudo mkdir -p "$PROJECT_DIR"
sudo chown -R ubuntu:ubuntu "$PROJECT_DIR"
sudo mkdir -p /opt/torocus/app/logs/{app,admin,bsc}
sudo mkdir -p /opt/torocus/app/downloads
sudo mkdir -p /opt/torocus/app/backups/{database,logs}

echo "=========================================="
echo "서버 환경 설정 완료!"
echo "=========================================="
echo ""
echo "설치된 버전:"
docker --version 2>/dev/null || echo "Docker: 설치 중..."
docker compose version 2>/dev/null || echo "Docker Compose: 설치 중..."
java -version 2>&1 | head -1
node --version 2>&1 || echo "Node.js: 설치 중..."
echo ""
echo "⚠️  Docker 그룹 변경사항을 적용하려면 로그아웃 후 다시 로그인하거나 다음 명령을 실행하세요:"
echo "   newgrp docker"

