# AWS EC2 배포 가이드

## 1. EC2 인스턴스 준비

### 1.1 EBS 볼륨 확장

1. AWS 콘솔에서 EC2 인스턴스 선택
2. 인스턴스 상태 확인 → 볼륨 ID 클릭
3. 볼륨 선택 → 작업 → 볼륨 수정
4. 크기를 20GB 이상으로 확장 (권장: 30GB)
5. 수정 완료

### 1.2 파일 시스템 확장

EC2 서버에 접속하여 다음 명령 실행:

```bash
# 확장 스크립트 업로드 후 실행
./expand-disk.sh
```

또는 수동으로:

```bash
# growpart 설치
sudo apt-get update
sudo apt-get install -y cloud-guest-utils

# 파티션 확장
sudo growpart /dev/nvme0n1 1

# 파일 시스템 확장
sudo resize2fs /dev/nvme0n1p1
```

## 2. 서버 초기 설정

```bash
# 초기 설정 스크립트 실행
./setup-server.sh
```

이 스크립트는 다음을 수행합니다:
- `/opt/torocus` 디렉토리 구조 생성
- 시간대 설정 (Asia/Seoul)
- Swap 파일 생성 (2GB)
- 로그 로테이션 설정
- Docker 그룹에 사용자 추가

## 3. 환경 변수 설정

```bash
cd /opt/torocus/app
cp env.production.template .env
chmod 600 .env
```

`.env` 파일을 열어 다음 값들을 실제 값으로 수정:

- 데이터베이스 비밀번호
- Redis 비밀번호
- RPC URL (QuickNode/Alchemy API 키)
- Hot Wallet 주소 및 개인키
- FCM 서버 키
- JWT 시크릿 키

## 4. 배포

```bash
cd /opt/torocus/app
./deploy.sh
```

또는 수동으로:

```bash
# Docker 이미지 빌드
docker compose -f docker-compose.prod.yml build

# 컨테이너 시작
docker compose -f docker-compose.prod.yml up -d

# 로그 확인
docker compose -f docker-compose.prod.yml logs -f
```

## 5. 데이터베이스 초기화

```bash
# SQL 스크립트 실행
docker exec -i torocus-mysql mysql -uroot -p${DB_ROOT_PASSWORD} ${DB_NAME} < sql/00_schema.sql
```

## 6. 서비스 확인

```bash
# 컨테이너 상태 확인
docker compose -f docker-compose.prod.yml ps

# 헬스 체크
curl http://localhost:9001/actuator/health
curl http://localhost:8002/actuator/health
```

## 7. 보안 설정

### 7.1 Security Group 설정

다음 포트를 열어야 합니다:
- 22 (SSH)
- 80 (HTTP)
- 443 (HTTPS)
- 9001 (Backend App)
- 8002 (Backend Admin)

### 7.2 방화벽 설정

```bash
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow 9001/tcp
sudo ufw allow 8002/tcp
sudo ufw enable
```

## 8. 모니터링 및 로그

```bash
# 컨테이너 로그 확인
docker compose -f docker-compose.prod.yml logs -f [service-name]

# 디스크 사용량 확인
df -h

# 메모리 사용량 확인
free -h

# Docker 리소스 사용량
docker stats
```

## 9. 백업

### 9.1 데이터베이스 백업

```bash
# 수동 백업
docker exec torocus-mysql mysqldump -uroot -p${DB_ROOT_PASSWORD} ${DB_NAME} > backup_$(date +%Y%m%d).sql

# 자동 백업 (cron)
0 2 * * * docker exec torocus-mysql mysqldump -uroot -p${DB_ROOT_PASSWORD} ${DB_NAME} > /opt/torocus/backups/backup_$(date +\%Y\%m\%d).sql
```

### 9.2 볼륨 백업

```bash
# Docker 볼륨 백업
docker run --rm -v torocus_mysql_data:/data -v $(pwd):/backup ubuntu tar czf /backup/mysql_backup_$(date +%Y%m%d).tar.gz /data
```

## 10. 문제 해결

### 디스크 공간 부족

```bash
# Docker 정리
docker system prune -af
docker builder prune -af

# 로그 정리
sudo journalctl --vacuum-time=7d
```

### 컨테이너 재시작

```bash
docker compose -f docker-compose.prod.yml restart [service-name]
```

### 컨테이너 재빌드

```bash
docker compose -f docker-compose.prod.yml build --no-cache [service-name]
docker compose -f docker-compose.prod.yml up -d [service-name]
```

## 11. CI/CD 설정 (선택사항)

GitHub Actions를 사용한 자동 배포:

```yaml
name: Deploy to EC2

on:
  push:
    branches: [ main ]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Deploy to EC2
        uses: appleboy/ssh-action@master
        with:
          host: ${{ secrets.EC2_HOST }}
          username: ubuntu
          key: ${{ secrets.EC2_SSH_KEY }}
          script: |
            cd /opt/torocus/app
            git pull
            ./deploy.sh
```


