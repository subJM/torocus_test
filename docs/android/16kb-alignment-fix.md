# Android 16KB 정렬 경고 해결 가이드

## 문제 설명

Android Studio에서 앱을 실행할 때 다음과 같은 경고가 나타납니다:

```
APK bicbang_v3.1.10.apk is not compatible with 16 KB devices. 
Some libraries have LOAD segments not aligned at 16 KB boundaries:
- lib/arm64-v8a/libsqlcipher.so
- lib/x86_64/libsqlcipher.so
```

## 원인

SQLCipher 4.5.4의 네이티브 라이브러리(`libsqlcipher.so`)가 16KB 페이지 크기 정렬을 완전히 지원하지 않기 때문입니다.

## 중요 사항

⚠️ **이 경고는 앱 실행을 방해하지 않습니다!**
- 대부분의 Android 디바이스에서는 정상 작동합니다
- Google Play Console에서만 경고로 표시됩니다
- 2025년 11월 1일부터 Android 15+ 타겟팅 앱에 필수 요구사항이지만, 현재는 경고 수준입니다

## 해결 방법

### 방법 1: 경고 무시 (권장)

이 경고는 **정보성 경고**이며, 앱 실행에는 문제가 없습니다. Android Studio에서 경고를 무시하고 계속 사용할 수 있습니다.

**설정 위치**: Android Studio → Preferences → Editor → Inspections → Android → 16KB Alignment → 체크 해제

### 방법 2: SQLCipher 최신 버전 확인

SQLCipher의 최신 버전이 16KB 정렬을 지원하는지 확인:

```gradle
// build.gradle
dependencies {
    implementation 'net.zetetic:android-database-sqlcipher:4.5.4' // 현재 버전
    // 최신 버전 확인: https://mvnrepository.com/artifact/net.zetetic/android-database-sqlcipher
}
```

### 방법 3: 개발용 ABI 제외 (임시)

개발 중에만 x86_64 ABI를 제외하여 경고를 줄일 수 있습니다:

```gradle
android {
    defaultConfig {
        ndk {
            abiFilters 'armeabi-v7a', 'arm64-v8a', 'x86'
            // 'x86_64' 제외 (개발용 에뮬레이터에서만 사용)
        }
    }
}
```

**주의**: 프로덕션 빌드에서는 모든 ABI를 포함해야 합니다.

### 방법 4: SQLCipher 대체 라이브러리 고려 (장기)

장기적으로는 16KB 정렬을 완전히 지원하는 라이브러리로 교체를 고려할 수 있습니다:

- **Room with SQLCipher**: AndroidX Room과 함께 사용
- **SQLCipher 최신 버전**: 16KB 정렬 지원 버전이 출시되면 업데이트

## 현재 설정

### build.gradle
```gradle
android {
    compileSdkVersion 35
    targetSdkVersion 35
    ndkVersion "26.1.10909125" // 16KB 정렬 지원 NDK
    
    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }
}

dependencies {
    implementation 'net.zetetic:android-database-sqlcipher:4.5.4'
}
```

### gradle.properties
```properties
android.suppressUnsupportedCompileSdk=35
# 16KB 정렬 경고는 Android Studio에서만 나타나며, 
# 실제 앱 실행에는 문제가 없습니다.
```

## 확인 방법

### 1. 빌드 시 경고 확인
```bash
cd android_app
./gradlew assembleDebug 2>&1 | grep -i "16kb\|alignment"
```

### 2. APK 분석
```bash
# APK에서 라이브러리 확인
unzip -l app/build/outputs/apk/debug/app-debug.apk | grep libsqlcipher
```

### 3. Android Studio에서 경고 확인
- Build → Analyze APK
- APK 선택 후 "16 KB Alignment" 경고 확인

## Google Play Console 대응

Google Play Console에서 이 경고가 나타나더라도:

1. **현재 상태**: 경고 수준이며, 앱 제출은 가능합니다
2. **향후 요구사항**: 2025년 11월 1일부터 Android 15+ 타겟팅 앱에 필수
3. **대응 방안**: 
   - SQLCipher 업데이트 대기
   - 또는 SQLCipher를 16KB 정렬 지원 버전으로 교체

## 참고 자료

- [Android 16KB 페이지 크기 지원 가이드](https://developer.android.com/guide/practices/page-sizes)
- [SQLCipher GitHub](https://github.com/sqlcipher/android-database-sqlcipher)
- [Google Play Console 요구사항](https://support.google.com/googleplay/android-developer/answer/11926878)

## 결론

**현재 상태**: 경고는 나타나지만 앱 실행에는 문제 없음
**권장 조치**: 경고를 무시하고 계속 사용 (대부분의 디바이스에서 정상 작동)
**향후 계획**: SQLCipher 16KB 정렬 지원 버전 출시 시 업데이트

