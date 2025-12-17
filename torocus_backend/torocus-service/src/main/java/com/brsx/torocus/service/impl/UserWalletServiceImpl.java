package com.brsx.torocus.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.dto.ExportWalletBittsLogDto;
import com.brsx.torocus.mapper.DepositAddressMappingMapper;
import com.brsx.torocus.mapper.HotWalletDepositLogMapper;
import com.brsx.torocus.mapper.UserWalletBittsLogMapper;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.DepositAddressMapping;
import com.brsx.torocus.model.HotWalletDepositLog;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletBittsLog;
import com.brsx.torocus.service.IAddressGeneratorService;
import com.brsx.torocus.service.IHotWalletService;
import com.brsx.torocus.service.IUserWalletService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service("userWalletService")
public class UserWalletServiceImpl implements IUserWalletService {

    private static final Logger logger = LoggerFactory.getLogger(UserWalletServiceImpl.class);

    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private UserWalletBittsLogMapper userWalletBittsLogMapper;

    @Resource
    private UserWalletLogMapper userWalletLogMapper;

    @Resource
    private HotWalletDepositLogMapper hotWalletDepositLogMapper;

    @Resource
    private DepositAddressMappingMapper depositAddressMappingMapper;
    
    @Autowired(required = false)
    private IAddressGeneratorService addressGeneratorService;

    @Autowired(required = false)
    private IHotWalletService hotWalletService;

    @Override
    public UserWallet getById(String id) {
        return userWalletMapper.selectById(id);
    }

    @Override
    public int delete(String id) {
        return 0;
    }

    @Override
    public List<UserWallet> getByMap(Map<String, Object> map) {
        return userWalletMapper.selectByMap(map);
    }

    @Override
    public List<UserWallet> getByMapTask(Map<String, Object> map) {
        return userWalletMapper.selectByMapTask(map);
    }

    @Override
    public List<UserWalletBittsLog> selectWalletBittsLogByMap(Map<String, Object> map) {
        return userWalletBittsLogMapper.selectByMap(map);
    }

    @Override
    public List<ExportWalletBittsLogDto> selectExportWalletBittsLog(Map<String, Object> map) {
        return Collections.emptyList();
    }

    @Override
    public int create(UserWallet userWallet) {
        return userWalletMapper.create(userWallet);
    }

    @Override
    public int update(UserWallet userWallet) {
        return userWalletMapper.update(userWallet);
    }

    @Override
    public UserWallet getUserWalletByUid(Long senderId) {
        return userWalletMapper.selectUserWalletByUid(senderId);
    }

    @Override
    public Object initWalletByUid(Long uid) {
        // 지갑 생성 또는 확인
        UserWallet wallet = userWalletMapper.selectUserWalletByUid(uid);
        if (wallet == null) {
            UserWallet nw = new UserWallet();
            nw.setUid(uid);
            userWalletMapper.create(nw);
        }
        
        // 주소 생성 서비스가 있으면 모든 코인 주소 자동 생성
        if (addressGeneratorService != null) {
            try {
                addressGeneratorService.generateAllAddresses(uid);
                logger.info("지갑 주소 자동 생성 완료 - uid: {}", uid);
            } catch (Exception e) {
                logger.error("지갑 주소 자동 생성 실패 - uid: {}", uid, e);
                // 주소 생성 실패해도 지갑은 생성되었으므로 계속 진행
            }
        }
        
        return true;
    }

