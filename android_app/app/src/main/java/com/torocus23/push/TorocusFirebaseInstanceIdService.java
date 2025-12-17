package com.torocus23.push;

import android.util.Log;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.util.ShareUtils;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class TorocusFirebaseInstanceIdService extends FirebaseMessagingService {
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d("FCM", "new token: " + token);
        ShareUtils.putString(getApplicationContext(), "fcm_token", token);
        tryUploadToken(token);
    }

    private void tryUploadToken(String token) {
        try {
            RetrofitManager.getApiService()
                    .uploadDeviceToken(token, "android")
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(new BaseObserver<Object>(getApplicationContext()) {
                        @Override
                        public void onSuccess(BaseInfo<Object> baseInfo) {
                            Log.d("FCM", "token uploaded: " + baseInfo.getCode());
                        }

                        @Override
                        public void onFailure(int code, String errorMsg) {
                            Log.e("FCM", "token upload failed: " + code + ", " + errorMsg);
                        }
                    });
        } catch (Exception e) {
            Log.e("FCM", "token upload error", e);
        }
    }
}


