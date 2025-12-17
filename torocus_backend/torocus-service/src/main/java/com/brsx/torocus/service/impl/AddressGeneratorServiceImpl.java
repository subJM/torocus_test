package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.util.TronUtils;
import com.brsx.torocus.common.util.wallet.AddressGenerator;
import com.brsx.torocus.mapper.DepositAddressMappingMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.DepositAddressMapping;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.service.IAddressGeneratorService;
import com.brsx.torocus.service.IHotWalletService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.utils.Numeric;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 주소 생성 서비스 구현
 * 사용자별 고유 입금 주소 생성 (메인넷 주소, RPC 불필요)
 * DepositAddressMapping에 저장하여 입금 추적
 */
@Service
public class AddressGeneratorServiceImpl implements IAddressGeneratorService {

    private static final Logger logger = LoggerFactory.getLogger(AddressGeneratorServiceImpl.class);

    // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
    private static final String[] DEFAULT_COINS = {"USDT_TRC20", "TRX", "CNM", "BNB"};

    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private DepositAddressMappingMapper depositAddressMappingMapper;

    @Resource
    private IHotWalletService hotWalletService;

    // 가짜 주소 패턴 감지를 위한 정규식
    private static final Pattern FAKE_ADDRESS_PATTERN = Pattern.compile(".*(USDT|TRX|BNB|CNM|\\d{10,}).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern REPEATED_ZEROS_PATTERN = Pattern.compile("^[T0x][0]+.*");

    /**
     * 메인넷 주소 유효성 검증
     * @param address 검증할 주소
     * @param coinType 코인 타입 (USDT_TRC20, TRX, CNM, BNB)
     * @return 유효한 메인넷 주소이면 true, 가짜 주소이면 false
     */
    private boolean isValidMainnetAddress(String address, String coinType) {
        if (StringUtils.isBlank(address)) {
            return false;
        }

        String coin = coinType.trim().toUpperCase(Locale.ROOT);

        // 가짜 주소 패턴 감지
        if (FAKE_ADDRESS_PATTERN.matcher(address).matches()) {
            // 코인명이 주소에 포함되어 있으면 가짜 주소
            if (address.toUpperCase().contains("USDT") || 
                address.toUpperCase().contains("TRX") || 
                address.toUpperCase().contains("BNB") || 
                address.toUpperCase().contains("CNM")) {
                logger.warn("가짜 주소 감지 (코인명 포함) - address: {}, coin: {}", address, coin);
                return false;
            }
        }

        // 반복된 0 패턴 감지 (예: T0000000000000000000000000020000004USDT)
        if (REPEATED_ZEROS_PATTERN.matcher(address).matches()) {
            logger.warn("가짜 주소 감지 (반복된 0 패턴) - address: {}, coin: {}", address, coin);
            return false;
        }

        try {
            switch (coin) {
                case "TRX":
                case "USDT_TRC20":
                    // TRON 주소 검증: T로 시작, 34자, Base58 인코딩 가능
                    if (!address.startsWith("T") || address.length() != 34) {
                        logger.warn("TRON 주소 형식 오류 - address: {}, length: {}", address, address.length());
                        return false;
                    }
                    // Base58 디코딩 시도하여 유효성 검증
                    try {
                        String hexAddress = TronUtils.toHexAddress(address);
                        if (StringUtils.isBlank(hexAddress) || !hexAddress.startsWith("41")) {
                            logger.warn("TRON 주소 디코딩 실패 또는 잘못된 prefix - address: {}, hex: {}", address, hexAddress);
                            return false;
                        }
                        return true;
                    } catch (Exception e) {
                        logger.warn("TRON 주소 디코딩 실패 - address: {}, error: {}", address, e.getMessage());
                        return false;
                    }

                case "BNB":
                case "CNM":
                    // Ethereum/BSC 주소 검증: 0x로 시작, 42자, hex 문자만
                    if (!address.startsWith("0x") || address.length() != 42) {
                        logger.warn("BSC 주소 형식 오류 - address: {}, length: {}", address, address.length());
                        return false;
                    }
                    // Hex 문자만 포함하는지 검증
                    String hexPart = address.substring(2);
                    if (!Numeric.containsHexPrefix(address) || !isValidHexString(hexPart)) {
                        logger.warn("BSC 주소 hex 형식 오류 - address: {}", address);
                        return false;
                    }
                    return true;

                default:
                    logger.warn("지원하지 않는 코인 타입 - coin: {}", coin);
                    return false;
            }
        } catch (Exception e) {
            logger.error("주소 유효성 검증 중 오류 - address: {}, coin: {}, error: {}", address, coin, e.getMessage());
            return false;
        }
    }

    /**
     * Hex 문자열 유효성 검증
     */
    private boolean isValidHexString(String hex) {
        if (StringUtils.isBlank(hex)) {
            return false;
        }
        try {
            // Hex 문자만 포함하는지 확인 (0-9, a-f, A-F)
            return hex.matches("^[0-9a-fA-F]+$");
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    @Transactional
    public String generateAndSaveAddress(Long uid, String coinType) {
        if (uid == null || uid <= 0) {
            throw new IllegalArgumentException("유효하지 않은 사용자 ID: " + uid);
        }
        if (StringUtils.isBlank(coinType)) {
            throw new IllegalArgumentException("코인 타입이 필요합니다");
        }

        String coin = coinType.trim().toUpperCase(Locale.ROOT);

        // 기존 DepositAddressMapping 확인
        List<DepositAddressMapping> existingMappings = depositAddressMappingMapper.selectByUser(uid);
        DepositAddressMapping existingMapping = null;
        for (DepositAddressMapping mapping : existingMappings) {
            if (coin.equalsIgnoreCase(mapping.getCoinType())) {
                existingMapping = mapping;
                break;
            }
        }

        String userAddress = null;
        if (existingMapping != null && StringUtils.isNotBlank(existingMapping.getExternalAddress())) {
            // 기존 주소 유효성 검증
            String existingAddress = existingMapping.getExternalAddress();
            if (isValidMainnetAddress(existingAddress, coin)) {
                // 유효한 주소이면 사용
                userAddress = existingAddress;
                logger.info("기존 유효한 입금 주소 사용 - uid: {}, coin: {}, address: {}", uid, coin, userAddress);
            } else {
                // 가짜 주소이면 삭제하고 새로 생성
                logger.warn("가짜 주소 감지 및 삭제 - uid: {}, coin: {}, fake address: {}", uid, coin, existingAddress);
                depositAddressMappingMapper.deleteById(existingMapping.getId());
                existingMapping = null; // 새로 생성하도록 설정
                userAddress = null; // 새로 생성하도록 설정
            }
        }
        
        if (userAddress == null || StringUtils.isBlank(userAddress)) {
            // 새로운 메인넷 주소 생성 (RPC 불필요)
            try {
                logger.info("주소 생성 시작 - uid: {}, coin: {}", uid, coin);
                AddressGenerator.AddressResult result = AddressGenerator.generateAddress(coin, "mainnet");
                
                if (result == null || StringUtils.isBlank(result.getAddress())) {
                    throw new RuntimeException("주소 생성 실패: 결과가 null이거나 주소가 비어있습니다");
                }

                userAddress = result.getAddress();
                logger.info("새로운 메인넷 주소 생성 완료 - uid: {}, coin: {}, address: {}", uid, coin, userAddress);

                // DepositAddressMapping 저장
                DepositAddressMapping mapping = new DepositAddressMapping();
                mapping.setUserId(uid);
                mapping.setCoinType(coin);
                mapping.setExternalAddress(userAddress);
                mapping.setAssetCode(resolveAssetCode(coin));
                mapping.setStatus(1);
                mapping.setCreated(new Date());
                mapping.setModified(new Date());
                depositAddressMappingMapper.insert(mapping);
                logger.info("DepositAddressMapping 저장 완료 - uid: {}, coin: {}, address: {}", uid, coin, userAddress);
            } catch (IllegalArgumentException e) {
                // 지원하지 않는 코인 타입
                logger.error("지원하지 않는 코인 타입 - uid: {}, coin: {}, error: {}", uid, coin, e.getMessage());
                throw new IllegalArgumentException("지원하지 않는 코인 타입: " + coin + " - " + e.getMessage(), e);
            } catch (Exception e) {
                logger.error("주소 생성 실패 - uid: {}, coin: {}, error: {}", uid, coin, e.getMessage(), e);
                throw new RuntimeException("메인넷 주소 생성 실패 [코인: " + coin + ", 원인: " + e.getMessage() + "]", e);
            }
        }

        // UserWallet에도 주소 저장 (표시용)
        UserWallet wallet = getOrCreateWallet(uid);
        boolean updated = syncAddress(wallet, coin, userAddress);
        if (updated) {
            UserWallet updateWallet = new UserWallet();
            updateWallet.setId(wallet.getId());
            updateWallet.setVersion(wallet.getVersion());
            updateWallet.setModified(new Date());
            applyAddressToEntity(updateWallet, coin, userAddress);
            int affected = userWalletMapper.update(updateWallet);
            if (affected <= 0) {
                logger.warn("UserWallet 주소 업데이트 실패 - uid: {}, coin: {}", uid, coin);
            } else {
                logger.info("UserWallet 주소 저장 완료 - uid: {}, coin: {}, address: {}", uid, coin, userAddress);
            }
        }

        return userAddress;
    }

    /**
     * 코인 타입에 따른 자산 코드 반환
     */
    private String resolveAssetCode(String coinType) {
        switch (coinType.toUpperCase(Locale.ROOT)) {
            case "USDT_TRC20":
                return "USDT_TRC20";
            case "CNM":
            case "CNM_BSC":
                return "CNM";
            case "BNB":
                return "BNB";
            case "TRX":
                return "TRX";
            default:
                throw new IllegalArgumentException("지원하지 않는 코인 타입: " + coinType);
        }
    }

    @Override
    @Transactional
    public boolean generateAllAddresses(Long uid) {
        boolean success = true;
        for (String coin : DEFAULT_COINS) {
            try {
                generateAndSaveAddress(uid, coin);
            } catch (Exception e) {
                success = false;
                logger.error("주소 생성 실패 - uid: {}, coin: {}", uid, coin, e);
            }
        }
        return success;
    }

    @Override
    public String getOrGenerateAddress(Long uid, String coinType) {
        if (uid == null || uid <= 0) {
            throw new IllegalArgumentException("유효하지 않은 사용자 ID: " + uid);
        }
        if (StringUtils.isBlank(coinType)) {
            throw new IllegalArgumentException("코인 타입이 필요합니다");
        }

        UserWallet wallet = getOrCreateWallet(uid);
        String coin = coinType.trim().toUpperCase(Locale.ROOT);
        String address = resolveCurrentAddress(wallet, coin);
        if (StringUtils.isNotBlank(address)) {
            return address;
        }
        return generateAndSaveAddress(uid, coin);
    }

    private UserWallet getOrCreateWallet(Long uid) {
        UserWallet wallet = userWalletMapper.selectUserWalletByUid(uid);
        if (wallet == null) {
            wallet = new UserWallet();
            wallet.setUid(uid);
            userWalletMapper.create(wallet);
            wallet = userWalletMapper.selectUserWalletByUid(uid);
        }
        return wallet;
    }

    private boolean syncAddress(UserWallet wallet, String coin, String hotAddress) {
        String current = resolveCurrentAddress(wallet, coin);
        if (StringUtils.isBlank(current) || !hotAddress.equalsIgnoreCase(current)) {
            setAddressField(wallet, coin, hotAddress);
            return true;
        }
        return false;
    }

    private void applyAddressToEntity(UserWallet target, String coin, String hotAddress) {
        switch (coin) {
            case "BNB":
                target.setBitBnbAddr(hotAddress);
                break;
            case "TRX":
                target.setBitTrxAddr(hotAddress);
                break;
            case "USDT_TRC20":
                target.setBitTrxAddr(hotAddress); // USDT TRC20는 TRX 주소와 동일
                target.setBitTorocusTrc20Addr(hotAddress);
                break;
            case "CNM":
            case "CNM_BSC":
                target.setBitCnmAddr(hotAddress);
                break;
            default:
                throw new IllegalArgumentException("지원하지 않는 코인 타입: " + coin);
        }
    }

    private void setAddressField(UserWallet wallet, String coin, String address) {
        switch (coin) {
            case "BNB":
                wallet.setBitBnbAddr(address);
                break;
            case "TRX":
                wallet.setBitTrxAddr(address);
                break;
            case "USDT_TRC20":
                wallet.setBitTrxAddr(address); // USDT TRC20는 TRX 주소와 동일
                wallet.setBitTorocusTrc20Addr(address);
                break;
            case "CNM":
            case "CNM_BSC":
                wallet.setBitCnmAddr(address);
                break;
            default:
                throw new IllegalArgumentException("지원하지 않는 코인 타입: " + coin);
        }
    }

    private String resolveCurrentAddress(UserWallet wallet, String coin) {
        if (wallet == null) return null;
        switch (coin) {
            case "BNB":
                return wallet.getBitBnbAddr();
            case "TRX":
                return wallet.getBitTrxAddr();
            case "USDT_TRC20":
                return wallet.getBitTorocusTrc20Addr(); // USDT TRC20는 TRX 주소와 동일
            case "CNM":
            case "CNM_BSC":
                return wallet.getBitCnmAddr();
            default:
                return null;
        }
    }

    @Override
    @Transactional
    public int migrateExistingUserAddresses(Integer limit) {
        logger.info("기존 유저 주소 마이그레이션 시작 - limit: {}", limit);
        int migratedCount = 0;
        int processedCount = 0;
        
        try {
            // 모든 유저 지갑 조회
            List<UserWallet> allWallets = userWalletMapper.selectByMap(new java.util.HashMap<>());
            if (allWallets == null || allWallets.isEmpty()) {
                logger.info("마이그레이션할 유저가 없습니다");
                return 0;
            }
            
            int maxProcess = (limit != null && limit > 0) ? limit : allWallets.size();
            int actualLimit = Math.min(maxProcess, allWallets.size());
            
            for (UserWallet wallet : allWallets) {
                if (processedCount >= actualLimit) {
                    break;
                }
                
                Long uid = wallet.getUid();
                if (uid == null || uid <= 0) {
                    continue;
                }
                
                processedCount++;
                
                // DepositAddressMapping에서 해당 유저의 주소 확인
                List<DepositAddressMapping> existingMappings = depositAddressMappingMapper.selectByUser(uid);
                boolean needsMigration = false;
                
                // 4개 코인 중 하나라도 주소가 없으면 마이그레이션 필요
                for (String coin : DEFAULT_COINS) {
                    boolean hasAddress = false;
                    for (DepositAddressMapping mapping : existingMappings) {
                        if (coin.equalsIgnoreCase(mapping.getCoinType())) {
                            hasAddress = true;
                            break;
                        }
                    }
                    if (!hasAddress) {
                        needsMigration = true;
                        break;
                    }
                }
                
                if (needsMigration) {
                    try {
                        boolean success = generateAllAddresses(uid);
                        if (success) {
                            migratedCount++;
                            logger.info("유저 주소 마이그레이션 완료 - uid: {}", uid);
                        } else {
                            logger.warn("유저 주소 마이그레이션 부분 실패 - uid: {}", uid);
                        }
                    } catch (Exception e) {
                        logger.error("유저 주소 마이그레이션 실패 - uid: {}", uid, e);
                    }
                }
            }
            
            logger.info("기존 유저 주소 마이그레이션 완료 - 처리: {}, 마이그레이션: {}", processedCount, migratedCount);
            return migratedCount;
            
        } catch (Exception e) {
            logger.error("기존 유저 주소 마이그레이션 중 오류 발생", e);
            throw new RuntimeException("마이그레이션 실패: " + e.getMessage(), e);
        }
    }
}