    @Override
    public Object info(Long uid) {
        if (uid == null) {
            return null;
        }
        try {
            // Ensure wallet exists for the user, then return latest snapshot
            UserWallet wallet = userWalletMapper.selectUserWalletByUid(uid);
            if (wallet == null) {
                // lazily initialize an empty wallet record for first login users
                UserWallet newWallet = new UserWallet();
                newWallet.setUid(uid);
                userWalletMapper.create(newWallet);
                wallet = userWalletMapper.selectUserWalletByUid(uid);
            }
            
            // Android가 기대하는 중첩 구조로 변환
            Map<String, Object> response = new HashMap<>();
            
            // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
            
            // USDT (TRC20)
            String usdtTrc20Addr = getCentralizedAddress(uid, "USDT_TRC20", wallet.getBitTrxAddr());
            Map<String, String> usdt = new HashMap<>();
            BigDecimal usdtTrc20Balance = wallet.getBitTorocusTrc20() != null ? wallet.getBitTorocusTrc20() : BigDecimal.ZERO;
            usdt.put("amount", usdtTrc20Balance.toPlainString());
            usdt.put("addr", usdtTrc20Addr != null ? usdtTrc20Addr : "");
            usdt.put("name", "USDT_TRC20");
            usdt.put("mayeqlrmb", usdtTrc20Balance.toPlainString());
            response.put("usdt", usdt);
            
            // TRX
            String trxAddr = getCentralizedAddress(uid, "TRX", wallet.getBitTrxAddr());
            Map<String, String> trx = new HashMap<>();
            trx.put("amount", wallet.getBitTrx() != null ? wallet.getBitTrx().toPlainString() : "0.000000");
            trx.put("addr", trxAddr != null ? trxAddr : "");
            trx.put("name", "TRX");
            trx.put("mayeqlrmb", wallet.getBitTrx() != null ? wallet.getBitTrx().toPlainString() : "0.000000");
            response.put("trx", trx);
            
            // BNB
            String bnbAddr = getCentralizedAddress(uid, "BNB", wallet.getBitBnbAddr());
            Map<String, String> bnb = new HashMap<>();
            bnb.put("amount", wallet.getBitBnb() != null ? wallet.getBitBnb().toPlainString() : "0.000000");
            bnb.put("addr", bnbAddr != null ? bnbAddr : "");
            bnb.put("name", "BNB");
            bnb.put("mayeqlrmb", wallet.getBitBnb() != null ? wallet.getBitBnb().toPlainString() : "0.000000");
            response.put("bnb", bnb);
            
            // CNM (BSC BEP-20)
            String cnmAddr = getCentralizedAddress(uid, "CNM", wallet.getBitCnmAddr());
            Map<String, String> cnm = new HashMap<>();
            cnm.put("amount", wallet.getBitCnm() != null ? wallet.getBitCnm().toPlainString() : "0.000000");
            cnm.put("addr", cnmAddr != null ? cnmAddr : "");
            cnm.put("name", "CNM");
            cnm.put("mayeqlrmb", wallet.getBitCnm() != null ? wallet.getBitCnm().toPlainString() : "0.000000");
            response.put("cnm", cnm);
            
            // Total 계산 (4개 코인 합계만)
            BigDecimal total = BigDecimal.ZERO;
            if (wallet.getBitTorocusTrc20() != null) total = total.add(wallet.getBitTorocusTrc20());
            if (wallet.getBitTrx() != null) total = total.add(wallet.getBitTrx());
            if (wallet.getBitBnb() != null) total = total.add(wallet.getBitBnb());
            if (wallet.getBitCnm() != null) total = total.add(wallet.getBitCnm());
            response.put("total", total.toPlainString());
            
            return response;
        } catch (Exception e) {
            e.printStackTrace();
            // Return empty structure on error (4개 코인만)
            Map<String, Object> emptyResponse = new HashMap<>();
            emptyResponse.put("total", "0.000000");
            emptyResponse.put("usdt", createEmptyCoin("USDT_TRC20"));
            emptyResponse.put("trx", createEmptyCoin("TRX"));
            emptyResponse.put("bnb", createEmptyCoin("BNB"));
            emptyResponse.put("cnm", createEmptyCoin("CNM"));
            return emptyResponse;
        }
    }
    
    private Map<String, String> createEmptyCoin(String name) {
        Map<String, String> coin = new HashMap<>();
        coin.put("amount", "0.000000");
        coin.put("addr", "");
        coin.put("name", name);
        coin.put("mayeqlrmb", "0.000000");
        return coin;
    }

