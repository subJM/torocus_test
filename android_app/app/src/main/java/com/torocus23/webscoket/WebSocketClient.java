package com.torocus23.webscoket;

import android.app.ActivityManager;
import android.app.ActivityManager.RunningTaskInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Vibrator;
import android.text.TextUtils;
import android.util.Log;
import com.google.gson.Gson;
import com.torocus23.event.ContactEvent;
import com.torocus23.event.MsgFragmentEvent;
import com.torocus23.im.model.PushMessage;
import com.torocus23.im.model.SendMessage;
import com.torocus23.im.utils.ChatRecordUtils;
import com.torocus23.network.BaseUrl;
import com.torocus23.util.GsonUtils;
import com.torocus23.util.ShareUtils;

import org.greenrobot.eventbus.EventBus;

import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Response;
import okio.ByteString;

/**
 * Describe:长连接的初始化和数据处理
 **/
public class WebSocketClient {
    private static WebSocketClient webSocketClient;
    private static Context mContext;
    private WsManager wsBaseManager;
    private static Vibrator vibrator;
    private static Uri notification;
    private Ringtone r;
    private static ChatRecordUtils chatRecordUtils;

    private Handler mHandler = new Handler();


    private Runnable webSocketRunnable = new Runnable() {
        @Override
        public void run() {
            mHandler.postDelayed(this, 6000);
            SendMessage message = new SendMessage();
            message.setType("PONG");
            wsBaseManager.sendMessage(new Gson().toJson(message));
        }
    };

    /**
     * 获取全局的WebSocketClient类
     * @return webSocketClient
     */
    public static WebSocketClient getInstance(Context context) {
        if(vibrator == null){
            vibrator = (Vibrator)context.getSystemService(context.VIBRATOR_SERVICE);
        }
        if(notification == null){
            notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        }
        mContext = context;
        synchronized (WebSocketClient.class) {
            if (webSocketClient == null) {
                webSocketClient = new WebSocketClient();
                chatRecordUtils = new ChatRecordUtils(mContext);
            }
            return webSocketClient;
        }
    }

    /**
     * 消息声音通知
     */
    public void startAlarm(){
        if (notification == null){
            return;
        }else{
            if(r == null){
                r = RingtoneManager.getRingtone(mContext, notification);
                r.play();
            }else{
                if(!r.isPlaying()){
                    r.play();
                }
            }
        }
    }

