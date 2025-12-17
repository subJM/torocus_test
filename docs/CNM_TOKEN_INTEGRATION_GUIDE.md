# 🪙 CNM 토큰 (BSV 바이낸스 메인넷) 통합 가이드

## 📋 개요

CNM 토큰은 바이낸스 스마트 체인(BSC) 네트워크의 BEP-20 토큰입니다.
- **컨트랙트 주소**: `0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252`
- **네트워크**: BSC (Binance Smart Chain) Mainnet
- **토큰 표준**: BEP-20 (ERC-20 호환)

---

## ✅ 필요한 정보 (추가로 제공 필요)

### 1. 토큰 기본 정보
- [x] **컨트랙트 주소**: `0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252` ✅
- [ ] **토큰 소수점 자릿수 (Decimals)**: `18` (일반적으로 BEP-20은 18, 확인 필요)
- [ ] **토큰 이름 (Full Name)**: `Chronomancer` 또는 `CNM`
- [ ] **토큰 심볼**: `CNM` ✅
- [ ] **토큰 총 공급량 (Total Supply)**: 확인 필요

### 2. 네트워크 정보
- [x] **네트워크**: BSC (Binance Smart Chain) Mainnet ✅
- [x] **RPC URL**: BSC RPC 사용 (이미 설정됨) ✅
- [ ] **체인 ID**: `56` (BSC Mainnet)

### 3. 가스비 및 수수료 설정
- [ ] **최소 출금 금액**: 예) `10 CNM`
- [ ] **출금 수수료**: 
  - 고정 수수료: 예) `1 CNM`
  - 또는 비율 수수료: 예) `0.1%`
- [ ] **가스비 자동 충전 금액**: 예) `0.01 BNB`
- [ ] **가스비 최소 임계값**: 예) `0.005 BNB`

### 4. 지갑 설정
- [ ] **Hot Wallet 주소**: BSC 주소 (BNB로 가스비 지불)
- [ ] **Hot Wallet 개인키**: (환경 변수로 관리)
- [ ] **Cold Wallet 주소**: 장기 보관용 주소
- [ ] **마스터 가스 지갑 주소**: 가스비 충전용
- [ ] **마스터 가스 지갑 개인키**: (환경 변수로 관리)

### 5. 가격 정보 (선택사항)
- [ ] **초기 가격**: USD 기준
- [ ] **가격 소스**: CoinGecko, CoinMarketCap 등 API 사용 여부

---

## 🔧 구현 단계

### Step 1: 데이터베이스 수정

#### 1.1 `user_wallet` 테이블에 CNM 필드 추가

```sql
-- user_wallet 테이블에 CNM 필드 추가
ALTER TABLE `user_wallet` 
ADD COLUMN `bit_cnm` DECIMAL(20, 8) DEFAULT 0.00000000 COMMENT 'CNM 잔액',
ADD COLUMN `bit_cnm_addr` VARCHAR(100) DEFAULT NULL COMMENT 'CNM 입금 주소';

-- 인덱스 추가 (선택사항)
CREATE INDEX `idx_bit_cnm_addr` ON `user_wallet`(`bit_cnm_addr`);
```

#### 1.2 `fee_config` 테이블에 CNM 수수료 설정 추가

```sql
INSERT INTO `fee_config` (
    `coin_type`, 
    `fee_type`, 
    `fixed_fee`, 
    `rate_fee`, 
    `min_fee`, 
    `max_fee`,
    `gas_refill_amount`,
    `gas_min_threshold`,
    `min_withdraw_amount`,
    `enabled`,
    `created`,
    `modified`
) VALUES (
    'CNM',                    -- 코인 타입
    'hybrid',                 -- 수수료 타입 (hybrid: 고정+비율)
    1.0,                      -- 고정 수수료 (CNM)
    0.001,                    -- 비율 수수료 (0.1%)
    0.1,                      -- 최소 수수료 (CNM)
    100.0,                    -- 최대 수수료 (CNM)
    0.01,                     -- 가스비 자동 충전 금액 (BNB)
    0.005,                    -- 가스비 최소 임계값 (BNB)
    10.0,                     -- 최소 출금 금액 (CNM)
    1,                        -- 활성화
    NOW(),
    NOW()
);
```