    /**
     * 사용자별 개별 주소를 우선적으로 반환
     * 1. DepositAddressMapping에서 사용자별 주소 확인
     * 2. 없으면 주소 생성 시도
     * 3. 최종적으로 Hot Wallet 주소를 fallback으로 사용
     */
    private String getCentralizedAddress(Long uid, String coinType, String fallbackAddress) {
        // 1. DepositAddressMapping에서 사용자별 주소 확인
        List<DepositAddressMapping> mappings = depositAddressMappingMapper.selectByUser(uid);
        for (DepositAddressMapping mapping : mappings) {
            if (coinType.equalsIgnoreCase(mapping.getCoinType()) 
                && StringUtils.isNotBlank(mapping.getExternalAddress())) {
                return mapping.getExternalAddress();
            }
        }
        
        // 2. 주소 생성 서비스가 있으면 주소 생성 시도
        if (addressGeneratorService != null) {
            try {
                String generatedAddress = addressGeneratorService.getOrGenerateAddress(uid, coinType);
                if (StringUtils.isNotBlank(generatedAddress)) {
                    return generatedAddress;
                }
            } catch (Exception e) {
                logger.warn("주소 생성 실패 - uid: {}, coin: {}, error: {}", uid, coinType, e.getMessage());
            }
        }
        
        // 3. Hot Wallet 주소를 fallback으로 사용
        if (hotWalletService != null) {
            String hotWalletAddress = hotWalletService.getHotWalletAddress(coinType);
            if (StringUtils.isNotBlank(hotWalletAddress)) {
                return hotWalletAddress;
            }
        }
        
        return fallbackAddress;
    }

