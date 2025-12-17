package com.torocus23.adapter;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mcxtzhang.swipemenulib.SwipeMenuLayout;
import com.torocus23.R;
import com.torocus23.event.UnReadMsgEvent;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.activitys.ConversationActivity;
import com.torocus23.im.model.ChatRecord;
import com.torocus23.im.utils.ChatDateUtils;
import com.torocus23.im.utils.ChatRecordUtils;
import com.torocus23.im.widget.GifTextView;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.List;

import com.torocus23.databinding.ItemChatRecordBinding;

/**
 * 聊天记录适配器
 */
public class ChatRecordAdapter extends RecyclerView.Adapter<ChatRecordAdapter.ViewHolder> {

    private List<ChatRecord> mList = new ArrayList<>();
    private Context mContext;
    private ChatRecordUtils chatRecordUtils;
    public ChatRecordAdapter(Context mContext) {
        this.mContext = mContext;
        chatRecordUtils = new ChatRecordUtils(mContext);
    }

    public void addData(List<ChatRecord> list){
        mList.clear();
        this.mList.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChatRecordBinding binding = ItemChatRecordBinding.inflate(LayoutInflater.from(mContext), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatRecord data = mList.get(position);
        String [] str = null;
        if("PRIVATE".equals(data.getType())){
            str = GlobalVariable.getFriendInfo(data.getChatId());
            if(str != null && str.length > 0){
                GlideUtils.groupHead(mContext,str[0],holder.binding.itemHead);
                holder.binding.itemName.setText(str[1]);
            }else{
                holder.binding.itemName.setText("");
                GlideUtils.groupHead(mContext,"",holder.binding.itemHead);
            }
        }else{
            str = GlobalVariable.getGroupInfo(data.getChatId().replace("GROUP",""));
            if(str != null && str.length > 0){
                GlideUtils.groupHead2(mContext,str[0],holder.binding.itemHead);
                holder.binding.itemName.setText(str[1]);
            }else{
                holder.binding.itemName.setText(mContext.getResources().getString(R.string.group));
                GlideUtils.groupHead2(mContext,"",holder.binding.itemHead);
            }
        }
        if(Constants.CHAT_IMAGE.equals(data.getMsgType())){
            holder.binding.itemContent.setSpanText(mContext.getResources().getString(R.string.image));
        }else if(Constants.CHAT_VOICE.equals(data.getMsgType())){
            holder.binding.itemContent.setSpanText(mContext.getResources().getString(R.string.voice));
        }else if(Constants.CHAT_RED_PACKETS.equals(data.getMsgType())){
            holder.binding.itemContent.setSpanText(mContext.getResources().getString(R.string.red_packets));
        }else if(Constants.CHAT_GAME.equals(data.getMsgType())){
            holder.binding.itemContent.setSpanText("["+ mContext.getResources().getString(R.string.game)+"]");
        }else{
            holder.binding.itemContent.setSpanText(new Handler(),data.getMsg(),false);
        }
        holder.binding.itemTime.setText(ChatDateUtils.getNewChatTime(mContext,data.getCreated()));
        if(data.getUnReadMsgNum() > 0){
            holder.binding.itemUnreadMsgNumber.setText(data.getUnReadMsgNum()+"");
            holder.binding.itemUnreadMsgNumber.setVisibility(View.VISIBLE);
        }else{
            holder.binding.itemUnreadMsgNumber.setVisibility(View.GONE);
        }

        holder.binding.itemLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (data == null) {
                    android.util.Log.e("ChatRecordAdapter", "ChatRecord data is null");
                    return;
                }
                
                // Context 확인
                if (mContext == null) {
                    android.util.Log.e("ChatRecordAdapter", "Context is null");
                    return;
                }
                
                // Context가 Activity인지 확인
                if (!(mContext instanceof android.app.Activity)) {
                    android.util.Log.e("ChatRecordAdapter", "Context is not an Activity: " + mContext.getClass().getName());
                    return;
                }
                
                try {
                    // 미읽은 메시지 처리
                    if(data.getUnReadMsgNum() > 0){
                        try {
                            GlobalVariable.unReadMsg = GlobalVariable.unReadMsg - data.getUnReadMsgNum();
                            EventBus.getDefault().post(new UnReadMsgEvent(GlobalVariable.unReadMsg));
                            chatRecordUtils.update(data);
                            mList.get(position).setUnReadMsgNum(0);
                            notifyItemChanged(position);
                        } catch (Exception e) {
                            android.util.Log.e("ChatRecordAdapter", "Error updating unread message count", e);
                        }
                    }
                    
                    // chatType과 chatId 검증
                    String chatTypeValue = data.getType();
                    String chatIdValue = data.getChatId();
                    
                    android.util.Log.d("ChatRecordAdapter", "Opening conversation: type=" + chatTypeValue + ", chatId=" + chatIdValue);
                    
                    if (chatTypeValue == null || chatIdValue == null || chatIdValue.trim().isEmpty()) {
                        android.util.Log.e("ChatRecordAdapter", "Invalid chat data: type=" + chatTypeValue + ", chatId=" + chatIdValue);
                        return;
                    }
                    
                    // Intent 생성 및 검증
                    try {
                        Intent intent = new Intent(mContext, ConversationActivity.class);
                        intent.putExtra("isRefresh", false);
                        
                        // GROUP 타입 처리
                        if("GROUP".equals(chatTypeValue)){
                            String groupId = chatIdValue.replace("GROUP", "");
                            if (groupId != null && !groupId.trim().isEmpty()) {
                                intent.putExtra("chatType", Constants.GROUP_CHAT);
                                intent.putExtra("chatId", groupId);
                                android.util.Log.d("ChatRecordAdapter", "Starting GROUP chat: chatId=" + groupId);
                            } else {
                                android.util.Log.e("ChatRecordAdapter", "Invalid group ID after replace: original=" + chatIdValue + ", after replace=" + groupId);
                                return;
                            }
                        } else {
                            // SINGLE_CHAT 타입 처리
                            intent.putExtra("chatType", Constants.SINGLE_CHAT);
                            intent.putExtra("chatId", chatIdValue);
                            android.util.Log.d("ChatRecordAdapter", "Starting SINGLE chat: chatId=" + chatIdValue);
                        }
                        
                        // Intent 파라미터 재검증
                        String intentChatType = intent.getStringExtra("chatType");
                        String intentChatId = intent.getStringExtra("chatId");
                        
                        if (intentChatType == null || intentChatType.trim().isEmpty() ||
                            intentChatId == null || intentChatId.trim().isEmpty()) {
                            android.util.Log.e("ChatRecordAdapter", "Intent parameters invalid: chatType=" + intentChatType + ", chatId=" + intentChatId);
                            return;
                        }
                        
                        // Activity resolve 확인
                        if (intent.resolveActivity(mContext.getPackageManager()) == null) {
                            android.util.Log.e("ChatRecordAdapter", "Cannot resolve activity for ConversationActivity");
                            return;
                        }
                        
                        // Activity 시작
                        mContext.startActivity(intent);
                        android.util.Log.d("ChatRecordAdapter", "Activity started successfully");
                        
                    } catch (android.content.ActivityNotFoundException e) {
                        android.util.Log.e("ChatRecordAdapter", "Activity not found: ConversationActivity", e);
                    } catch (android.util.AndroidRuntimeException e) {
                        android.util.Log.e("ChatRecordAdapter", "Android runtime exception starting activity", e);
                    } catch (Exception e) {
                        android.util.Log.e("ChatRecordAdapter", "Unexpected error starting activity", e);
                    }
                } catch (Exception e) {
                    android.util.Log.e("ChatRecordAdapter", "Error in onClick handler", e);
                }
            }
        });
        holder.binding.itemDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (FastClickUtils.isFastClick())
                    return;
                mOnItemClickListener.onDelete(view,position,data);
                if(data.getUnReadMsgNum() > 0){
                    GlobalVariable.unReadMsg = GlobalVariable.unReadMsg - data.getUnReadMsgNum();
                    EventBus.getDefault().post(new UnReadMsgEvent(GlobalVariable.unReadMsg));
                }
                holder.binding.swipeMenuLayout.quickClose();
                chatRecordUtils.delete(data.getType(),data.getChatId().replace("GROUP",""));
                notifyItemRemoved(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ItemChatRecordBinding binding;
        
        public ViewHolder(@NonNull ItemChatRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener {
        //通过
        void onDelete(View view, int position,ChatRecord data);
    }
    public void setonItemClickListener(onItemClickListener listener) {
        this.mOnItemClickListener = listener;
    }
}