    public void shock(){
        if (vibrator == null){
            return;
        }else{
            vibrator.vibrate(600);
        }
    }
    public void start(){
        String sessionId = ShareUtils.getString(mContext,"sessionId","");
        if(TextUtils.isEmpty(sessionId)){
            return;
        }else{
            mHandler.removeCallbacks(webSocketRunnable);
            close();
        }
        wsBaseManager = new WsManager.Builder(mContext)
                .client(new OkHttpClient().newBuilder()
                        .readTimeout(60, TimeUnit.SECONDS)//设置读取超时时间 (개발 환경: 60초, 프로덕션: 300초)
                        .writeTimeout(60, TimeUnit.SECONDS)//设置写的超时时间 (개발 환경: 60초, 프로덕션: 300초)
                        .connectTimeout(30, TimeUnit.SECONDS)//设置连接超时时间 (개발 환경: 30초, 프로덕션: 300초)
                        .pingInterval(30, TimeUnit.SECONDS)//心跳间隔 (개발 환경: 30초, 프로덕션: 300초)
                        .retryOnConnectionFailure(true)
                        .followRedirects(true)
                        .followSslRedirects(true)
                        .connectionPool(new okhttp3.ConnectionPool(10, 5, TimeUnit.MINUTES))
                        .build())
                .needReconnect(true)
                .wsUrl(BaseUrl.webSocketUrl +"appwbsocket?sessionId="
                        + ShareUtils.getString(mContext,"sessionId",""))
                .sessionId(ShareUtils.getString(mContext,"sessionId",""))
                .build();
        wsBaseManager.setWsStatusListener(wsBaseStatusListener);
        wsBaseManager.startConnect();

    }
    WsStatusListener wsBaseStatusListener = new WsStatusListener() {
        @Override
        public void onOpen(Response response) {
            super.onOpen(response);

            //每隔一定的时间，对长连接进行一次心跳检测
            mHandler.post(webSocketRunnable);
        }

        @Override
        public void onMessage(String text) {
            super.onMessage(text);
            //消息处理
            if(TextUtils.isEmpty(text)){
                return;
            }
            if(text.equals("{\"type\":\"PONG\"}")){
//                Log.d("心跳连接检测","连接正常");
            }else{
                System.out.println(text);
                PushMessage msg = GsonUtils.getResultBeanFromJsonString(text, PushMessage.class);
                if("LINK".equals(msg.getType())){
                    Log.e("收到LINK消息",System.currentTimeMillis()+"");
                    if(!isApplicationBroughtToBackground(mContext)){
                        Log.e("回复LINK",System.currentTimeMillis()+"");
//                        msg.setGlobalLanguage(ShareUtils.getString(mContext,"language","ko_KR"));
                        wsBaseManager.sendMessage(text);
                    }

                }else if("add_friend".equals(msg.getData().getMsgType())
                        || "add_success".equals(msg.getData().getMsgType())
                        ||"not_friends".equals(msg.getData().getMsgType())
                        || "notice".equals(msg.getData().getMsgType())
                        || "not_groups".equals(msg.getData().getMsgType())
                        ||"jion_groups".equals(msg.getData().getMsgType())
                        ||"dismiss_group".equals(msg.getData().getMsgType())){
                    if("add_friend".equals(msg.getData().getMsgType())||"not_friends".equals(msg.getData().getMsgType())
                    ||"jion_groups".equals(msg.getData().getMsgType())){
                        EventBus.getDefault().post(new MsgFragmentEvent(1));
                        if("add_friend".equals(msg.getData().getMsgType()) ||"not_friends".equals(msg.getData().getMsgType())){
                            EventBus.getDefault().post(new ContactEvent());
                        }
                    }else if("dismiss_group".equals(msg.getData().getMsgType())){

                    }
                    startAlarm();
                    shock();
                }else if("repeat_login".equals(msg.getData().getMsgType())){
                    WebSocketClient.getInstance(mContext).close();
                    Intent intent = new Intent();
                    intent.setAction("offLine");
                    mContext.sendBroadcast(intent);
                }else{
                    EventBus.getDefault().post(msg);
                    chatRecordUtils.insertPushData(msg);
                    startAlarm();
                    shock();
                }

            }
        }

        @Override
        public void onMessage(ByteString bytes) {
            super.onMessage(bytes);
            //消息处理
            Log.d("消息处理：",bytes.toString());
        }

        @Override
        public void onClosing(int code, String reason) {
            super.onClosing(code, reason);
        }

        @Override
        public void onClosed(int code, String reason) {
            super.onClosed(code, reason);
        }

        @Override
        public void onFailure(Throwable t, Response response) {
            super.onFailure(t, response);
            // 연결 실패 시 자동 재연결 시도
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (wsBaseManager != null) {
                        wsBaseManager.startConnect();
                    }
                }
            }, 5000); // 5초 후 재연결 시도
        }
    };
    /**
     *判断当前应用程序处于前台还是后台
     *
     * @param context
     * @return

     */
    private boolean isApplicationBroughtToBackground(final Context context) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<RunningTaskInfo> tasks = am.getRunningTasks(1);
        if (!tasks.isEmpty()) {
            ComponentName topActivity = tasks.get(0).topActivity;
            if (!topActivity.getPackageName().equals(context.getPackageName())) {
                return true;
            }
        }
        return false;
    }



    /**
     * 向服务器发送消息
     * @param msg
     */
    public void sendMsg(String msg){
        wsBaseManager.sendMessage(msg);
    }

    /**
     * 停止连接
     */
    public void close(){
        if(wsBaseManager != null){
            wsBaseManager.stopConnect();
        }
        if(mHandler != null){
            mHandler.removeCallbacks(webSocketRunnable);
        }

    }
    public interface IBackData {
        void connect();
    }
    //声明自定义的接口
    private IBackData iBackData;

    //定义方法并传给外面的使用者
    public void setIBackData(IBackData iBackData) {
        this.iBackData = iBackData;
    }

}
