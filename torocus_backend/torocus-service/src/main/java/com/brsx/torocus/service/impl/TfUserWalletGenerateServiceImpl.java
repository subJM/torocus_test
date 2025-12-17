package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.util.AES;
import com.brsx.torocus.mapper.TfUserWalletGenerateMapper;
import com.brsx.torocus.model.TfUserWalletGenerate;
import com.brsx.torocus.service.TfUserWalletGenerateService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class TfUserWalletGenerateServiceImpl implements TfUserWalletGenerateService {
    @Resource
    TfUserWalletGenerateMapper generateMapper;
    @Override
    public int addWallet(String bitName, String address, String privateKey, String publicKey, String password, String name) {
        try {
            TfUserWalletGenerate tfWalletLog = new TfUserWalletGenerate();
            tfWalletLog.setBitName(bitName);
            tfWalletLog.setAddress(address);
            tfWalletLog.setPrivateKey(AES.encrypt(privateKey));
            tfWalletLog.setPublicKey(publicKey);
            tfWalletLog.setPassword(password);
            tfWalletLog.setName(name);
            tfWalletLog.setVaild(0);
            return generateMapper.create(tfWalletLog);
        }catch (Exception e){
            e.printStackTrace();
        }

        return 0;
    }
}
