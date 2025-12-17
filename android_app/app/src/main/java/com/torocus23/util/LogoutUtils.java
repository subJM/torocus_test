package com.torocus23.util;

import android.content.Context;
import android.content.Intent;
import com.torocus23.activitys.LoginActivity;
import com.torocus23.event.FinishMainEvent;
import com.torocus23.im.GlobalVariable;


import org.greenrobot.eventbus.EventBus;


/**
 * 退出登录
 */
public class LogoutUtils {
    public static void logout(Context mContext){
        if(mContext != null){
//            JPushInterface.deleteAlias(mContext,1001);
            GlobalVariable.unReadMsg = 0;
            ShareUtils.putString(mContext,"sessionId",null);
            ShareUtils.putString(mContext,"userId",null);
            ShareUtils.putString(mContext,"nickname",null);
            ShareUtils.putString(mContext,"headimgurl",null);
            mContext.startActivity(new Intent(mContext, LoginActivity.class));
            EventBus.getDefault().post(new FinishMainEvent());
        }else{
            GlobalVariable.unReadMsg = 0;
            ShareUtils.putString(mContext,"sessionId",null);
            ShareUtils.putString(mContext,"userId",null);
            ShareUtils.putString(mContext,"nickname",null);
            ShareUtils.putString(mContext,"headimgurl",null);
        }
    }
}
