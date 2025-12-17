# 프로덕션 서버 접속 정보

> **⚠️ 보안 주의**: 이 문서는 개발팀 내부용입니다. 외부에 공유하지 마세요.

## 📋 목차
- [서버 접속 정보](#서버-접속-정보)
- [어드민 패널 접속](#어드민-패널-접속)
- [API 엔드포인트](#api-엔드포인트)
- [Android 앱 개발/실행](#android-앱-개발실행)
- [다운로드 URL](#다운로드-url)

---

## 서버 접속 정보

### SSH 접속
```bash
ssh -i cnm.pem ubuntu@13.213.54.140
```

**접속 정보:**
- **서버 IP**: `13.213.54.140`
- **사용자**: `ubuntu`
- **SSH 키**: `cnm.pem` (프로젝트 루트 디렉토리)
- **포트**: `22` (기본)

### 서버 디렉토리 구조
```
/opt/torocus/app/
├── deploy.sh              # 배포 스크립트
├── start.sh                # 시작 스크립트
├── docker-compose.yml      # Docker Compose 설정
├── .env                    # 환경 변수 (보안)
├── downloads/              # APK 다운로드 폴더
├── logs/                   # 로그 파일
│   ├── app/
│   ├── admin/
│   └── bsc/
├── sql/                    # 데이터베이스 스키마
├── torocus_backend/        # 백엔드 소스 코드
├── torocus_frontend/       # 프론트엔드 소스 코드
└── gateway/                # Nginx 설정
```

### 서버 관리 명령어
```bash
# 서버 접속 후
cd /opt/torocus/app

# 컨테이너 상태 확인
docker compose ps

# 로그 확인
docker compose logs -f [service-name]

# 재시작
docker compose restart [service-name]

# 배포 실행
./deploy.sh
```

---

## 어드민 패널 접속

### 프론트엔드 관리자 패널
- **URL**: `http://13.213.54.140/admin`
- **포트**: `80` (HTTP)
- **설명**: Vue.js 기반 관리자 대시보드
- **접속 경로**: `/admin` 경로로 접속

### 관리자 계정 정보

**기본 관리자 계정:**
- **계정명 (Account)**: `admin`
- **비밀번호**: `123456` (기본 비밀번호)
- **닉네임**: `본사`
- **전화번호**: `13800138000`
- **상태**: 활성 (status=1)

**⚠️ 보안 주의:**
- 프로덕션 환경에서는 반드시 비밀번호를 변경하세요!
- 어드민 패널에서 로그인 후 비밀번호 변경 기능을 사용하거나, 데이터베이스에서 직접 변경할 수 있습니다.

---

## API 엔드포인트

### Backend App API (모바일 앱용)
- **URL**: `http://13.213.54.140:9001/`
- **포트**: `9001`
- **용도**: Android/iOS 모바일 앱 API
- **Health Check**: `http://13.213.54.140:9001/actuator/health`

### Backend Admin API (관리자용)
- **URL**: `http://13.213.54.140:8002/`
- **포트**: `8002`
- **용도**: 관리자 패널 API
- **Health Check**: `http://13.213.54.140:8002/actuator/health`

### Mobile Gateway (Nginx)
- **URL**: `http://13.213.54.140:9000/`
- **포트**: `9000`
- **용도**: 모바일 앱 API 게이트웨이 및 APK 다운로드
- **APK 다운로드**: `http://13.213.54.140:9000/downloads/bicbang_v3.1.10.apk`

### WebSocket (실시간 채팅)
- **URL**: `ws://13.213.54.140:9000/appwbsocket?sessionId={sessionId}`
- **포트**: `9000`
- **용도**: 실시간 채팅 및 알림

---

## Android 앱 개발/실행

### 로컬 개발 환경 설정

#### 1. 에뮬레이터에서 실행 시
**BaseUrl.java 설정:**
```java
private static final boolean IS_PRODUCTION = false;  // 개발 모드

// 개발 환경 URL (에뮬레이터용)
private static final String DEV_BASE_URL = "http://10.0.2.2:9001/";
private static final String DEV_WS_URL = "ws://10.0.2.2:9001/";
private static final String DEV_IMAGE_URL = "http://10.0.2.2:8060";
```

**설명:**
- `10.0.2.2`는 Android 에뮬레이터에서 호스트 머신의 `localhost`를 가리킵니다
- 로컬에서 백엔드 서버를 실행해야 합니다

#### 2. 실제 기기에서 실행 시
**BaseUrl.java 설정:**
```java
private static final boolean IS_PRODUCTION = false;  // 개발 모드

// 개발 환경 URL (실제 기기용 - 로컬 네트워크 IP 사용)
private static final String DEV_BASE_URL = "http://192.168.x.x:9001/";
private static final String DEV_WS_URL = "ws://192.168.x.x:9001/";
private static final String DEV_IMAGE_URL = "http://192.168.x.x:8060";
```

**설명:**
- `192.168.x.x`는 개발 머신의 로컬 네트워크 IP 주소입니다
- 개발 머신과 Android 기기가 같은 WiFi 네트워크에 연결되어 있어야 합니다
- IP 주소 확인: `ifconfig` (Mac/Linux) 또는 `ipconfig` (Windows)

### 프로덕션 환경 설정

**BaseUrl.java 설정:**
```java
private static final boolean IS_PRODUCTION = true;  // 프로덕션 모드

// 프로덕션 환경 URL
private static final String PROD_BASE_URL = "http://13.213.54.140:9000/";
private static final String PROD_WS_URL = "ws://13.213.54.140:9000/";
private static final String PROD_IMAGE_URL = "http://13.213.54.140:9000";
```

**⚠️ 중요**: 프로덕션 APK 빌드 전에 반드시 `IS_PRODUCTION = true`로 설정하세요!

### Android Studio에서 실행 방법

1. **프로젝트 열기**
   ```bash
   cd android_app
   # Android Studio에서 프로젝트 열기
   ```

2. **개발 모드로 실행**
   - `BaseUrl.java`에서 `IS_PRODUCTION = false` 설정
   - 에뮬레이터 또는 실제 기기에서 실행
   - 로컬 백엔드 서버 실행 필요 (또는 프로덕션 서버 사용)

3. **프로덕션 모드로 테스트**
   - `BaseUrl.java`에서 `IS_PRODUCTION = true` 설정
   - Release 빌드로 실행
   - 프로덕션 서버(`13.213.54.140`)에 연결

4. **APK 빌드**
   ```bash
   cd android_app
   ./gradlew assembleRelease
   # 빌드된 APK: app/build/outputs/apk/release/bicbang_v3.1.10.apk
   ```

---

## 다운로드 URL

### APK 다운로드
- **URL**: `http://13.213.54.140:9000/downloads/bicbang_v3.1.10.apk`
- **설명**: Nginx를 통한 APK 다운로드 제공

### APK 배포 방법
```bash
# 로컬에서 APK 빌드 후 배포
./scripts/deploy-apk.sh
```

---

## 데이터베이스 접속 (참고)

> ⚠️ 보안: 데이터베이스는 외부에서 접속할 수 없도록 설정되어 있습니다.

**내부 접속만 가능:**
- **호스트**: `localhost` 또는 `127.0.0.1`
- **포트**: `3306` (내부 네트워크만)
- **데이터베이스**: `torocus`
- **사용자**: `torocus_user`
- **비밀번호**: `.env` 파일 참조

**Docker 컨테이너를 통한 접속:**
```bash
ssh -i cnm.pem ubuntu@13.213.54.140
cd /opt/torocus/app
docker compose exec mysql mysql -uroot -p${MYSQL_ROOT_PASSWORD} torocus
```

---

## 네트워크 포트 요약

| 서비스 | 포트 | 접근 | 설명 |
|--------|------|------|------|
| SSH | 22 | 외부 | 서버 관리 |
| HTTP | 80 | 외부 | 프론트엔드 관리자 패널 (`/admin` 경로) |
| HTTPS | 443 | 외부 | SSL (설정 필요) |
| Backend App | 9001 | 외부 | 모바일 앱 API |
| Backend Admin | 8002 | 외부 | 관리자 API |
| Mobile Gateway | 9000 | 외부 | 모바일 게이트웨이 |
| MySQL | 3306 | 내부만 | 데이터베이스 |
| Redis | 6379 | 내부만 | 캐시 |

---

## 문제 해결

### Android 앱이 서버에 연결되지 않을 때

1. **에뮬레이터 사용 시**
   - `10.0.2.2` 사용 확인
   - 로컬 백엔드 서버 실행 확인

2. **실제 기기 사용 시**
   - 개발 머신과 같은 WiFi 네트워크 확인
   - 방화벽 설정 확인
   - IP 주소가 올바른지 확인

3. **프로덕션 서버 연결 시**
   - `IS_PRODUCTION = true` 확인
   - 서버 IP가 `13.213.54.140`인지 확인
   - 인터넷 연결 확인

### 어드민 패널 접속 불가 시

1. 컨테이너 상태 확인
   ```bash
   docker compose ps
   ```

2. 로그 확인
   ```bash
   docker compose logs frontend
   ```

3. 포트 확인
   ```bash
   curl http://13.213.54.140/
   ```

---

## 보안 체크리스트

- [ ] `.env` 파일 권한: `600` (소유자만 읽기/쓰기)
- [ ] SSH 키 권한: `600`
- [ ] 데이터베이스 포트는 내부 네트워크만 접근 가능
- [ ] Redis 포트는 내부 네트워크만 접근 가능
- [ ] 관리자 계정 비밀번호는 강력하게 설정
- [ ] 정기적인 보안 업데이트 수행

---

**문서 버전**: 1.0  
**최종 업데이트**: 2025-12-11  
**서버 IP**: 13.213.54.140

