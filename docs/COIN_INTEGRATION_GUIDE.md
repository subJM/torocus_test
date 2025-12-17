# 🪙 새로운 코인 연동 가이드

이 문서는 새로운 암호화폐 코인을 시스템에 연동하는 방법을 설명합니다.

## 📋 목차

- [개요](#개요)
- [필수 수정 파일](#필수-수정-파일)
- [단계별 가이드](#단계별-가이드)
- [예시: DOGE 코인 추가](#예시-doge-코인-추가)
- [체크리스트](#체크리스트)

---

## 개요

현재 시스템은 다음 코인들을 지원합니다:
- **BTC** (Bitcoin)
- **ETH** (Ethereum)
- **TRX** (Tron)
- **BNB** (BNB Smart Chain)
- **SOL** (Solana)
- **USDT_ERC20** (USDT on Ethereum)
- **USDT_TRC20** (USDT on Tron)

새로운 코인을 추가하려면 여러 파일을 수정해야 합니다.

---

## 필수 수정 파일

### 1. 핵심 설정 파일

#### 1.1 HotWalletConfig.java
**위치**: `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/config/HotWalletConfig.java`

**역할**: Hot Wallet 설정 등록

**수정 내용**:
```java
static {
    register("BTC");
    register("ETH");
    register("TRX");
    register("BNB");
    register("SOL");
    register("USDT_ERC20");
    register("USDT_TRC20");
    register("DOGE");  // ← 새 코인 추가
}
```

#### 1.2 GasConfig.java
**위치**: `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/constant/GasConfig.java`

**역할**: RPC URL, 가스비, 마스터 지갑 설정

**수정 내용**:
```java
// RPC URLs
public static final String ENV_DOGE_RPC_URL = "DOGE_RPC_URL";

// 마스터 가스 지갑 개인키
public static final String ENV_DOGE_GAS_MASTER_KEY = "DOGE_GAS_MASTER_PRIVATE_KEY";

// 마스터 가스 지갑 주소
public static final String ENV_DOGE_GAS_MASTER_ADDRESS = "DOGE_GAS_MASTER_ADDRESS";

// Cold Wallet 주소
public static final String ENV_COLD_WALLET_DOGE = "COLD_WALLET_DOGE_ADDRESS";

// 기본 RPC URL
public static final String DEFAULT_DOGE_RPC_URL = "https://dogecoin-rpc.example.com";

// 가스비 자동 충전 금액
public static final BigDecimal DOGE_GAS_REFILL_AMOUNT = new BigDecimal("10");

// 가스비 최소 임계값
public static final BigDecimal DOGE_GAS_MIN_THRESHOLD = new BigDecimal("5");
```

#### 1.3 RpcConfig.java
**위치**: `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/config/RpcConfig.java`

**역할**: RPC URL 관리 및 백업 URL 설정

**수정 내용**:
```java
// 환경 변수 키
public static final String ENV_DOGE_RPC_URL = "DOGE_RPC_URL";

// 기본 RPC URL
public static final String DEFAULT_DOGE_RPC_URL = "https://dogecoin-rpc.example.com";

// getRpcUrl 메서드에 추가
public static String getDogeRpcUrl() {
    return getEnvOrDefault(ENV_DOGE_RPC_URL, DEFAULT_DOGE_RPC_URL);
}

// getBackupRpcUrls 메서드에 추가
case "DOGE":
case "DOGECOIN":
    backupUrls.add("https://dogecoin-rpc.example.com");
    backupUrls.add("https://dogecoin-rpc-backup.example.com");
    break;
```

### 2. 주소 생성 관련 파일

#### 2.1 AddressGenerator.java
**위치**: `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/util/wallet/AddressGenerator.java`

**역할**: 코인별 주소 생성 로직

**수정 내용**:
```java
/**
 * DOGE 주소 생성
 * @param network "mainnet" 또는 "testnet"
 * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
 */
public static AddressResult generateDogeAddress(String network) {
    try {
        // DOGE는 Bitcoin과 유사한 구조를 사용
        // 실제 구현은 DOGE 라이브러리 필요
        NetworkParameters params = "mainnet".equalsIgnoreCase(network) 
            ? DogeMainNetParams.get() 
            : DogeTestNetParams.get();
        
        ECKey ecKey = new ECKey(secureRandom);
        BigInteger privateKey = ecKey.getPrivKey();
        
        Address address = Address.fromKey(params, ecKey, 
            org.bitcoinj.script.Script.ScriptType.P2PKH);
        
        String addressStr = address.toString();
        String privateKeyHex = privateKey.toString(16);
        String publicKeyHex = ecKey.getPublicKeyAsHex();
        
        logger.info("DOGE 주소 생성 완료: {}", addressStr);
        return new AddressResult(addressStr, privateKeyHex, publicKeyHex);
        
    } catch (Exception e) {
        logger.error("DOGE 주소 생성 실패", e);
        throw new RuntimeException("DOGE 주소 생성 실패: " + e.getMessage(), e);
    }
}

// generateAddress 메서드에 추가
case "DOGE":
case "DOGECOIN":
    return generateDogeAddress(network != null ? network : "mainnet");
```

### 3. 블록체인 스캐너 (선택사항)

#### 3.1 MagicianBlockchainScan.java
**위치**: `torocus_backend/torocus-magician/src/main/java/scanning/MagicianBlockchainScan.java`

**역할**: 블록체인 트랜잭션 스캔

**수정 내용**: 새로운 체인 스캐너 구현체 추가 필요

#### 3.2 ChainScannerFactory.java
**위치**: `torocus_backend/torocus-magician/src/main/java/scanning/chain/factory/ChainScannerFactory.java`

**역할**: 체인 스캐너 팩토리

**수정 내용**: DOGE 스캐너 등록

### 4. 데이터베이스 설정

#### 4.1 fee_config 테이블
**위치**: 데이터베이스 직접 수정 또는 SQL 스크립트

**SQL 예시**:
```sql
INSERT INTO fee_config (
    coin_type, 
    fee_type, 
    fixed_fee, 
    rate_fee, 
    min_fee, 
    max_fee,
    gas_refill_amount,
    gas_min_threshold,
    enabled
) VALUES (
    'DOGE',
    'hybrid',
    0.1,           -- 고정 수수료 (DOGE)
    0.001,         -- 비율 수수료 (0.1%)
    0.01,          -- 최소 수수료
    10.0,          -- 최대 수수료
    10.0,          -- 가스비 자동 충전 금액
    5.0,           -- 가스비 최소 임계값
    1              -- 활성화
);
```

### 5. 환경 변수 설정

#### 5.1 .env 파일
프로덕션 환경에서 다음 환경 변수를 추가해야 합니다:

```bash
# DOGE RPC URL
DOGE_RPC_URL=https://dogecoin-rpc.example.com

# DOGE 마스터 가스 지갑
DOGE_GAS_MASTER_PRIVATE_KEY=your_private_key_here
DOGE_GAS_MASTER_ADDRESS=your_master_address_here

# DOGE Cold Wallet
COLD_WALLET_DOGE_ADDRESS=your_cold_wallet_address_here

# DOGE Hot Wallet
HOT_WALLET_DOGE_ADDRESS=your_hot_wallet_address_here
HOT_WALLET_DOGE_PUBLIC_KEY=your_public_key_here
HOT_WALLET_DOGE_PRIVATE_KEY=your_private_key_here
HOT_WALLET_DOGE_MIN_BALANCE=100.0
```

---

## 단계별 가이드

### Step 1: 코인 정보 확인
1. 코인의 블록체인 네트워크 확인 (Bitcoin 기반, Ethereum 기반, 독립 등)
2. RPC 노드 URL 확인
3. 주소 형식 확인 (Base58, Hex, Bech32 등)
4. 트랜잭션 구조 확인

### Step 2: Java 라이브러리 추가
`torocus_backend/pom.xml` 또는 해당 모듈의 `pom.xml`에 의존성 추가:

```xml
<dependency>
    <groupId>com.dogecoin</groupId>
    <artifactId>dogecoinj-core</artifactId>
    <version>0.15.10</version>
</dependency>
```

### Step 3: 설정 파일 수정
위의 [필수 수정 파일](#필수-수정-파일) 섹션에 따라 파일 수정

### Step 4: 주소 생성 로직 구현
`AddressGenerator.java`에 새로운 코인의 주소 생성 메서드 추가

### Step 5: 블록체인 스캐너 구현 (선택사항)
입출금 자동 감지를 위해 블록체인 스캐너 구현

### Step 6: 데이터베이스 설정
`fee_config` 테이블에 코인 정보 추가

### Step 7: 환경 변수 설정
`.env` 파일에 필요한 환경 변수 추가

### Step 8: 테스트
1. 주소 생성 테스트
2. 입금 감지 테스트
3. 출금 기능 테스트
4. 수수료 계산 테스트

---

## 예시: DOGE 코인 추가

### 1. HotWalletConfig.java 수정

```java
static {
    register("BTC");
    register("ETH");
    register("TRX");
    register("BNB");
    register("SOL");
    register("USDT_ERC20");
    register("USDT_TRC20");
    register("DOGE");  // 추가
}
```

### 2. GasConfig.java 수정

```java
// RPC URLs
public static final String ENV_DOGE_RPC_URL = "DOGE_RPC_URL";

// 마스터 가스 지갑
public static final String ENV_DOGE_GAS_MASTER_KEY = "DOGE_GAS_MASTER_PRIVATE_KEY";
public static final String ENV_DOGE_GAS_MASTER_ADDRESS = "DOGE_GAS_MASTER_ADDRESS";

// Cold Wallet
public static final String ENV_COLD_WALLET_DOGE = "COLD_WALLET_DOGE_ADDRESS";

// 기본값
public static final String DEFAULT_DOGE_RPC_URL = "https://dogecoin-rpc.example.com";
public static final BigDecimal DOGE_GAS_REFILL_AMOUNT = new BigDecimal("10");
public static final BigDecimal DOGE_GAS_MIN_THRESHOLD = new BigDecimal("5");
```

### 3. RpcConfig.java 수정

```java
public static final String ENV_DOGE_RPC_URL = "DOGE_RPC_URL";
public static final String DEFAULT_DOGE_RPC_URL = "https://dogecoin-rpc.example.com";

public static String getDogeRpcUrl() {
    return getEnvOrDefault(ENV_DOGE_RPC_URL, DEFAULT_DOGE_RPC_URL);
}

// getBackupRpcUrls 메서드에 추가
case "DOGE":
case "DOGECOIN":
    backupUrls.add("https://dogecoin-rpc.example.com");
    break;
```

### 4. AddressGenerator.java 수정

```java
public static AddressResult generateDogeAddress(String network) {
    // DOGE 주소 생성 로직 구현
    // ...
}

// generateAddress 메서드에 추가
case "DOGE":
case "DOGECOIN":
    return generateDogeAddress(network != null ? network : "mainnet");
```

### 5. 데이터베이스 설정

```sql
INSERT INTO fee_config (
    coin_type, fee_type, fixed_fee, rate_fee, min_fee, max_fee,
    gas_refill_amount, gas_min_threshold, enabled
) VALUES (
    'DOGE', 'hybrid', 0.1, 0.001, 0.01, 10.0, 10.0, 5.0, 1
);
```

### 6. 환경 변수 설정

```bash
DOGE_RPC_URL=https://dogecoin-rpc.example.com
DOGE_GAS_MASTER_PRIVATE_KEY=...
DOGE_GAS_MASTER_ADDRESS=...
COLD_WALLET_DOGE_ADDRESS=...
HOT_WALLET_DOGE_ADDRESS=...
HOT_WALLET_DOGE_PRIVATE_KEY=...
HOT_WALLET_DOGE_MIN_BALANCE=100.0
```

---

## 체크리스트

새로운 코인을 추가할 때 다음 항목들을 확인하세요:

### 필수 항목
- [ ] `HotWalletConfig.java`에 코인 등록
- [ ] `GasConfig.java`에 RPC URL 및 가스 설정 추가
- [ ] `RpcConfig.java`에 RPC URL 관리 추가
- [ ] `AddressGenerator.java`에 주소 생성 로직 추가
- [ ] 데이터베이스 `fee_config` 테이블에 코인 정보 추가
- [ ] `.env` 파일에 환경 변수 추가

### 선택 항목 (기능에 따라)
- [ ] 블록체인 스캐너 구현 (`torocus-magician`)
- [ ] 입출금 로직 구현
- [ ] 수수료 계산 로직 수정
- [ ] 프론트엔드에 코인 추가 (관리자 패널)
- [ ] Android 앱에 코인 추가

### 테스트 항목
- [ ] 주소 생성 테스트
- [ ] 입금 감지 테스트
- [ ] 출금 기능 테스트
- [ ] 수수료 계산 테스트
- [ ] Hot Wallet 자동 충전 테스트

---

## 주의사항

1. **보안**: 프라이빗 키는 절대 코드에 하드코딩하지 마세요. 환경 변수로만 관리하세요.

2. **테스트**: 메인넷에 배포하기 전에 테스트넷에서 충분히 테스트하세요.

3. **RPC 노드**: 프로덕션 환경에서는 안정적인 RPC 노드를 사용하세요 (QuickNode, Alchemy, Infura 등).

4. **가스비**: 각 코인의 가스비 구조를 이해하고 적절한 임계값을 설정하세요.

5. **백업**: RPC 노드는 여러 개의 백업 URL을 준비하세요.

---

## 참고 파일 위치

| 파일 | 경로 |
|------|------|
| HotWalletConfig | `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/config/HotWalletConfig.java` |
| GasConfig | `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/constant/GasConfig.java` |
| RpcConfig | `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/config/RpcConfig.java` |
| AddressGenerator | `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/util/wallet/AddressGenerator.java` |
| 블록체인 스캐너 | `torocus_backend/torocus-magician/src/main/java/scanning/` |

---


