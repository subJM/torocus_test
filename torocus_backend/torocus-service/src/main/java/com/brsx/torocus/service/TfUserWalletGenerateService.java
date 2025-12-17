package com.brsx.torocus.service;


public interface TfUserWalletGenerateService {

    int addWallet(String bitName, String address, String privateKey, String publicKey, String password, String name);

}
