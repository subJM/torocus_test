package com.torocus23.network;

import android.content.Context;

import com.torocus23.R;
import com.torocus23.model.BaseInfo;
import com.torocus23.util.NetWorkUtils;
import com.torocus23.util.ToastUtils;
import org.json.JSONException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.text.ParseException;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.MalformedJsonException;
import java.io.EOFException;
import android.util.Log;

/**
 * 数据返回统一处理
 * @param <T>
 */
public abstract class BaseObserver<T> implements Observer<BaseInfo<T>> {
    private Context mContext;
    private Disposable d;
    private static final String TAG = "BaseObserver";

    public BaseObserver(Context mContext) {
        this.mContext = mContext;
    }

    @Override
    public void onNext(BaseInfo<T> baseInfo) {
        // 로깅 추가 - 응답 코드와 메시지 확인
        Log.d(TAG, "API Response - Code: " + baseInfo.getCode() + ", Msg: " + baseInfo.getMsg());
        
        //一般后台返回200表示成功
        if(baseInfo.getCode() == 200){
            onSuccess(baseInfo);
        }else{
            String msg = baseInfo.getMsg();
            if (msg == null || msg.trim().length() == 0) {
                // 코드별로 적절한 오류 메시지 표시
                if (mContext != null) {
                    if (baseInfo.getCode() == 401) {
                        msg = "세션이 만료되었습니다. 다시 로그인해주세요.";
                    } else if (baseInfo.getCode() == 403) {
                        msg = "접근 권한이 없습니다.";
                    } else if (baseInfo.getCode() == 404) {
                        msg = "요청한 리소스를 찾을 수 없습니다.";
                    } else if (baseInfo.getCode() >= 500) {
                        msg = "서버 오류가 발생했습니다.";
                    } else {
                        msg = "요청 처리 중 오류가 발생했습니다. (Code: " + baseInfo.getCode() + ")";
                    }
                } else {
                    msg = "Error occurred (Code: " + baseInfo.getCode() + ")";
                }
            }
            Log.w(TAG, "API Error - Code: " + baseInfo.getCode() + ", Msg: " + msg);
            onFailure(baseInfo.getCode(), msg);
        }
    }

    @Override
    public void onError(Throwable e) {//服务器错误信息处理
        if (d != null && d.isDisposed()) {
            d.dispose();
        }
        String errorMsg = e.getMessage();
        int code = 500;
        if (e instanceof UnknownHostException) {
            code = 502;
            if(mContext != null){
                errorMsg = mContext.getResources().getString(R.string.failed_to_connect_to_the_server);
            }
        } else if (e instanceof SocketTimeoutException) {
            code = 408;
            if(mContext != null){
                errorMsg = mContext.getResources().getString(R.string.request_network_timeout);
            }
        } else if (e instanceof ParseException || e instanceof JSONException
                || e instanceof JSONException) {
            if(mContext != null){
                errorMsg = mContext.getResources().getString(R.string.data_parsing_error);
            }
        } else if (e instanceof JsonSyntaxException || e instanceof MalformedJsonException || e instanceof EOFException) {
            // 处理Gson解析/空响应异常，避免出现 "End of input at line 1 column 1 path $"
            if (mContext != null) {
                errorMsg = mContext.getResources().getString(R.string.data_parsing_error);
            } else {
                errorMsg = "Data parsing error";
            }
        }
        onFailure(code, errorMsg);
    }

    @Override
    public void onComplete() {

    }

    @Override
    public void onSubscribe(Disposable d) {
        this.d = d;
        if (mContext == null){
            return;
        }
        if (!NetWorkUtils.isNetWorkEnable(mContext)) {
            ToastUtils.showLongToast(mContext,mContext.getResources().getString(R.string.not_connected_to_the_network));
            if (d.isDisposed()) {
                d.dispose();
            }
        }
    }

    public abstract void onSuccess(BaseInfo<T>  baseInfo);

    public abstract void onFailure(int code, String errorMsg);

    /**
     * 取消订阅
     */
    public void cancleRequest(){
        if (d != null && d.isDisposed()) {
            d.dispose();
        }
    }

}