#### 1.3 `sys_symbol_contract` 테이블에 CNM 컨트랙트 정보 추가

```sql
INSERT INTO `sys_symbol_contract` (
    `symbol`,
    `chain_type`,
    `contract_address`,
    `decimals`,
    `enabled`,
    `created`,
    `modified`
) VALUES (
    'CNM',
    'BSC',
    '0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252',
    18,  -- decimals (확인 필요)
    1,
    NOW(),
    NOW()
);
```

### Step 2: 백엔드 코드 수정

#### 2.1 `BitCoinConstant.java` 수정

**위치**: `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/constant/BitCoinConstant.java`

```java
// CNM 토큰 상수 추가
public static final String BIT_CNM = "CNM";
public static final String BIT_CNM_BSC20 = "CNM_BSC";

// CNM 컨트랙트 주소
public static String CNM_CONTRACT_ADDRESS = "0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252";
```

#### 2.2 `UserWallet.java` 모델 수정

**위치**: `torocus_backend/torocus-persistent/src/main/java/com/brsx/torocus/model/UserWallet.java`

```java
// CNM 필드 추가
private BigDecimal bitCnm;
private String bitCnmAddr;

// Getter/Setter 추가
public BigDecimal getBitCnm() {
    return bitCnm;
}

public void setBitCnm(BigDecimal bitCnm) {
    this.bitCnm = bitCnm;
}

public String getBitCnmAddr() {
    return bitCnmAddr;
}

public void setBitCnmAddr(String bitCnmAddr) {
    this.bitCnmAddr = bitCnmAddr;
}
```

#### 2.3 `UserWalletServiceImpl.java` 수정

**위치**: `torocus_backend/torocus-service/src/main/java/com/brsx/torocus/service/impl/UserWalletServiceImpl.java`

```java
// getWalletInfo 메서드에 CNM 추가
// CNM Hot Wallet
String cnmAddr = getCentralizedAddress(uid, "CNM", wallet.getBitCnmAddr());
Map<String, String> cnm = new HashMap<>();
cnm.put("amount", wallet.getBitCnm() != null ? wallet.getBitCnm().toPlainString() : "0.000000");
cnm.put("addr", cnmAddr != null ? cnmAddr : "");
cnm.put("name", "CNM");
cnm.put("mayeqlrmb", wallet.getBitCnm() != null ? wallet.getBitCnm().toPlainString() : "0.000000");
response.put("cnm", cnm);

// Total 계산에 CNM 추가
if (wallet.getBitCnm() != null) total = total.add(wallet.getBitCnm());

// createEmptyCoin에 CNM 추가
emptyResponse.put("cnm", createEmptyCoin("CNM"));
```

#### 2.4 `HotWalletConfig.java` 수정

**위치**: `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/config/HotWalletConfig.java`

```java
static {
    register("BTC");
    register("ETH");
    register("TRX");
    register("BNB");
    register("SOL");
    register("USDT_ERC20");
    register("USDT_TRC20");
    register("CNM");  // ← CNM 추가
}
```

#### 2.5 `AddressGenerator.java` 수정

**위치**: `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/util/wallet/AddressGenerator.java`

```java
// generateAddress 메서드에 CNM 케이스 추가
case "CNM":
case "CNM_BSC":
    // BSC 네트워크이므로 BNB와 동일한 주소 생성 로직 사용
    return generateBnbAddress(network != null ? network : "mainnet");
```

#### 2.6 BEP-20 토큰 전송 로직 구현

**위치**: `torocus_backend/torocus-common/src/main/java/com/brsx/torocus/common/util/bnb/BnbKit.java`

기존 `BnbKit` 클래스를 사용하여 CNM 토큰 전송:

```java
// CNM 토큰 전송 예시
BnbKit bnbKit = new BnbKit(
    RpcConfig.getBnbRpcUrl(),
    privateKey,
    "0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252"  // CNM 컨트랙트 주소
);

String txHash = bnbKit.sendBEP20(toAddress, amount);
```

### Step 3: 환경 변수 설정

`.env` 파일에 다음 환경 변수 추가:

