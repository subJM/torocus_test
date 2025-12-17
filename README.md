# 암호화폐 통합 플랫폼

다중 블록체인 지원, 실시간 암호화폐 시세, 게임 통합, 소셜 기능을 제공하는 종합 플랫폼

### 지원 블록체인

- **Tron (TRX, USDT TRC20)** - 빠른 전송, 낮은 수수료
- **Ethereum (ETH, USDT ERC20)** - 스마트 컨트랙트
- **BNB Smart Chain (BNB, USDT BEP20)** - 저렴한 가스비
- **Solana (SOL)** - 초고속 처리
- **Bitcoin (BTC)** - 가장 안전한 자산
- **CNM** - 자체 토큰

## 주요 기능

- 6개 메인 코인 지원 (TRX, USDT, ETH, BTC, BNB, SOL, CNM)
- 실시간 가격 차트 (CoinGecko API 통합)
- 개인 지갑 자동 생성 (HD Wallet)
- 게임 리베이트 시스템
- USDT 출금 수수료 리베이트
- 실시간 채팅 (WebSocket)
- Firebase FCM 푸시 알림
- QR 코드 입출금
- 관리자 대시보드 (Vue.js)

## 기술 스택

### Backend
- Framework: Spring Boot 2.7.18 (Java 17)
- Database: MySQL 8.0
- Cache: Redis 7
- API Gateway: Nginx
- Blockchain: Web3j, Tron4j, Solana Java SDK
- Build Tool: Maven

### Frontend (Admin)
- Framework: Vue.js 2.6 + TypeScript
- UI: Ant Design Vue
- Build: Webpack + Babel
- Package Manager: npm

### Mobile (Android)
- Language: Java (Android SDK 30+)
- UI: Material Design
- Network: Retrofit + OkHttp + RxJava
- Database: GreenDAO
- Push: Firebase Cloud Messaging
- Build Tool: Gradle 8.5.2

### DevOps
- Containerization: Docker + Docker Compose
- Monitoring: Actuator Health Checks

## 프로젝트 구조

```
CNM_v1.1.1_0.1/
├── android_app/                    # Android 모바일 앱
├── torocus_backend/                # Spring Boot 백엔드
├── torocus_frontend/               # Vue.js 관리자 패널
├── gateway/                        # Nginx 설정
├── download/                       # 다운로드 페이지
├── sql/                           # 데이터베이스 스키마 및 스크립트
├── docs/                          # 문서
├── scripts/                       # 배포 스크립트
├── docker-compose.yml              # Docker Compose 설정
├── .env                           # 환경변수
└── release/                       # Release APK
    └── chronomancer_v1.0.9.apk
```

## 개발 환경 설정

### 필수 요구사항

#### 공통
- Git: 버전 관리
- Docker: 20.10+ (컨테이너 실행용)
- Docker Compose: 2.0+

#### Backend 개발
- Java: JDK 17 이상
- Maven: 3.6+ (또는 Maven Wrapper 사용)

#### Frontend 개발
- Node.js: 16.x 이상
- npm: 7.x 이상

#### Android 개발
- Java: JDK 17
- Android Studio: 최신 버전
- Android SDK: API 30+ (Android 11+)
- Gradle: 8.5.2

### 환경변수 설정

프로덕션 배포 시:
```bash
cp .env.template .env
# .env 파일을 편집하여 실제 값 입력
```

**중요**: 개발 환경에서는 `.env` 파일이 없어도 로컬 개발이 가능합니다.  
프로덕션 배포 시에만 `.env` 파일이 필요합니다.

## 빠른 시작

### Docker를 사용한 전체 스택 실행

```bash
# 프로덕션 환경 전체 실행
docker compose up -d
```

### Backend 개발

```bash
cd torocus_backend

# Maven Wrapper 사용
./mvnw clean install -DskipTests

# 앱 서버 실행 (포트 9001)
cd torocus-starter-app
../mvnw spring-boot:run
```

### Frontend 개발

```bash
cd torocus_frontend

# 의존성 설치
npm install

# 개발 서버 실행
npm run dev
```

### Android 개발

1. Android Studio에서 프로젝트 열기
   - `File` → `Open` → `android_app` 디렉토리 선택

2. Gradle Sync
   - Android Studio가 자동으로 Gradle Sync를 수행합니다

3. 앱 실행
   - Android Studio에서 `Run` 버튼 클릭

## 빌드 가이드

### Backend 빌드

```bash
cd torocus_backend
./mvnw clean package -DskipTests
```

### Frontend 빌드

```bash
cd torocus_frontend
npm run build
```

### Android APK 빌드

#### Release 빌드
```bash
cd android_app
./gradlew assembleRelease
```

결과물: `app/build/outputs/apk/release/chronomancer_v*.apk`

## 배포 가이드

### 프로덕션 배포

1. 서버 준비
   - Ubuntu 20.04 LTS 이상
   - Docker 및 Docker Compose 설치

2. 환경변수 설정
```bash
cp .env.template .env
nano .env  # 실제 프로덕션 값 입력
```

3. 프로덕션 시작
```bash
docker compose up -d
```

4. 서비스 확인
   - Backend App API: http://yourdomain.com:9001
   - Backend Admin API: http://yourdomain.com:8002
   - Admin Dashboard: http://yourdomain.com:80
   - Mobile Gateway: http://yourdomain.com:9000

## 문제 해결

### Docker 컨테이너가 시작되지 않음
```bash
docker compose logs
```

### 데이터베이스 연결 실패
- `.env` 파일의 DB 비밀번호 확인
- MySQL 컨테이너 상태 확인: `docker ps`

### Android 앱이 서버에 연결되지 않음
- `BaseUrl.java`의 `IS_PRODUCTION` 설정 확인
- 에뮬레이터: `10.0.2.2` 사용
- 실제 기기: WiFi 같은 네트워크, 방화벽 확인

## 문서

주요 문서는 `docs/` 디렉토리에 있습니다:
- `PRODUCTION_DEPLOYMENT.md` - 프로덕션 환경 배포 가이드
- `COIN_INTEGRATION_GUIDE.md` - 새로운 코인 추가 방법
- `FIREBASE_SETUP_GUIDE.md` - Firebase 설정 가이드

## 보안 설정

### 필수 보안 조치
1. `.env` 파일 권한: `chmod 600 .env`
2. 데이터베이스 포트 외부 차단
3. Redis 포트 외부 차단
4. SSL/TLS 인증서 설치
5. 방화벽 규칙 적용

## 라이선스

Copyright© CHRONOMANCER All Rights Reserved.
