package com.torocus23.im.utils;

import android.content.Context;
import android.text.TextUtils;

import com.torocus23.base.MyApplication;
import com.torocus23.event.MsgFragmentEvent;
import com.torocus23.im.Constants;
import com.torocus23.im.activitys.ConversationActivity;
import com.torocus23.im.model.ChatRecord;
import com.torocus23.im.model.ChatRecordDao;
import com.torocus23.im.model.PushMessage;
import com.torocus23.im.model.SendMessage;
import com.torocus23.util.ShareUtils;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

public class ChatRecordUtils {
    private static final String TAG = ChatRecordUtils.class.getSimpleName();
    private Context mContext;
    private ChatRecordDao chatRecordDao;
    private String userId;
    public ChatRecordUtils(Context context){
        this.mContext = context;
        if(chatRecordDao == null){
            chatRecordDao = MyApplication.getMyApplication().getDaoSession().getChatRecordDao();
        }
    }

    /*
     * 查询用户聊天消息
     * @param userId
     * @return
     */
    public List<ChatRecord> queryUserChatList(){
        userId = ShareUtils.getString(mContext,"userId","");
        List<ChatRecord> data = chatRecordDao.queryBuilder().where(ChatRecordDao.Properties.UserId.eq(userId))
                .orderDesc(ChatRecordDao.Properties.Created).list();
        return data;
    }


    /**
     * 插入自己发送的数据
     * @param msg
     * @param isCurrentPasge 判断是否在当前聊天界面
     */
    public void insertSendData(String type, String chatId, SendMessage msg, boolean isCurrentPasge){
        userId = ShareUtils.getString(mContext,"userId","");
        if(Constants.CHAT_TEXT.equals(msg.getData().getMsgType()) || Constants.CHAT_VOICE.equals(msg.getData().getMsgType())
                ||Constants.CHAT_IMAGE.equals(msg.getData().getMsgType()) || Constants.CHAT_RED_PACKETS.equals(msg.getData().getMsgType())
        || Constants.CHAT_GAME.equals(msg.getData().getMsgType())){
                if(type.equals(Constants.GROUP_CHAT)){
                    chatId = Constants.GROUP_CHAT + chatId;
                }
                ChatRecord data = chatRecordDao.queryBuilder().where(ChatRecordDao.Properties.UserId.eq(userId),ChatRecordDao.Properties.ChatId.eq(chatId)).unique();
                if(data != null){
                    data.setMsgId(null);
                    data.setType(msg.getType());
                    data.setMsgType(msg.getData().getMsgType());
                    data.setMsg(msg.getData().getMsg());
                    data.setCreated(msg.getData().getCreated());
                    if(isCurrentPasge){
                        data.setUnReadMsgNum(0);
                    }else{
                        data.setUnReadMsgNum(data.getUnReadMsgNum()+1);
                    }
                    chatRecordDao.update(data);
                }else{
                    data = new ChatRecord();
                    data.setMsgId(null);
                    data.setUserId(userId);
                    data.setChatId(chatId);
                    data.setType(msg.getType());
                    data.setMsgType(msg.getData().getMsgType());
                    data.setMsg(msg.getData().getMsg());
                    if(isCurrentPasge){
                        data.setUnReadMsgNum(0);
                    }else{
                        data.setUnReadMsgNum(data.getUnReadMsgNum()+1);
                    }
                    data.setCreated(msg.getData().getCreated());
                    chatRecordDao.insert(data);
                }
            EventBus.getDefault().post(new MsgFragmentEvent(0));
        }
    }


    /**
     * 插入推送数据
     * @param msg
     */
    public void insertPushData(PushMessage msg){
        userId = ShareUtils.getString(mContext,"userId","");
        String chatId;
        if(Constants.SINGLE_CHAT.equals(msg.getType())){
            chatId = msg.getData().getUid();
        }else{
            chatId = Constants.GROUP_CHAT + msg.getData().getGroupId();
        }
        if(Constants.CHAT_TEXT.equals(msg.getData().getMsgType()) || Constants.CHAT_VOICE.equals(msg.getData().getMsgType())
        ||Constants.CHAT_IMAGE.equals(msg.getData().getMsgType()) || Constants.CHAT_RED_PACKETS.equals(msg.getData().getMsgType())
        || Constants.CHAT_GAME.equals(msg.getData().getMsgType())){
            ChatRecord data = chatRecordDao.queryBuilder().where(ChatRecordDao.Properties.UserId.eq(userId),ChatRecordDao.Properties.ChatId.eq(chatId)).unique();
            if(data != null){
                data.setMsgId(null);
                data.setType(msg.getType());
                data.setMsgType(msg.getData().getMsgType());
                data.setMsg(msg.getData().getMsg());
                data.setCreated(msg.getData().getCreated());
                if(ConversationActivity.isCurrentPasge){
                    data.setUnReadMsgNum(0);
                }else{
                    data.setUnReadMsgNum(data.getUnReadMsgNum()+1);
                }
                chatRecordDao.update(data);
            }else{
                data = new ChatRecord();
                data.setMsgId(null);
                data.setUserId(userId);
                data.setChatId(chatId);
                data.setType(msg.getType());
                data.setMsgType(msg.getData().getMsgType());
                data.setMsg(msg.getData().getMsg());
                if(ConversationActivity.isCurrentPasge){
                    data.setUnReadMsgNum(0);
                }else{
                    data.setUnReadMsgNum(data.getUnReadMsgNum()+1);
                }
                data.setCreated(msg.getData().getCreated());
                chatRecordDao.insert(data);
            }
            EventBus.getDefault().post(new MsgFragmentEvent(0));
        }
    }

    /**
     * 更新当前未读消息条数
     * @param data
     */
    public void update(ChatRecord data){
        userId = ShareUtils.getString(mContext,"userId","");
        if(data != null){
            ChatRecord chatRecord = null;
            chatRecord = chatRecordDao.queryBuilder().where(ChatRecordDao.Properties.UserId.eq(userId),ChatRecordDao.Properties.ChatId.eq(data.getChatId())).unique();
            if(chatRecord != null){
                chatRecord.setUnReadMsgNum(0);
                chatRecordDao.update(chatRecord);
            }

        }
    }


    public void msgNum(String chatType,String chatId){
        userId = ShareUtils.getString(mContext,"userId","");
        if(!TextUtils.isEmpty(chatId)){
            ChatRecord chatRecord = null;
            if(Constants.GROUP_CHAT.equals(chatType)){
                chatId = "GROUP"+chatId;
            }
            chatRecord = chatRecordDao.queryBuilder().where(ChatRecordDao.Properties.UserId.eq(userId),ChatRecordDao.Properties.ChatId.eq(chatId)).unique();
            if(chatRecord != null){
                chatRecord.setUnReadMsgNum(0);
                chatRecordDao.update(chatRecord);
                EventBus.getDefault().post(new MsgFragmentEvent(1));
            }

        }
    }

    public void delete(String type,String chatId){
        userId = ShareUtils.getString(mContext,"userId","");
        if(Constants.GROUP_CHAT.equals(type)){
            chatId = Constants.GROUP_CHAT + chatId;
        }
        ChatRecord chatRecord = chatRecordDao.queryBuilder().where(ChatRecordDao.Properties.UserId.eq(userId),ChatRecordDao.Properties.ChatId.eq(chatId)).unique();
        if(chatRecord != null){
            chatRecordDao.delete(chatRecord);
        }
        EventBus.getDefault().post(new MsgFragmentEvent(1));
    }

}
