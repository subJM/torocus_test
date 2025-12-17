package com.torocus23.util;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;

import com.torocus23.R;
import com.torocus23.base.Constant;


/**
 * Describe:扫描二维码
 **/
public class StartQrCode {
    public static boolean startQrCode(Context mCotext) {
        // 申请相机权限
        if (ActivityCompat.checkSelfPermission(mCotext, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            // 申请权限
            if (ActivityCompat.shouldShowRequestPermissionRationale((Activity) mCotext, Manifest.permission
                    .CAMERA)) {
                ToastUtils.showShortToast(mCotext,mCotext.getResources().getString(R.string.permission_camera));
            }
            ActivityCompat.requestPermissions((Activity) mCotext, new String[]{Manifest.permission.CAMERA}, Constant.REQ_PERM_CAMERA);
            return false;
        }
        // 申请文件读写权限（部分朋友遇到相册选图需要读写权限的情况，这里一并写一下）
        if (ActivityCompat.checkSelfPermission(mCotext, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            // 申请权限
            if (ActivityCompat.shouldShowRequestPermissionRationale((Activity) mCotext, Manifest.permission
                    .WRITE_EXTERNAL_STORAGE)) {
                ToastUtils.showShortToast(mCotext,mCotext.getResources().getString(R.string.permission_external_storage));
            }
            ActivityCompat.requestPermissions((Activity) mCotext, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, Constant.REQ_PERM_EXTERNAL_STORAGE);
            return false;
        }
        return true;

    }
}
