# 로그인 문제 빠른 진단 가이드

> 개발팀을 위한 로그인 문제 빠른 진단 및 해결 가이드

## 📋 목차

- [Logcat에서 확인할 로그 태그](#logcat에서-확인할-로그-태그)
- [단계별 진단 체크리스트](#단계별-진단-체크리스트)
- [일반적인 문제 및 해결 방법](#일반적인-문제-및-해결-방법)
- [서버 연결 테스트 방법](#서버-연결-테스트-방법)
- [에러 코드별 해결 방법](#에러-코드별-해결-방법)

---

## Logcat에서 확인할 로그 태그

### 필수 확인 태그

로그인 문제 진단 시 다음 태그로 필터링하여 확인하세요:

1. **`LoginActivity`** - 로그인 프로세스 전체 추적
   ```
   tag:LoginActivity
   ```

2. **`BaseObserver`** - API 응답 및 에러 확인
   ```
   tag:BaseObserver
   ```

3. **`RetrofitManager`** - 네트워크 초기화 확인
   ```
   tag:RetrofitManager
   ```

4. **`BaseUrl`** - 서버 URL 설정 확인
   ```
   tag:BaseUrl
   ```

5. **`okhttp`** - HTTP 요청/응답 상세 (디버그 모드에서만)
   ```
   tag:okhttp
   ```

### 복합 필터 (권장)

모든 로그인 관련 로그를 한 번에 보기:
```
tag:LoginActivity | tag:BaseObserver | tag:RetrofitManager | tag:BaseUrl
```

---

## 단계별 진단 체크리스트

### 1단계: 앱 시작 시 초기화 확인

**확인 항목:**
- [ ] BaseUrl 초기화 로그 확인
- [ ] RetrofitManager 초기화 로그 확인
- [ ] MyApplication 초기화 확인

**예상 로그:**
```
D/BaseUrl: ========================================
D/BaseUrl: BaseUrl 초기화
D/BaseUrl: IS_PRODUCTION: true
D/BaseUrl: Base URL: http://13.213.54.140:9000/
D/BaseUrl: ========================================

D/RetrofitManager: ========================================
D/RetrofitManager: RetrofitManager 초기화 시작
D/RetrofitManager: BaseUrl: http://13.213.54.140:9000/
D/RetrofitManager: MyApplication 확인됨
D/RetrofitManager: RetrofitManager 초기화 완료
```

**문제 발견 시:**
- BaseUrl 로그가 없음 → BaseUrl 클래스가 로드되지 않음
- RetrofitManager 초기화 실패 → 예외 메시지 확인
- MyApplication null → 앱 초기화 문제

### 2단계: 로그인 버튼 클릭 시 확인

**확인 항목:**
- [ ] 로그인 시작 로그 확인
- [ ] 네트워크 상태 확인 로그
- [ ] API 호출 시작 로그

**예상 로그:**
```
D/LoginActivity: ========================================
D/LoginActivity: === 로그인 시작 ===
D/LoginActivity: Account: 13800138000
D/LoginActivity: Type: 1 (1=手机号, 2=邮箱)
D/LoginActivity: BaseUrl: http://13.213.54.140:9000/
D/LoginActivity: 네트워크 연결 확인됨
D/LoginActivity: API 호출 시작: accountLogin
D/LoginActivity: RetrofitManager 초기화 확인 중...
D/LoginActivity: ApiService 초기화 완료
```

**문제 발견 시:**
- "네트워크 연결 없음" → 에뮬레이터/기기 네트워크 확인
- "ApiService is null" → RetrofitManager 초기화 실패
- 로그가 중간에 끊김 → 예외 발생 가능성

### 3단계: API 응답 확인

**확인 항목:**
- [ ] BaseObserver의 onNext 호출 여부
- [ ] 응답 코드 확인
- [ ] 성공/실패 로그 확인

**성공 시 예상 로그:**
```
D/BaseObserver: API Response - Code: 200, Msg: 
D/LoginActivity: ========================================
D/LoginActivity: === 로그인 성공 ===
D/LoginActivity: Response Code: 200
D/LoginActivity: User Data: ID=xxx, NickName=xxx
```

**실패 시 예상 로그:**
```
E/BaseObserver: ========================================
E/BaseObserver: === API 에러 발생 ===
E/BaseObserver: Exception Type: java.net.SocketTimeoutException
E/BaseObserver: 원인: 서버 응답 타임아웃 (서버가 응답하지 않음)
E/LoginActivity: === 로그인 실패 ===
E/LoginActivity: Error Code: 408, Message: 요청 시간이 초과되었습니다
```

### 4단계: 에러 타입별 확인

**에러 타입별 확인 사항:**

1. **UnknownHostException**
   - [ ] 서버 URL이 올바른지 확인
   - [ ] DNS 해석 가능 여부 확인
   - [ ] 네트워크 연결 상태 확인

2. **SocketTimeoutException**
   - [ ] 서버가 실행 중인지 확인
   - [ ] 방화벽 설정 확인
   - [ ] 서버 응답 시간 확인

3. **ConnectException**
   - [ ] 서버 포트가 열려있는지 확인
   - [ ] 서버가 실행 중인지 확인
   - [ ] 네트워크 연결 상태 확인

4. **JsonSyntaxException / MalformedJsonException**
   - [ ] 서버 응답 형식 확인
   - [ ] API 엔드포인트 확인
   - [ ] 서버 로그 확인

---

## 일반적인 문제 및 해결 방법

### 문제 1: "Requesting..." 상태에서 멈춤

**증상:**
- 로그인 버튼 클릭 후 "Requesting..." 표시
- 응답이 없음
- 로그인 화면에서 벗어나지 않음

**진단 방법:**
1. Logcat에서 `tag:LoginActivity` 필터 적용
2. "=== 로그인 시작 ===" 로그 확인
3. "API 호출 시작" 로그 확인
4. BaseObserver의 onError 또는 onNext 호출 여부 확인

**가능한 원인:**
- 네트워크 연결 없음
- 서버 응답 없음 (타임아웃)
- RetrofitManager 초기화 실패
- BaseObserver의 onError가 호출되지 않음

**해결 방법:**
1. 네트워크 연결 확인
2. 서버 상태 확인
3. Logcat에서 에러 로그 확인
4. 타임아웃 시간 확인 (현재 30초)

### 문제 2: "서버에 연결할 수 없습니다" 오류

**증상:**
- UnknownHostException 발생
- "Failed to connect to the server" 메시지

**진단 방법:**
```
E/BaseObserver: Exception Type: java.net.UnknownHostException
E/BaseObserver: 원인: 서버 호스트를 찾을 수 없음 (DNS 실패 또는 네트워크 연결 없음)
```

**해결 방법:**
1. **BaseUrl 확인**
   - `BaseUrl.java`에서 `IS_PRODUCTION` 값 확인
   - 프로덕션 URL: `http://13.213.54.140:9000/`

2. **네트워크 연결 확인**
   - 에뮬레이터: Settings > Network & Internet
   - 실제 기기: WiFi/모바일 데이터 확인

3. **서버 상태 확인**
   ```bash
   curl http://13.213.54.140:9000/
   ping 13.213.54.140
   ```

### 문제 3: "요청 시간이 초과되었습니다" 오류

**증상:**
- SocketTimeoutException 발생
- 30초 후 타임아웃 메시지 표시

**진단 방법:**
```
E/BaseObserver: Exception Type: java.net.SocketTimeoutException
E/BaseObserver: 원인: 서버 응답 타임아웃 (서버가 응답하지 않음)
E/LoginActivity: Error Code: 408
```

**해결 방법:**
1. **서버 상태 확인**
   - 서버가 실행 중인지 확인
   - 서버 로그 확인
   - API 엔드포인트 확인

2. **네트워크 지연 확인**
   - 서버와의 네트워크 지연 시간 확인
   - 방화벽 설정 확인

3. **타임아웃 시간 조정** (필요 시)
   - `RetrofitManager.java`의 `readTimeout` 확인
   - 현재: 60초

### 문제 4: RetrofitManager 초기화 실패

**증상:**
- "ApiService is null" 로그
- 로그인 시도 시 즉시 실패

**진단 방법:**
```
E/RetrofitManager: ========================================
E/RetrofitManager: RetrofitManager 초기화 실패
E/RetrofitManager: Exception: ...
```

**해결 방법:**
1. **BaseUrl 확인**
   - BaseUrl이 null이 아닌지 확인
   - BaseUrl 로그 확인

2. **MyApplication 확인**
   - MyApplication이 정상 초기화되었는지 확인
   - AndroidManifest.xml에서 Application 클래스 확인

3. **예외 메시지 확인**
   - Logcat에서 상세 예외 메시지 확인
   - 스택 트레이스 확인

### 문제 5: JSON 파싱 오류

**증상:**
- JsonSyntaxException 발생
- "Data parsing error" 메시지

**진단 방법:**
```
E/BaseObserver: Exception Type: com.google.gson.JsonSyntaxException
E/BaseObserver: 원인: JSON 파싱 오류 (서버 응답 형식이 잘못됨)
```

**해결 방법:**
1. **서버 응답 확인**
   - 서버 로그에서 실제 응답 확인
   - 응답 형식이 올바른지 확인

2. **API 엔드포인트 확인**
   - 로그인 API 엔드포인트 확인
   - 요청 파라미터 확인

3. **모델 클래스 확인**
   - UserBean 클래스 확인
   - 서버 응답과 모델 클래스 매칭 확인

---

## 서버 연결 테스트 방법

### 1. 터미널에서 서버 연결 테스트

```bash
# 서버 연결 테스트
curl -v http://13.213.54.140:9000/

# 로그인 API 테스트 (예시)
curl -X POST http://13.213.54.140:9000/app/user/login \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "account=13800138000&password=test123&type=1"

# 서버 응답 시간 확인
time curl http://13.213.54.140:9000/
```

### 2. 에뮬레이터에서 네트워크 테스트

1. 에뮬레이터에서 브라우저 열기
2. `http://13.213.54.140:9000/` 접속 시도
3. 연결 가능 여부 확인

### 3. ADB를 통한 네트워크 테스트

```bash
# 에뮬레이터에 연결
adb shell

# 네트워크 연결 확인
ping -c 4 13.213.54.140

# DNS 해석 확인
nslookup 13.213.54.140
```

---

## 에러 코드별 해결 방법

### HTTP 상태 코드

| 코드 | 의미 | 해결 방법 |
|------|------|----------|
| **200** | 성공 | 정상 작동 |
| **401** | 인증 실패 | 세션 만료, 재로그인 필요 |
| **403** | 권한 없음 | 접근 권한 확인 |
| **404** | 리소스 없음 | API 엔드포인트 확인 |
| **408** | 타임아웃 | 서버 응답 시간 확인 |
| **500** | 서버 오류 | 서버 로그 확인 |
| **502** | 게이트웨이 오류 | 서버 연결 실패, 네트워크 확인 |
| **503** | 서비스 불가 | 서버 상태 확인 |

### 앱 내부 에러 코드

| 코드 | 의미 | 해결 방법 |
|------|------|----------|
| **408** | 네트워크 타임아웃 | 서버 응답 시간 확인, 네트워크 연결 확인 |
| **500** | 일반 오류 | 예외 타입 확인, 로그 확인 |
| **502** | 서버 연결 실패 | UnknownHostException, 네트워크 확인 |
| **503** | 네트워크 오류 | SocketException, IO Exception |

---

## 빠른 진단 워크플로우

### Step 1: Logcat 필터 설정

```
tag:LoginActivity | tag:BaseObserver | tag:RetrofitManager
```

### Step 2: 로그인 시도

1. 앱 실행
2. 로그인 화면에서 계정 입력
3. 로그인 버튼 클릭

### Step 3: 로그 확인 순서

1. **BaseUrl 초기화 확인**
   ```
   D/BaseUrl: Base URL: http://13.213.54.140:9000/
   ```

2. **로그인 시작 확인**
   ```
   D/LoginActivity: === 로그인 시작 ===
   ```

3. **네트워크 확인**
   ```
   D/LoginActivity: 네트워크 연결 확인됨
   ```

4. **API 호출 확인**
   ```
   D/LoginActivity: API 호출 시작: accountLogin
   ```

5. **응답 확인**
   - 성공: `D/LoginActivity: === 로그인 성공 ===`
   - 실패: `E/BaseObserver: === API 에러 발생 ===`

### Step 4: 문제 위치 파악

- **로그가 1단계에서 멈춤**: BaseUrl 초기화 문제
- **로그가 2단계에서 멈춤**: 로그인 메서드 호출 문제
- **로그가 3단계에서 멈춤**: 네트워크 연결 문제
- **로그가 4단계에서 멈춤**: RetrofitManager 초기화 문제
- **로그가 5단계에서 실패**: 서버 응답 문제

---

## 추가 진단 도구

### 1. 네트워크 상태 확인

**코드에서 확인:**
```java
boolean isConnected = NetWorkUtils.isNetWorkEnable(context);
Log.d(TAG, "Network connected: " + isConnected);
```

### 2. BaseUrl 확인

**코드에서 확인:**
```java
Log.d(TAG, "BaseUrl: " + BaseUrl.url);
Log.d(TAG, "IS_PRODUCTION: " + BaseUrl.IS_PRODUCTION);
```

### 3. RetrofitManager 상태 확인

**코드에서 확인:**
```java
ApiService service = RetrofitManager.getApiService();
if (service == null) {
    Log.e(TAG, "ApiService is null!");
} else {
    Log.d(TAG, "ApiService initialized");
}
```

---

## 문제 해결 확인 체크리스트

해결이 완료되면 다음을 확인하세요:

- [ ] Logcat에서 "=== 로그인 성공 ===" 로그 확인
- [ ] 앱이 MainActivity로 정상 이동
- [ ] 세션 ID가 정상 저장됨
- [ ] 에러 로그가 없음
- [ ] 네트워크 타임아웃이 발생하지 않음

---

## 참고 문서

- [로그인 문제 해결 가이드](./login-troubleshooting.md) - 일반적인 로그인 문제 해결
- [Android Studio 설정 가이드](./android-studio-setup.md) - 개발 환경 설정
- [에뮬레이터 GMS 문제 해결](./emulator-gms-fix.md) - Google Play Services 문제

---

**문서 버전**: 1.0  
**최종 업데이트**: 2025-12-12  
**작성자**: Development Team



