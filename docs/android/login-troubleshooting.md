# 로그인 문제 해결 가이드

> Android 앱에서 로그인 시 발생하는 네트워크 타임아웃 및 연결 문제를 진단하고 해결하는 방법을 설명합니다.

## 📋 목차

- [문제 증상](#문제-증상)
- [빠른 진단](#빠른-진단)
- [단계별 해결 방법](#단계별-해결-방법)
- [서버 연결 테스트](#서버-연결-테스트)
- [자주 묻는 질문](#자주-묻는-질문)

---

## 문제 증상

### 일반적인 증상

1. **"request network timeout" 오류**
   - 로그인 버튼 클릭 후 타임아웃 메시지 표시
   - "Requesting..." 상태에서 멈춤

2. **서버 연결 실패**
   - "Failed to connect to the server" 메시지
   - 네트워크 오류 알림

3. **로그인 응답 없음**
   - 로그인 버튼 클릭 후 아무 반응 없음
   - 로딩 스피너만 표시되고 응답 없음

---

## 빠른 진단

### 1. BaseUrl 설정 확인

**파일**: `android_app/app/src/main/java/com/torocus23/network/BaseUrl.java`

확인 사항:
- `IS_PRODUCTION` 값이 올바른지 확인
- 프로덕션 모드: `IS_PRODUCTION = true`
- 프로덕션 서버 URL: `http://13.213.54.140:9000/`

### 2. Android Studio Logcat 확인

1. Android Studio에서 **Logcat** 탭 열기
2. 필터: `BaseUrl` 또는 `RetrofitManager`
3. 앱 실행 시 다음 로그 확인:
   ```
   BaseUrl: ========================================
   BaseUrl: BaseUrl 초기화
   BaseUrl: IS_PRODUCTION: true
   BaseUrl: Base URL: http://13.213.54.140:9000/
   ```

### 3. 서버 연결 테스트

터미널에서 실행:
```bash
# 프로덕션 서버 연결 테스트
curl http://13.213.54.140:9000/

# Health check
curl http://13.213.54.140:9001/actuator/health
```

또는 스크립트 사용:
```bash
./scripts/test-server-connection.sh
```

---

## 단계별 해결 방법

### 1단계: 서버 상태 확인

#### 서버가 실행 중인지 확인

```bash
# SSH로 서버 접속
ssh -i cnm.pem ubuntu@13.213.54.140

# Docker 컨테이너 상태 확인
cd /opt/torocus/app
docker compose ps

# backend-app 서비스 로그 확인
docker compose logs backend-app --tail=50
```

**예상 결과**:
- 모든 컨테이너가 `Up` 상태여야 함
- backend-app이 정상 실행 중이어야 함

#### 서버 재시작 (필요시)

```bash
# 서버에서 실행
docker compose restart backend-app
docker compose restart mobile-gateway
```

### 2단계: 네트워크 설정 확인

#### AndroidManifest.xml 확인

**파일**: `android_app/app/src/main/AndroidManifest.xml`

필수 권한 확인:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

네트워크 보안 설정 확인:
```xml
<application
    android:networkSecurityConfig="@xml/network_config"
    android:usesCleartextTraffic="true">
```

#### network_config.xml 확인

**파일**: `android_app/app/src/main/res/xml/network_config.xml`

HTTP 통신 허용 확인:
```xml
<network-security-config>
    <base-config cleartextTrafficPermitted="true" />
</network-security-config>
```

### 3단계: BaseUrl 설정 확인 및 수정

#### 현재 설정 확인

**파일**: `android_app/app/src/main/java/com/torocus23/network/BaseUrl.java`

**프로덕션 모드 설정**:
```java
private static final boolean IS_PRODUCTION = true;
private static final String PROD_BASE_URL = "http://13.213.54.140:9000/";
```

**개발 모드 설정** (로컬 테스트 시):
```java
private static final boolean IS_PRODUCTION = false;
private static final String DEV_BASE_URL = "http://10.0.2.2:9001/";  // 에뮬레이터
// 또는
private static final String DEV_BASE_URL = "http://192.168.x.x:9001/";  // 실제 기기
```

#### URL 형식 확인

올바른 형식:
- ✅ `http://13.213.54.140:9000/` (마지막에 슬래시 포함)
- ❌ `http://13.213.54.140:9000` (슬래시 없음 - 오류 가능)

### 4단계: 에뮬레이터/기기 네트워크 확인

#### 에뮬레이터

1. 에뮬레이터에서 브라우저 열기
2. `http://13.213.54.140:9000/` 접속 시도
3. 서버 응답 확인

**문제 해결**:
- 에뮬레이터 재시작
- Cold Boot Now (Device Manager에서)

#### 실제 기기

1. 기기와 개발 머신이 같은 WiFi 네트워크에 연결되어 있는지 확인
2. 방화벽이 포트를 차단하지 않는지 확인
3. 기기에서 브라우저로 서버 접속 시도

### 5단계: 타임아웃 설정 조정

#### RetrofitManager 타임아웃 확인

**파일**: `android_app/app/src/main/java/com/torocus23/network/RetrofitManager.java`

현재 설정:
```java
.readTimeout(60, TimeUnit.SECONDS)      // 읽기 타임아웃
.connectTimeout(30, TimeUnit.SECONDS)   // 연결 타임아웃
.writeTimeout(60, TimeUnit.SECONDS)    // 쓰기 타임아웃
```

**타임아웃 증가** (서버 응답이 느린 경우):
```java
.readTimeout(120, TimeUnit.SECONDS)     // 120초로 증가
.connectTimeout(60, TimeUnit.SECONDS)   // 60초로 증가
```

### 6단계: 로그 확인 및 분석

#### Android Studio Logcat

1. **필터 설정**:
   - Tag: `BaseUrl`, `RetrofitManager`, `OkHttp`
   - Level: `Debug` 이상

2. **확인할 로그**:
   ```
   BaseUrl: Base URL: http://13.213.54.140:9000/
   RetrofitManager: Request URL: http://13.213.54.140:9000/app/user/login
   OkHttp: --> POST http://13.213.54.140:9000/app/user/login
   OkHttp: <-- 200 OK (1234ms)
   ```

3. **오류 로그 확인**:
   ```
   SocketTimeoutException: timeout
   UnknownHostException: Unable to resolve host
   ConnectException: Failed to connect to
   ```

#### 네트워크 요청 상세 로그

RetrofitManager의 LogInterceptor가 자동으로 요청/응답을 로그로 출력합니다.

---

## 서버 연결 테스트

### 자동 테스트 스크립트

```bash
# 프로젝트 루트에서 실행
./scripts/test-server-connection.sh
```

**테스트 항목**:
- Mobile Gateway (포트 9000) 접근 가능 여부
- Backend App API (포트 9001) 접근 가능 여부
- 로그인 API 엔드포인트 존재 확인
- 네트워크 기본 연결 테스트

### 수동 테스트

#### 1. 서버 핑 테스트

```bash
ping 13.213.54.140
```

#### 2. 포트 접근 테스트

```bash
# 포트 9000 테스트
curl -v http://13.213.54.140:9000/

# 포트 9001 테스트 (내부 네트워크만 가능할 수 있음)
curl -v http://13.213.54.140:9001/actuator/health
```

#### 3. 로그인 API 테스트

```bash
# 로그인 API 엔드포인트 테스트 (400/401 응답이 정상)
curl -X POST http://13.213.54.140:9000/app/user/login \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "account=test&password=test&type=1"
```

**예상 응답**:
- HTTP 400: 잘못된 요청 (엔드포인트는 접근 가능)
- HTTP 401: 인증 실패 (엔드포인트는 접근 가능)
- HTTP 200: 성공 (테스트 계정인 경우)

---

## 자주 묻는 질문

### Q1: "request network timeout" 오류가 계속 발생합니다.

**해결 방법**:
1. 서버 상태 확인 (`docker compose ps`)
2. 서버 로그 확인 (`docker compose logs backend-app`)
3. BaseUrl 설정 확인 (프로덕션 모드인지 확인)
4. 에뮬레이터/기기 네트워크 연결 확인
5. 타임아웃 값 증가 (RetrofitManager)

### Q2: 에뮬레이터에서만 문제가 발생합니다.

**가능한 원인**:
- 에뮬레이터 네트워크 설정 문제
- 에뮬레이터가 인터넷에 연결되지 않음

**해결 방법**:
1. 에뮬레이터 재시작 (Cold Boot)
2. 에뮬레이터 설정에서 네트워크 확인
3. 개발 머신의 방화벽 설정 확인

### Q3: 실제 기기에서만 문제가 발생합니다.

**가능한 원인**:
- 기기와 서버가 다른 네트워크에 있음
- 방화벽이 포트를 차단함
- BaseUrl이 개발 모드로 설정됨

**해결 방법**:
1. BaseUrl에서 `IS_PRODUCTION = true` 확인
2. 기기에서 브라우저로 서버 접속 테스트
3. 같은 WiFi 네트워크에 연결 확인

### Q4: 서버는 정상인데 앱에서만 연결이 안 됩니다.

**확인 사항**:
1. BaseUrl.java의 URL이 올바른지 확인
2. AndroidManifest.xml의 네트워크 권한 확인
3. network_config.xml의 HTTP 허용 설정 확인
4. 앱 재빌드 및 재설치

### Q5: 로그인은 되는데 다른 API 호출이 실패합니다.

**확인 사항**:
1. 세션 ID가 올바르게 저장되었는지 확인
2. RetrofitManager의 Interceptor에서 sessionId 헤더 추가 확인
3. 서버 로그에서 세션 만료 여부 확인

---

## 추가 리소스

### 관련 문서

- [Android Studio 개발 환경 설정](./android-studio-setup.md)
- [서버 접속 정보](../access-info.md)
- [APK 빌드 및 배포](../deployment/apk-download.md)

### 유용한 명령어

#### 서버 관리
```bash
# 서버 상태 확인
docker compose ps

# 서버 로그 확인
docker compose logs backend-app --tail=100 -f

# 서버 재시작
docker compose restart backend-app mobile-gateway
```

#### 앱 디버깅
```bash
# ADB 로그 확인
adb logcat | grep -E "BaseUrl|RetrofitManager|OkHttp"

# 앱 재설치
adb uninstall com.torocus23
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 문제 해결 체크리스트

진단 시 다음 항목을 순서대로 확인하세요:

- [ ] 서버가 실행 중인가? (`docker compose ps`)
- [ ] 서버 로그에 오류가 없는가? (`docker compose logs backend-app`)
- [ ] BaseUrl.java의 `IS_PRODUCTION`이 올바른가?
- [ ] BaseUrl.java의 URL이 올바른가? (마지막 슬래시 포함)
- [ ] AndroidManifest.xml에 INTERNET 권한이 있는가?
- [ ] network_config.xml에 HTTP 허용 설정이 있는가?
- [ ] 에뮬레이터/기기가 인터넷에 연결되어 있는가?
- [ ] 서버에 직접 접근 가능한가? (`curl http://13.213.54.140:9000/`)
- [ ] Android Studio Logcat에서 BaseUrl 로그가 출력되는가?
- [ ] RetrofitManager의 타임아웃 설정이 적절한가?

---

**문서 버전**: 1.0  
**최종 업데이트**: 2025-01-11  
**작성자**: Development Team