```bash
# CNM Hot Wallet
HOT_WALLET_CNM_ADDRESS=0x...
HOT_WALLET_CNM_PRIVATE_KEY=0x...
HOT_WALLET_CNM_MIN_BALANCE=100.0

# CNM Cold Wallet
COLD_WALLET_CNM_ADDRESS=0x...

# CNM 마스터 가스 지갑 (BNB로 가스비 지불)
CNM_GAS_MASTER_PRIVATE_KEY=0x...
CNM_GAS_MASTER_ADDRESS=0x...
```

### Step 4: Android 앱 수정

#### 4.1 `AssetsBean.java` 수정

**위치**: `android_app/app/src/main/java/com/torocus23/model/AssetsBean.java`

```java
// CNM 필드 추가
private CnmBean cnm;

public CnmBean getCnm() {
    return cnm;
}

public void setCnm(CnmBean cnm) {
    this.cnm = cnm;
}

// CnmBean 클래스 추가
public static class CnmBean {
    private String amount;
    private String mayeqlrmb;
    private String name;
    private String addr;
    private String price;
    private String change24h;

    // Getter/Setter 메서드들...
}
```

#### 4.2 `fragment_assets.xml` 수정

**위치**: `android_app/app/src/main/res/layout/fragment_assets.xml`

```xml
<!-- CNM 코인 레이아웃 추가 (BNB 다음에 추가) -->
<LinearLayout
    android:id="@+id/cnm_layout"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginLeft="@dimen/dp_16"
    android:layout_marginRight="@dimen/dp_16"
    android:layout_marginBottom="@dimen/dp_12"
    android:background="@drawable/light_card_bg"
    android:orientation="horizontal"
    android:padding="@dimen/dp_16">
    
    <ImageView
        android:layout_width="48dp"
        android:layout_height="48dp"
        android:src="@drawable/ic_coin_cnm"
        android:background="@drawable/circular_logo_bg" />
    
    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:layout_marginLeft="@dimen/dp_12"
        android:orientation="vertical">
        
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center_vertical">
            
            <TextView
                android:id="@+id/tv_cnm_name"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="CNM"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/font_16"
                android:textStyle="bold" />
            
            <TextView
                android:id="@+id/tv_cnm_price"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="end"
                android:text="$0.00"
                android:textColor="@color/text_primary"
                android:textSize="@dimen/font_14" />
        </LinearLayout>
        
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="@dimen/dp_4"
            android:orientation="horizontal"
            android:gravity="center_vertical">
            
            <TextView
                android:id="@+id/tv_cnm_amount"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0.000000"
                android:textColor="@color/text_secondary"
                android:textSize="@dimen/font_14" />
            
            <TextView
                android:id="@+id/tv_cnm_change"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="end"
                android:text="+0.00%"
                android:textColor="#4CAF50"
                android:textSize="@dimen/font_12" />
        </LinearLayout>
        
        <TextView
            android:id="@+id/tv_cnm_rmb"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="@dimen/dp_2"
            android:text="≈$0.00"
            android:textColor="@color/text_tertiary"
            android:textSize="@dimen/font_12" />
    </LinearLayout>
</LinearLayout>
```

#### 4.3 `AssetsFragment.java` 수정

**위치**: `android_app/app/src/main/java/com/torocus23/activitys/fragment/AssetsFragment.java`

```java
// setupClickListeners 메서드에 CNM 클릭 리스너 추가
View cnmLayout = rootView.findViewById(R.id.cnm_layout);
if (cnmLayout != null) {
    cnmLayout.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (FastClickUtils.isFastClick()) return;
            if (assetsBean == null || assetsBean.getCnm() == null) {
                showShortToast("데이터를 불러오는 중입니다...");
                return;
            }
            openCoinDetailPage("CNM", "Chronomancer", 
                assetsBean.getCnm().getAddr(), 
                parseAmount(assetsBean.getCnm().getAmount()),
                parseAmount(assetsBean.getCnm().getPrice()),
                parseChange(assetsBean.getCnm().getChange24h()));
        }
    });
}

// getWalletInfo 메서드에 CNM 데이터 바인딩 추가
// CNM
if (assetsBean.getCnm() != null) {
    binding.tvCnmName.setText("CNM");
    binding.tvCnmAmount.setText(NumberUtils.dataFormat(assetsBean.getCnm().getAmount()));
    String initialUsdValue = NumberUtils.dataFormat(assetsBean.getCnm().getMayeqlrmb());
    binding.tvCnmRmb.setText("≈$" + initialUsdValue);
    // 가격과 변동률 업데이트...
}

// updatePriceData 메서드에 CNM 가격 업데이트 추가
// CNM (BSC 토큰이므로 BSC 가격 API 사용 또는 수동 설정)
// 가격 정보가 있다면 추가

// updateCoinPrice 메서드에 CNM 케이스 추가
case "CNM":
    if (assetsBean.getCnm() != null) {
        assetsBean.getCnm().setPrice(priceText);
        assetsBean.getCnm().setChange24h(changeText);
        // ... 가치 계산
    }
    break;

// updatePriceUI 메서드에 CNM UI 업데이트 추가
case "CNM":
    if (binding.tvCnmPrice != null) binding.tvCnmPrice.setText(price);
    // ... 변동률 색상 설정
    break;
```

