package com.brsx.torocus.mapper;

import com.brsx.torocus.model.CgUserAssets;
import com.brsx.torocus.model.CgUserWallet;
import com.brsx.torocus.model.TfUserWalletGenerate;

public interface TfUserWalletGenerateMapper {
    int create(TfUserWalletGenerate generate);
    int createWallet(CgUserWallet wallet);
    int createAssets(CgUserAssets assets);
}
