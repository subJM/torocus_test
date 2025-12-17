package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.config.HotWalletConfig;
import com.brsx.torocus.common.util.AES;
import com.brsx.torocus.mapper.HotWalletMapper;
import com.brsx.torocus.model.HotWallet;
import com.brsx.torocus.service.IHotWalletService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class HotWalletServiceImpl implements IHotWalletService {

    private static final Logger logger = LoggerFactory.getLogger(HotWalletServiceImpl.class);

    @Resource
    private HotWalletMapper hotWalletMapper;

    private final Map<String, HotWallet> cache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        refreshCache();
    }

    @Override
    public HotWallet getByCoinType(String coinType) {
        String key = normalize(coinType);
        if (key == null) {
            return null;
        }
        HotWallet wallet = cache.get(key);
        if (wallet != null) {
            return wallet;
        }
        wallet = hotWalletMapper.selectByCoinType(key);
        if (wallet != null) {
            cache.put(key, wallet);
        }
        return wallet;
    }

    @Override
    public HotWallet ensureHotWallet(String coinType) {
        String key = normalize(coinType);
        if (key == null) {
            return null;
        }
        HotWallet wallet = getByCoinType(key);
        if (wallet != null) {
            return wallet;
        }
        wallet = createFromEnv(key);
        if (wallet != null) {
            cache.put(key, wallet);
        }
        return wallet;
    }

    @Override
    public String getHotWalletAddress(String coinType) {
        HotWallet wallet = ensureHotWallet(coinType);
        return wallet != null ? wallet.getAddress() : null;
    }

    @Override
    public String getHotWalletPrivateKey(String coinType) {
        HotWallet wallet = ensureHotWallet(coinType);
        if (wallet == null || StringUtils.isBlank(wallet.getPrivateKeyEncrypted())) {
            return null;
        }
        try {
            return AES.decrypt(wallet.getPrivateKeyEncrypted());
        } catch (Exception e) {
            logger.error("Hot Wallet 프라이빗 키 복호화 실패 - coinType: {}", coinType, e);
            return null;
        }
    }

    @Override
    public List<HotWallet> listAll() {
        return hotWalletMapper.selectAll();
    }

    @Override
    public void refreshCache() {
        cache.clear();
        List<HotWallet> wallets = hotWalletMapper.selectAll();
        for (HotWallet wallet : wallets) {
            if (wallet != null && wallet.getCoinType() != null) {
                cache.put(wallet.getCoinType().toUpperCase(Locale.ROOT), wallet);
            }
        }
    }

    @Override
    public void updateBalance(String coinType, BigDecimal balance) {
        HotWallet wallet = ensureHotWallet(coinType);
        if (wallet == null) {
            logger.warn("Hot Wallet을 찾을 수 없어 잔액을 업데이트할 수 없습니다 - coinType: {}", coinType);
            return;
        }
        HotWallet update = new HotWallet();
        update.setId(wallet.getId());
        update.setBalance(balance);
        update.setModified(new Date());
        hotWalletMapper.update(update);
        wallet.setBalance(balance);
        cache.put(wallet.getCoinType().toUpperCase(Locale.ROOT), wallet);
        logger.info("Hot Wallet 잔액 업데이트 - coin: {}, balance: {}", wallet.getCoinType(), balance);
    }

    private HotWallet createFromEnv(String coinType) {
        HotWalletConfig.HotWalletEnv env = HotWalletConfig.loadFromEnv(coinType);
        if (env == null) {
            logger.warn("환경 변수에서 Hot Wallet 정보를 찾을 수 없습니다 - coinType: {}", coinType);
            return null;
        }
        HotWallet wallet = new HotWallet();
        wallet.setCoinType(env.getCoinType());
        wallet.setAddress(env.getAddress());
        wallet.setPublicKey(env.getPublicKey());
        wallet.setStatus(1);
        wallet.setBalance(null);
        wallet.setMemo("Initialized from environment variables");
        wallet.setCreated(new Date());
        wallet.setModified(new Date());

        String encryptedKey = env.getPrivateKeyEncrypted();
        if (StringUtils.isBlank(encryptedKey) && StringUtils.isNotBlank(env.getPrivateKeyPlain())) {
            try {
                encryptedKey = AES.encrypt(env.getPrivateKeyPlain());
            } catch (Exception e) {
                logger.error("Hot Wallet 프라이빗 키 암호화 실패 - coinType: {}", coinType, e);
                throw new RuntimeException("Hot Wallet 프라이빗 키 암호화 실패", e);
            }
        }
        wallet.setPrivateKeyEncrypted(encryptedKey);

        hotWalletMapper.insert(wallet);
        logger.info("환경 변수 기반 Hot Wallet 자동 생성 - coinType: {}, address: {}", coinType, wallet.getAddress());
        return wallet;
    }

    private String normalize(String coinType) {
        if (coinType == null || coinType.trim().isEmpty()) {
            return null;
        }
        return coinType.trim().toUpperCase(Locale.ROOT);
    }
}