#### 4.4 CNM 아이콘 추가

**위치**: `android_app/app/src/main/res/drawable/ic_coin_cnm.xml`

CNM 토큰 아이콘을 생성하거나 PNG 이미지를 추가합니다.

### Step 5: 블록체인 스캐너 설정 (선택사항)

BSC 네트워크이므로 기존 BSC 스캐너를 사용하여 CNM 토큰 입금을 감지할 수 있습니다.

---

## 📝 체크리스트

### 필수 항목
- [ ] 토큰 소수점 자릿수 (Decimals) 확인
- [ ] 데이터베이스 `user_wallet` 테이블에 CNM 필드 추가
- [ ] 데이터베이스 `fee_config` 테이블에 CNM 수수료 설정 추가
- [ ] 데이터베이스 `sys_symbol_contract` 테이블에 CNM 컨트랙트 정보 추가
- [ ] `BitCoinConstant.java`에 CNM 상수 추가
- [ ] `UserWallet.java` 모델에 CNM 필드 추가
- [ ] `UserWalletServiceImpl.java`에 CNM 로직 추가
- [ ] `HotWalletConfig.java`에 CNM 등록
- [ ] `AddressGenerator.java`에 CNM 주소 생성 로직 추가
- [ ] 환경 변수 설정 (`.env` 파일)
- [ ] Android `AssetsBean.java`에 CNM Bean 추가
- [ ] Android `fragment_assets.xml`에 CNM 레이아웃 추가
- [ ] Android `AssetsFragment.java`에 CNM 로직 추가
- [ ] CNM 아이콘 리소스 추가

### 선택 항목
- [ ] 가격 API 연동 (CoinGecko 등)
- [ ] 블록체인 스캐너 설정
- [ ] 입출금 로직 테스트
- [ ] 수수료 계산 로직 테스트

---

## ⚠️ 주의사항

1. **Decimals 확인**: CNM 토큰의 소수점 자릿수를 정확히 확인해야 합니다. 일반적으로 BEP-20은 18이지만, 컨트랙트에 따라 다를 수 있습니다.

2. **가스비**: CNM 토큰 전송 시 BNB가 가스비로 필요합니다. 사용자 지갑에 충분한 BNB가 있는지 확인해야 합니다.

3. **컨트랙트 검증**: 컨트랙트 주소가 정확한지 BSCScan에서 확인하세요: https://bscscan.com/address/0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252

4. **보안**: 프라이빗 키는 절대 코드에 하드코딩하지 마세요. 환경 변수로만 관리하세요.

5. **테스트**: 메인넷에 배포하기 전에 테스트넷(BSC Testnet)에서 충분히 테스트하세요.

---

## 🔗 참고 링크

- BSC 메인넷 RPC: https://docs.binance.org/smart-chain/developer/rpc.html
- BSCScan: https://bscscan.com/
- BEP-20 표준: https://github.com/binance-chain/BEPs/blob/master/BEP20.md

---

## 📞 추가 정보 필요 시

다음 정보를 제공해주시면 더 정확한 구현이 가능합니다:

1. **토큰 소수점 자릿수 (Decimals)**: `?`
2. **최소 출금 금액**: `? CNM`
3. **출금 수수료**: 고정 `? CNM` 또는 비율 `?%`
4. **Hot Wallet 주소**: `0x...`
5. **Cold Wallet 주소**: `0x...`
6. **초기 가격**: `$?` (USD 기준)