    private void processHotWalletDeposit(String coinType, String hash, String from, String to,
                                         BigDecimal amount, BigInteger blockNumber) {
        if (StringUtils.isBlank(hash) || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        String normalizedHash = hash.trim().toLowerCase(Locale.ROOT);
        String fromAddress = normalizeAddress(coinType, from);
        String toAddress = normalizeAddress(coinType, to);

        HotWalletDepositLog existingLog = hotWalletDepositLogMapper.selectByCoinAndHash(coinType, normalizedHash);
        if (existingLog != null && "credited".equalsIgnoreCase(existingLog.getStatus())) {
            logger.info("이미 처리된 입금 - hash: {}, coin: {}", normalizedHash, coinType);
            return;
        }

        HotWalletDepositLog logEntry = existingLog != null ? existingLog : new HotWalletDepositLog();
        if (existingLog == null) {
            logEntry.setCoinType(coinType);
            logEntry.setTxHash(normalizedHash);
            logEntry.setCreated(new Date());
            logEntry.setStatus("pending");
        }
        logEntry.setFromAddress(fromAddress);
        logEntry.setToAddress(toAddress);
        logEntry.setAmount(amount);
        logEntry.setBlockNumber(blockNumber == null ? null : blockNumber.longValue());
        logEntry.setUpdated(new Date());

        if (existingLog == null) {
            hotWalletDepositLogMapper.insert(logEntry);
        } else {
            hotWalletDepositLogMapper.update(logEntry);
        }

        if (StringUtils.isBlank(fromAddress)) {
            logger.warn("입금 주소가 비어 있습니다 - hash: {}", normalizedHash);
            return;
        }

        DepositAddressMapping mapping = depositAddressMappingMapper.selectByCoinAndAddress(coinType, fromAddress);
        if (mapping == null) {
            logger.warn("입금 주소 매핑을 찾을 수 없습니다 - coin: {}, from: {}, hash: {}", coinType, fromAddress, normalizedHash);
            return;
        }

        creditUserFromDeposit(mapping, logEntry);
    }

    private void creditUserFromDeposit(DepositAddressMapping mapping, HotWalletDepositLog logEntry) {
        Long userId = mapping.getUserId();
        if (userId == null || userId <= 0) {
            logger.warn("매핑된 사용자 ID가 유효하지 않습니다 - mappingId: {}", mapping.getId());
            return;
        }

        UserWallet wallet = userWalletMapper.selectUserWalletByUid(userId);
        if (wallet == null) {
            wallet = new UserWallet();
            wallet.setUid(userId);
            userWalletMapper.create(wallet);
            wallet = userWalletMapper.selectUserWalletByUid(userId);
        }

        UserWallet updateWallet = new UserWallet();
        updateWallet.setId(wallet.getId());
        updateWallet.setUid(wallet.getUid());
        updateWallet.setVersion(wallet.getVersion());
        updateWallet.setModified(new Date());

        boolean applied = applyAssetCredit(wallet, updateWallet,
                StringUtils.defaultIfBlank(mapping.getAssetCode(), mapping.getCoinType()),
                logEntry.getAmount());

        if (!applied) {
            logger.warn("지원하지 않는 자산 코드 - assetCode: {}", mapping.getAssetCode());
            return;
        }

        int updated = userWalletMapper.update(updateWallet);
        if (updated <= 0) {
            logger.error("사용자 지갑 업데이트 실패 - uid: {}", userId);
            return;
        }

        insertDepositLog(userId, mapping.getAssetCode(), logEntry);

        HotWalletDepositLog update = new HotWalletDepositLog();
        update.setId(logEntry.getId());
        update.setUserId(userId);
        update.setStatus("credited");
        update.setUpdated(new Date());
        hotWalletDepositLogMapper.update(update);
    }

    private boolean applyAssetCredit(UserWallet wallet, UserWallet updateWallet, String assetCode, BigDecimal amount) {
        if (StringUtils.isBlank(assetCode)) {
            return false;
        }
        String code = assetCode.toUpperCase(Locale.ROOT);
        BigDecimal current;
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        // 상수와 문자열 리터럴 모두 처리 (if-else 사용)
        if (code.equals(BitCoinConstant.BIT_TOROCUS_TRC20) || code.equals("TOROCUS_TRON") || code.equals("USDT_TRC20")) {
            current = wallet.getBitTorocusTrc20() == null ? BigDecimal.ZERO : wallet.getBitTorocusTrc20();
            BigDecimal newTrc20 = current.add(amount);
            wallet.setBitTorocusTrc20(newTrc20);
            updateWallet.setBitTorocusTrc20(newTrc20);
            return true;
        } else if (code.equals(BitCoinConstant.BIT_BSC) || code.equals("BNB")) {
            current = wallet.getBitBnb() == null ? BigDecimal.ZERO : wallet.getBitBnb();
            BigDecimal newBnb = current.add(amount);
            wallet.setBitBnb(newBnb);
            updateWallet.setBitBnb(newBnb);
            return true;
        } else if (code.equals(BitCoinConstant.BIT_TRX) || code.equals("TRX")) {
            current = wallet.getBitTrx() == null ? BigDecimal.ZERO : wallet.getBitTrx();
            BigDecimal newTrx = current.add(amount);
            wallet.setBitTrx(newTrx);
            updateWallet.setBitTrx(newTrx);
            return true;
        } else if (code.equals(BitCoinConstant.BIT_CNM) || code.equals("CNM") || code.equals("CNM_BSC")) {
            current = wallet.getBitCnm() == null ? BigDecimal.ZERO : wallet.getBitCnm();
            BigDecimal newCnm = current.add(amount);
            wallet.setBitCnm(newCnm);
            updateWallet.setBitCnm(newCnm);
            return true;
        }
        return false;
    }

    private void insertDepositLog(Long userId, String assetCode, HotWalletDepositLog logEntry) {
        UserWalletBittsLog record = new UserWalletBittsLog();
        record.setToUid(userId);
        record.setBitName(StringUtils.defaultIfBlank(assetCode, logEntry.getCoinType()));
        record.setBitAmount(logEntry.getAmount());
        record.setFromAddr(logEntry.getFromAddress());
        record.setToAddr(logEntry.getToAddress());
        record.setHash(logEntry.getTxHash());
        record.setStatus(BitCoinConstant.STATUS_SUCCESS);
        record.setInoutType(BitCoinConstant.OP_IN);
        record.setRemark("Hot Wallet Deposit");
        record.setCreated(new Date());
        userWalletBittsLogMapper.create(record);
    }

    private String normalizeAddress(String coinType, String address) {
        if (address == null) {
            return null;
        }
        String trimmed = address.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (coinType != null && coinType.toUpperCase(Locale.ROOT).contains("TRC")) {
            return trimmed.toUpperCase(Locale.ROOT);
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    @Override
    public Object bitTransfer(JSONObject param) { return null; }

    @Override
    public Object bitNoticeNew(String msg) { return null; }

    @Override
    public Object autoguiji(String bitName) { return null; }

    @Override
    public Object bitLog(JSONObject param) {
        try {
            int pageNo = param.getIntValue("pageNo");
            int pageSize = param.getIntValue("pageSize");
            String bitName = param.getString("bitName");
            Long uid = param.getLong("uid");
            
            Map<String, Object> map = new HashMap<>();
            map.put("uid", uid);
            if (StringUtils.isNotBlank(bitName)) {
                map.put("bitName", bitName);
            }
            
            // UserWalletBittsLog 테이블에서 데이터 조회
            List<UserWalletBittsLog> logList = userWalletBittsLogMapper.selectByMap(map);
            
            // 페이징 처리
            int total = logList.size();
            int start = (pageNo - 1) * pageSize;
            int end = Math.min(start + pageSize, total);
            
            List<UserWalletBittsLog> pagedList = new ArrayList<>();
            if (start < total) {
                pagedList = logList.subList(start, end);
            }
            
            JSONObject result = new JSONObject();
            result.put("total", total);
            result.put("list", pagedList);
            
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<com.brsx.torocus.model.ComputeInfo> compute() { return Collections.emptyList(); }

    @Override
    public int changeTorocusToGameAmount(Long userId, BigDecimal amountDecimal) { return 0; }

    @Override
    public int changeGameAmountToTorocus(Long userId, BigDecimal amountDecimal) { return 0; }

    @Override
    public Object swapWalletAmountByType(Long userId, BigDecimal amount, int type) { return null; }

    @Override
    public Object startWithdrawCash(Long sysUserId, Long appUserId, String amount) { return null; }

    @Override
    public Map<String, Object> getWalletSum() { return userWalletMapper.selectWalletSum(); }

    @Override
    public List<com.brsx.torocus.model.UserWalletNts> selectUserWaltforIdfw(String date) { return Collections.emptyList(); }

    @Override
    public void updatefiltrcusdtAddr(com.brsx.torocus.model.UserWalletNts userWallet) { }

    @Override
    public com.brsx.torocus.model.UserWalletNts selectByAddr(com.brsx.torocus.model.UserWalletNts userWallet) { return null; }

    @Override
    public void updateusdtrc20price(com.brsx.torocus.model.UserWalletNts userWallet) { }

    @Override
    @Transactional
    public void updateBscWallet(String hash, String from, String to, BigDecimal amount, BigInteger blockNumber) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        processHotWalletDeposit(BitCoinConstant.BIT_TOROCUS_BSC20, hash, from, to, amount, blockNumber);
    }

    @Override
    @Transactional
    public void updateTrcWallet(String hash, String from, String to, BigDecimal amount, BigInteger blockNumber) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        BigDecimal scaledAmount = amount.divide(BigDecimal.TEN.pow(18), 6, RoundingMode.HALF_UP);
        processHotWalletDeposit(BitCoinConstant.BIT_TOROCUS_TRC20, hash, from, to, scaledAmount, blockNumber);
    }

    @Override
    public BigInteger bscBlockNumber() { return BigInteger.ZERO; }
}


