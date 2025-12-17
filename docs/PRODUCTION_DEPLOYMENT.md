# 🚀 프로덕션 배포 가이드

이 문서는 프로덕션 서버에서 Docker 컨테이너를 실행하고 FCM 푸시 기능을 포함한 모든 기능이 정상 작동하도록 하는 가이드입니다.

## 📋 목차

- [사전 준비](#사전-준비)
- [프로덕션 배포](#프로덕션-배포)
- [FCM 설정 확인](#fcm-설정-확인)
- [푸시 알림 테스트](#푸시-알림-테스트)
- [모니터링 및 로그](#모니터링-및-로그)
- [문제 해결](#문제-해결)

---

## 사전 준비

### 1. 서버 요구사항

- **OS**: Ubuntu 20.04 LTS 이상
- **RAM**: 최소 8GB, 권장 16GB
- **CPU**: 4 Core 이상
- **Disk**: 100GB SSD 이상
- **Docker**: 20.10+
- **Docker Compose**: 2.0+

### 2. 필수 소프트웨어 설치

```bash
# Docker 설치
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Docker Compose 설치
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# 확인
docker --version
docker compose version
```

### 3. 환경 변수 파일 준비

```bash
# .env 파일 생성
cp .env.template .env
nano .env
```

**필수 설정 항목**:
- `FCM_SERVER_KEY`: Firebase FCM Server Key (프로덕션 키)
- `DB_ROOT_PASSWORD`: MySQL root 비밀번호
- `DB_PASSWORD`: MySQL 사용자 비밀번호
- `REDIS_PASSWORD`: Redis 비밀번호
- 기타 블록체인 RPC URL 및 지갑 설정

---

## 프로덕션 배포

### 방법 1: 자동 배포 스크립트 사용 (권장)

```bash
# 배포 스크립트 실행
./scripts/deploy-production.sh
```

이 스크립트는 다음을 자동으로 수행합니다:
1. 사전 검증 (.env 파일, FCM 설정 등)
2. 환경 변수 로드
3. 로그 디렉토리 생성
4. Docker 이미지 빌드
5. 컨테이너 시작
6. 헬스 체크
7. FCM 설정 검증

### 방법 2: 수동 배포

```bash
# 1. 환경 변수 로드
set -a
source .env
set +a

# 2. 로그 디렉토리 생성
mkdir -p logs/app logs/admin logs/bsc

# 3. Docker 이미지 빌드
docker compose build --no-cache

# 4. 컨테이너 시작
docker compose up -d

# 5. 서비스 상태 확인
docker compose ps

# 6. 로그 확인
docker compose logs -f
```

---

## FCM 설정 확인

### 1. 자동 검증 스크립트 사용

```bash
./scripts/verify-fcm-setup.sh
```

### 2. 수동 확인

#### 2.1 .env 파일 확인
```bash
cat .env | grep FCM_SERVER_KEY
```

#### 2.2 컨테이너 환경 변수 확인
```bash
docker exec torocus-backend-app env | grep FCM_SERVER_KEY
```

#### 2.3 Backend 서비스 헬스 체크
```bash
curl http://localhost:9001/actuator/health
```

---

## 푸시 알림 테스트

### 1. 자동 테스트 스크립트 사용

```bash
./scripts/test-push-notification.sh
```

이 스크립트는:
1. 환경 변수 확인
2. Backend 서비스 확인
3. FCM 토큰 입력 요청
4. 실제 푸시 알림 전송
5. 결과 확인

### 2. Android 앱에서 FCM 토큰 확인

1. Android Studio에서 앱 실행
2. Logcat에서 다음 로그 확인:
```
FCM: new token: [토큰값]
FCM: token uploaded: [응답코드]
```

3. 토큰을 복사하여 테스트 스크립트에 입력

### 3. 수동 테스트 (curl 사용)

```bash
# FCM 토큰 설정
FCM_TOKEN="your_fcm_token_here"

# .env에서 FCM Server Key 가져오기
source .env

# 푸시 알림 전송
curl -X POST \
  -H "Authorization: key=${FCM_SERVER_KEY}" \
  -H "Content-Type: application/json" \
  -d "{
    \"to\": \"${FCM_TOKEN}\",
    \"notification\": {
      \"title\": \"테스트 알림\",
      \"body\": \"이것은 테스트 메시지입니다\"
    }
  }" \
  https://fcm.googleapis.com/fcm/send
```

---

## 모니터링 및 로그

### 1. FCM 로그 모니터링

```bash
# 실시간 FCM 로그 모니터링
./scripts/monitor-fcm-logs.sh
```

### 2. 전체 로그 확인

```bash
# 모든 서비스 로그
docker compose logs -f

# 특정 서비스 로그
docker compose logs -f backend-app

# 최근 100줄만
docker compose logs --tail=100 backend-app
```

### 3. 서비스 상태 확인

```bash
# 컨테이너 상태
docker compose ps

# 리소스 사용량
docker stats

# 특정 컨테이너 상세 정보
docker inspect torocus-backend-app
```

### 4. 헬스 체크

```bash
# Backend App 헬스 체크
curl http://localhost:9001/actuator/health

# Backend Admin 헬스 체크
curl http://localhost:8002/actuator/health
```

---

## 문제 해결

### 문제 1: FCM_SERVER_KEY가 컨테이너에 전달되지 않음

**증상**: 컨테이너 내부에서 `FCM_SERVER_KEY` 환경 변수가 비어있음

**해결 방법**:
```bash
# 1. .env 파일 확인
cat .env | grep FCM_SERVER_KEY

# 2. 컨테이너 재시작
docker compose restart backend-app

# 3. 환경 변수 확인
docker exec torocus-backend-app env | grep FCM_SERVER_KEY
```

### 문제 2: 푸시 알림이 전송되지 않음

**확인 사항**:
1. FCM Server Key가 유효한지
2. FCM 토큰이 유효한지
3. Backend 서비스가 정상 실행 중인지
4. 네트워크 연결이 정상인지

**해결 방법**:
```bash
# 1. FCM 설정 검증
./scripts/verify-fcm-setup.sh

# 2. 푸시 알림 테스트
./scripts/test-push-notification.sh

# 3. 로그 확인
./scripts/monitor-fcm-logs.sh
```

### 문제 3: 컨테이너가 시작되지 않음

**해결 방법**:
```bash
# 1. 로그 확인
docker compose logs backend-app

# 2. 컨테이너 상태 확인
docker compose ps -a

# 3. 컨테이너 재시작
docker compose restart backend-app

# 4. 완전히 재시작
docker compose down
docker compose up -d
```

### 문제 4: FCM API 인증 실패 (401)

**원인**: FCM Server Key가 유효하지 않음

**해결 방법**:
1. Firebase Console에서 새로운 Server Key 확인
2. `.env` 파일의 `FCM_SERVER_KEY` 업데이트
3. 컨테이너 재시작:
```bash
docker compose restart backend-app
```

### 문제 5: Android 앱에서 알림을 받지 못함

**확인 사항**:
1. 앱이 백그라운드에 있는지
2. 알림 권한이 허용되었는지 (Android 13+)
3. FCM 토큰이 서버에 등록되었는지
4. 디바이스가 인터넷에 연결되어 있는지

**해결 방법**:
1. Android 앱 재시작
2. 알림 권한 확인 및 재요청
3. FCM 토큰 재등록 확인

---

## 체크리스트

프로덕션 배포 전 확인:

### 사전 준비
- [ ] 서버 요구사항 충족
- [ ] Docker 및 Docker Compose 설치
- [ ] `.env` 파일 생성 및 설정
- [ ] `FCM_SERVER_KEY` 설정
- [ ] 방화벽 설정 (필요한 포트만 열기)

### 배포
- [ ] 배포 스크립트 실행 또는 수동 배포
- [ ] 모든 컨테이너가 정상 실행 중인지 확인
- [ ] 헬스 체크 통과 확인

### FCM 설정
- [ ] FCM 설정 검증 스크립트 실행
- [ ] 컨테이너에 FCM_SERVER_KEY가 전달되었는지 확인
- [ ] 푸시 알림 테스트 성공

### 모니터링
- [ ] 로그 모니터링 설정
- [ ] 헬스 체크 엔드포인트 확인
- [ ] 리소스 사용량 모니터링

---

## 유용한 명령어 모음

### Docker 관리
```bash
# 컨테이너 상태 확인
docker compose ps

# 컨테이너 시작
docker compose up -d

# 컨테이너 중지
docker compose down

# 컨테이너 재시작
docker compose restart backend-app

# 로그 확인
docker compose logs -f backend-app

# 컨테이너 내부 접속
docker exec -it torocus-backend-app sh
```

### FCM 관련
```bash
# FCM 설정 검증
./scripts/verify-fcm-setup.sh

# 푸시 알림 테스트
./scripts/test-push-notification.sh

# FCM 로그 모니터링
./scripts/monitor-fcm-logs.sh
```

### 환경 변수
```bash
# .env 파일 확인
cat .env

# 컨테이너 환경 변수 확인
docker exec torocus-backend-app env

# FCM Server Key 확인
docker exec torocus-backend-app env | grep FCM_SERVER_KEY
```

---

## 프로덕션 운영 가이드

### 일일 점검 사항

1. **서비스 상태 확인**
   ```bash
   docker compose ps
   curl http://localhost:9001/actuator/health
   ```

2. **로그 확인**
   ```bash
   docker compose logs --tail=100 backend-app | grep -i error
   ```

3. **리소스 사용량 확인**
   ```bash
   docker stats --no-stream
   ```

### 주간 점검 사항

1. **FCM 설정 재검증**
   ```bash
   ./scripts/verify-fcm-setup.sh
   ```

2. **푸시 알림 테스트**
   ```bash
   ./scripts/test-push-notification.sh
   ```

3. **로그 파일 정리**
   ```bash
   # 오래된 로그 파일 삭제 (30일 이상)
   find logs/ -name "*.log" -mtime +30 -delete
   ```

### 백업

1. **데이터베이스 백업**
   ```bash
   docker exec torocus-mysql mysqldump -uroot -p$DB_ROOT_PASSWORD torocus > backup_$(date +%Y%m%d).sql
   ```

2. **환경 변수 백업**
   ```bash
   cp .env .env.backup_$(date +%Y%m%d)
   ```

---

## 보안 권장사항

1. **환경 변수 파일 권한**
   ```bash
   chmod 600 .env
   ```

2. **방화벽 설정**
   ```bash
   # 필요한 포트만 열기
   sudo ufw allow 80/tcp    # HTTP
   sudo ufw allow 443/tcp   # HTTPS
   sudo ufw allow 9001/tcp  # Backend App
   sudo ufw allow 8002/tcp  # Backend Admin (관리자 IP만)
   sudo ufw deny 3306/tcp   # MySQL (내부만)
   sudo ufw deny 6379/tcp   # Redis (내부만)
   ```

3. **SSL/TLS 인증서**
   ```bash
   sudo certbot --nginx -d yourdomain.com
   ```

---

## 다음 단계

프로덕션 배포가 완료되면:

1. ✅ 모든 서비스가 정상 실행 중인지 확인
2. ✅ FCM 설정이 올바른지 검증
3. ✅ 푸시 알림이 정상 작동하는지 테스트
4. ✅ 모니터링 및 로그 확인 시스템 구축
5. ✅ 정기 백업 설정

**프로덕션 환경이 준비되었습니다! 🚀**

