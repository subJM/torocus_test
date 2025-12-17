# 💻 로컬 개발 환경 설정 가이드

로컬 개발 환경에서 프로젝트를 실행하는 방법입니다.

## ⚠️ 로컬 환경 주의사항

로컬 개발 환경에서는 다음 문제가 발생할 수 있습니다:

### 1. 포트 충돌

로컬에 이미 실행 중인 서비스가 있을 수 있습니다:
- Redis (포트 6379)
- MySQL (포트 3306)
- 기타 서비스

**해결 방법**:

#### 방법 1: 기존 서비스 중지
```bash
# Redis 중지
brew services stop redis  # macOS
# 또는
sudo systemctl stop redis  # Linux

# MySQL 중지
brew services stop mysql  # macOS
# 또는
sudo systemctl stop mysql  # Linux
```

#### 방법 2: .env에서 포트 변경
```bash
# .env 파일 수정
REDIS_PORT=6380
DB_PORT=3307
```

#### 방법 3: Docker Compose 포트 매핑 변경
`docker-compose.yml`에서 포트 매핑 수정

---

## 🚀 로컬 개발 환경 실행

### 옵션 1: Docker Compose 사용 (권장)

```bash
# 1. 환경 변수 설정
cp .env.template .env
nano .env  # 필요한 값만 설정

# 2. 서비스 시작
docker compose up -d

# 3. 상태 확인
docker compose ps

# 4. 로그 확인
docker compose logs -f
```

### 옵션 2: 개별 서비스 실행

#### MySQL 및 Redis만 Docker로 실행
```bash
# MySQL
docker run -d --name mysql-dev \
  -e MYSQL_ROOT_PASSWORD=root123 \
  -e MYSQL_DATABASE=torocus \
  -p 3307:3306 \
  mysql:8.0

# Redis
docker run -d --name redis-dev \
  -p 6380:6379 \
  redis:7-alpine
```

#### Backend 로컬 실행
```bash
cd torocus_backend
./mvnw spring-boot:run -pl torocus-starter-app
```

#### Frontend 로컬 실행
```bash
cd torocus_frontend
npm install
npm run dev
```

---

## 🔧 로컬 환경 문제 해결

### 문제: 포트 6379 충돌

**해결**:
```bash
# 방법 1: 기존 Redis 중지
brew services stop redis

# 방법 2: 포트 변경
# .env 파일에서 REDIS_PORT=6380으로 변경
```

### 문제: 포트 3306 충돌

**해결**:
```bash
# 방법 1: 기존 MySQL 중지
brew services stop mysql

# 방법 2: 포트 변경
# .env 파일에서 DB_PORT=3307로 변경
```

### 문제: Maven 빌드 오류

**해결**:
```bash
cd torocus_backend
./mvnw clean
./mvnw dependency:resolve
./mvnw clean install -DskipTests
```

---

## 📝 로컬 개발 체크리스트

- [ ] 로컬 서비스 중지 (Redis, MySQL 등)
- [ ] .env 파일 설정
- [ ] 포트 충돌 확인
- [ ] Docker 실행
- [ ] 서비스 상태 확인

---

## 💡 팁

1. **로컬 개발 시**: 개별 서비스를 로컬에서 실행하는 것이 더 빠를 수 있습니다
2. **프로덕션 테스트**: Docker Compose로 전체 스택을 실행하여 프로덕션 환경과 유사하게 테스트
3. **포트 관리**: 로컬과 프로덕션에서 다른 포트를 사용하여 충돌 방지

---

자세한 내용은 [DEVELOPMENT.md](../DEVELOPMENT.md)를 참고하세요.

