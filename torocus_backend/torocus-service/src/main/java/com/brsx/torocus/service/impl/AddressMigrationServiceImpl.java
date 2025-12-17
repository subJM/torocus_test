package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.DepositAddressMappingMapper;
import com.brsx.torocus.model.DepositAddressMapping;
import com.brsx.torocus.service.IAddressGeneratorService;
import com.brsx.torocus.service.IAddressMigrationService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 주소 마이그레이션 서비스 구현
 * 가짜 주소를 감지하고 실제 메인넷 주소로 교체
 */
@Service
public class AddressMigrationServiceImpl implements IAddressMigrationService {

    private static final Logger logger = LoggerFactory.getLogger(AddressMigrationServiceImpl.class);

    // 가짜 주소 패턴 감지를 위한 정규식 (AddressGeneratorServiceImpl과 동일)
    private static final Pattern FAKE_ADDRESS_PATTERN = Pattern.compile(".*(USDT|TRX|BNB|CNM|\\d{10,}).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern REPEATED_ZEROS_PATTERN = Pattern.compile("^[T0x][0]+.*");

    @Resource
    private DepositAddressMappingMapper depositAddressMappingMapper;

    @Resource
    private IAddressGeneratorService addressGeneratorService;

    @Override
    @Transactional
    public MigrationResult migrateFakeAddressesToReal(Integer limit) {
        logger.info("가짜 주소 마이그레이션 시작 - limit: {}", limit);
        
        int totalProcessed = 0;
        int fakeAddressesFound = 0;
        int addressesRegenerated = 0;
        int failures = 0;

        try {
            // 모든 deposit_address_mapping 레코드 조회
            List<DepositAddressMapping> allMappings = depositAddressMappingMapper.selectAll();
            
            if (allMappings == null || allMappings.isEmpty()) {
                logger.info("마이그레이션할 주소가 없습니다");
                return new MigrationResult(0, 0, 0, 0);
            }
            
            int maxProcess = (limit != null && limit > 0) ? limit : allMappings.size();
            int actualLimit = Math.min(maxProcess, allMappings.size());
            
            logger.info("총 {}개의 주소 중 {}개 처리 시작", allMappings.size(), actualLimit);
            
            for (int i = 0; i < actualLimit; i++) {
                DepositAddressMapping mapping = allMappings.get(i);
                totalProcessed++;
                
                try {
                    String address = mapping.getExternalAddress();
                    String coinType = mapping.getCoinType();
                    Long userId = mapping.getUserId();
                    
                    if (StringUtils.isBlank(address) || StringUtils.isBlank(coinType) || userId == null) {
                        logger.warn("유효하지 않은 매핑 레코드 건너뜀 - id: {}, userId: {}, coin: {}", 
                            mapping.getId(), userId, coinType);
                        continue;
                    }
                    
                    // 가짜 주소인지 검증
                    if (isFakeAddress(address, coinType)) {
                        fakeAddressesFound++;
                        logger.info("가짜 주소 감지 - id: {}, userId: {}, coin: {}, address: {}", 
                            mapping.getId(), userId, coinType, address);
                        
                        // 가짜 주소 삭제
                        depositAddressMappingMapper.deleteById(mapping.getId());
                        logger.info("가짜 주소 삭제 완료 - id: {}, userId: {}, coin: {}", 
                            mapping.getId(), userId, coinType);
                        
                        // 실제 주소 재생성
                        try {
                            String newAddress = addressGeneratorService.generateAndSaveAddress(userId, coinType);
                            addressesRegenerated++;
                            logger.info("실제 주소 재생성 완료 - userId: {}, coin: {}, new address: {}", 
                                userId, coinType, newAddress);
                        } catch (Exception e) {
                            failures++;
                            logger.error("주소 재생성 실패 - userId: {}, coin: {}, error: {}", 
                                userId, coinType, e.getMessage(), e);
                        }
                    }
                } catch (Exception e) {
                    failures++;
                    logger.error("주소 마이그레이션 처리 중 오류 - mapping id: {}, error: {}", 
                        mapping.getId(), e.getMessage(), e);
                }
            }
            
            logger.info("가짜 주소 마이그레이션 완료 - 처리: {}, 가짜 주소: {}, 재생성: {}, 실패: {}", 
                totalProcessed, fakeAddressesFound, addressesRegenerated, failures);
            
            return new MigrationResult(totalProcessed, fakeAddressesFound, addressesRegenerated, failures);
            
        } catch (Exception e) {
            logger.error("가짜 주소 마이그레이션 중 오류 발생", e);
            throw new RuntimeException("마이그레이션 실패: " + e.getMessage(), e);
        }
    }

    /**
     * 주소가 가짜 주소인지 검증 (AddressGeneratorServiceImpl의 로직 재사용)
     */
    private boolean isFakeAddress(String address, String coinType) {
        if (StringUtils.isBlank(address)) {
            return true;
        }

        String coin = coinType.trim().toUpperCase(Locale.ROOT);

        // 가짜 주소 패턴 감지
        if (FAKE_ADDRESS_PATTERN.matcher(address).matches()) {
            if (address.toUpperCase().contains("USDT") || 
                address.toUpperCase().contains("TRX") || 
                address.toUpperCase().contains("BNB") || 
                address.toUpperCase().contains("CNM")) {
                return true;
            }
        }

        // 반복된 0 패턴 감지
        if (REPEATED_ZEROS_PATTERN.matcher(address).matches()) {
            return true;
        }

        // 형식 검증
        try {
            switch (coin) {
                case "TRX":
                case "USDT_TRC20":
                    if (!address.startsWith("T") || address.length() != 34) {
                        return true;
                    }
                    // Base58 디코딩 시도
                    try {
                        com.brsx.torocus.common.util.TronUtils.toHexAddress(address);
                        return false; // 디코딩 성공하면 유효한 주소
                    } catch (Exception e) {
                        return true; // 디코딩 실패하면 가짜 주소
                    }

                case "BNB":
                case "CNM":
                    if (!address.startsWith("0x") || address.length() != 42) {
                        return true;
                    }
                    String hexPart = address.substring(2);
                    return !hexPart.matches("^[0-9a-fA-F]+$");

                default:
                    return true;
            }
        } catch (Exception e) {
            return true;
        }
    }
}

