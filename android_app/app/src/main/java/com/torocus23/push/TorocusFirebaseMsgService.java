package com.torocus23.push;

import android.app.ActivityManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.torocus23.R;
import com.torocus23.activitys.MainActivity;
import com.torocus23.im.Constants;
import com.torocus23.im.activitys.ConversationActivity;
import com.torocus23.im.model.PushMessage;
import com.google.gson.Gson;
import com.torocus23.util.GsonUtils;

import java.util.List;
import java.util.Map;

public class TorocusFirebaseMsgService extends FirebaseMessagingService {
    private static final String TAG = "FCM";
    private static final String CHANNEL_ID = "torocus_chat_channel";
    private static final String CHANNEL_NAME = "Torocus Chat Notifications";
    private static final int NOTIFICATION_ID_BASE = 1000;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "FCM message received: " + remoteMessage.getData());

        // 앱이 포그라운드에 있으면 WebSocket으로 처리되므로 알림 표시하지 않음
        if (!isApplicationBroughtToBackground()) {
            Log.d(TAG, "App is in foreground, WebSocket will handle the message");
            return;
        }

        // FCM 메시지 데이터 파싱
        Map<String, String> data = remoteMessage.getData();
        if (data == null || data.isEmpty()) {
            Log.w(TAG, "FCM message data is empty");
            return;
        }

        // 메시지 데이터를 JSON 문자열로 변환
        String messageJson = data.get("message");
        if (TextUtils.isEmpty(messageJson)) {
            // data 필드에서 직접 파싱 시도
            messageJson = new Gson().toJson(data);
        }

        if (TextUtils.isEmpty(messageJson)) {
            Log.w(TAG, "FCM message JSON is empty");
            return;
        }

        try {
            // PushMessage 객체로 변환
            PushMessage pushMessage = GsonUtils.getResultBeanFromJsonString(messageJson, PushMessage.class);
            if (pushMessage == null || pushMessage.getData() == null) {
                Log.w(TAG, "Failed to parse PushMessage from FCM data");
                return;
            }

            // 메시지 타입에 따라 처리
            String messageType = pushMessage.getData().getMsgType();
            String type = pushMessage.getType();

            // 특정 메시지 타입은 알림 표시하지 않음 (WebSocket에서 처리)
            if ("LINK".equals(type) || "PONG".equals(type)) {
                Log.d(TAG, "Skipping notification for type: " + type);
                return;
            }

            // 알림 표시
            showNotification(pushMessage);

        } catch (Exception e) {
            Log.e(TAG, "Error processing FCM message", e);
        }
    }

    /**
     * 알림 채널 생성 (Android O 이상)
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Torocus chat message notifications");
            channel.enableVibration(true);
            channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * 알림 표시
     */
    private void showNotification(PushMessage pushMessage) {
        if (pushMessage == null || pushMessage.getData() == null) {
            return;
        }

        PushMessage.DataBean data = pushMessage.getData();
        String type = pushMessage.getType();
        String msgType = data.getMsgType();
        String msg = data.getMsg();
        String uid = data.getUid();
        String ruid = data.getRuid();
        String groupId = data.getGroupId();

        // 알림 제목 및 내용 설정
        String title = getNotificationTitle(type, msgType);
        String content = getNotificationContent(msgType, msg);

        // 알림 클릭 시 이동할 Intent 생성
        Intent intent = createNotificationIntent(type, uid, ruid, groupId);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 알림 ID 생성 (메시지 타입과 ID 기반)
        int notificationId = generateNotificationId(type, uid, ruid, groupId);

        // 알림 빌더 생성
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.login_logo)
                .setContentTitle(title)
                .setContentText(content)
                .setAutoCancel(true)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .setVibrate(new long[]{0, 250, 250, 250})
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content));

        // 알림 표시
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(notificationId, builder.build());
            Log.d(TAG, "Notification shown: " + title + " - " + content);
        }
    }

    /**
     * 알림 제목 생성
     */
    private String getNotificationTitle(String type, String msgType) {
        if (Constants.SINGLE_CHAT.equals(type)) {
            return getString(R.string.new_message);
        } else if (Constants.GROUP_CHAT.equals(type)) {
            return getString(R.string.group_message);
        } else if ("add_friend".equals(msgType)) {
            return getString(R.string.friend_request);
        } else if ("notice".equals(msgType)) {
            return getString(R.string.notice);
        }
        return getString(R.string.app_name);
    }

    /**
     * 알림 내용 생성
     */
    private String getNotificationContent(String msgType, String msg) {
        if (TextUtils.isEmpty(msg)) {
            return "";
        }

        // 메시지 타입에 따른 내용 변환
        if (Constants.CHAT_TEXT.equals(msgType)) {
            return msg;
        } else if (Constants.CHAT_IMAGE.equals(msgType)) {
            return getString(R.string.image_message);
        } else if (Constants.CHAT_VOICE.equals(msgType)) {
            return getString(R.string.voice_message);
        } else if (Constants.CHAT_RED_PACKETS.equals(msgType)) {
            return getString(R.string.red_packet_message);
        } else if (Constants.CHAT_GAME.equals(msgType)) {
            return getString(R.string.game_invitation);
        } else if ("add_friend".equals(msgType)) {
            return getString(R.string.friend_request_received);
        } else if ("notice".equals(msgType)) {
            return msg;
        }

        return msg;
    }

    /**
     * 알림 클릭 시 이동할 Intent 생성
     */
    private Intent createNotificationIntent(String type, String uid, String ruid, String groupId) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        // 채팅 메시지인 경우 ConversationActivity로 직접 이동
        if (Constants.SINGLE_CHAT.equals(type) && !TextUtils.isEmpty(ruid)) {
            Intent chatIntent = new Intent(this, ConversationActivity.class);
            chatIntent.putExtra("chatType", Constants.SINGLE_CHAT);
            chatIntent.putExtra("chatId", ruid);
            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            return chatIntent;
        } else if (Constants.GROUP_CHAT.equals(type) && !TextUtils.isEmpty(groupId)) {
            Intent chatIntent = new Intent(this, ConversationActivity.class);
            chatIntent.putExtra("chatType", Constants.GROUP_CHAT);
            chatIntent.putExtra("chatId", groupId);
            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            return chatIntent;
        }

        // 기타 알림은 MainActivity로 이동
        return intent;
    }

    /**
     * 알림 ID 생성
     */
    private int generateNotificationId(String type, String uid, String ruid, String groupId) {
        String idString = "";
        if (Constants.SINGLE_CHAT.equals(type) && !TextUtils.isEmpty(ruid)) {
            idString = "PRIVATE_" + ruid;
        } else if (Constants.GROUP_CHAT.equals(type) && !TextUtils.isEmpty(groupId)) {
            idString = "GROUP_" + groupId;
        } else {
            idString = "OTHER_" + System.currentTimeMillis();
        }
        return Math.abs(idString.hashCode()) % 10000 + NOTIFICATION_ID_BASE;
    }

    /**
     * 앱이 백그라운드에 있는지 확인
     */
    private boolean isApplicationBroughtToBackground() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        if (am == null) {
            return true;
        }

        List<ActivityManager.RunningTaskInfo> tasks = am.getRunningTasks(1);
        if (!tasks.isEmpty()) {
            ComponentName topActivity = tasks.get(0).topActivity;
            if (topActivity != null && !topActivity.getPackageName().equals(getPackageName())) {
                return true;
            }
        }
        return false;
    }
}


