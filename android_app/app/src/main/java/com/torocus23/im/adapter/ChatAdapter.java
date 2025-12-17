package com.torocus23.im.adapter;

import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.model.MessageInfo;
import com.torocus23.im.model.VoiceBean;
import com.torocus23.im.utils.ChatDateUtils;
import com.torocus23.im.widget.BubbleImageView;
import com.torocus23.im.widget.GifTextView;
import com.torocus23.network.BaseUrl;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.GsonUtils;
import com.torocus23.util.ShareUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ItemRightChatTextBinding;
import com.torocus23.databinding.ItemRightChatVoiceBinding;
import com.torocus23.databinding.ItemRightChatImgBinding;
import com.torocus23.databinding.ItemRightChatRedPackageBinding;
import com.torocus23.databinding.ItemRightChatGameBinding;
import com.torocus23.databinding.ItemLeftChatTextBinding;
import com.torocus23.databinding.ItemLeftChatImgBinding;
import com.torocus23.databinding.ItemLeftChatVoiceBinding;
import com.torocus23.databinding.ItemLeftChatRedPackageBinding;
import com.torocus23.databinding.ItemLeftChatGameBinding;
import com.torocus23.databinding.ItemChatTipBinding;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private Context mContext;
    private List<MessageInfo.MsgObjBean> mList = new ArrayList<>();
    private String myHeadUrl,myNickName,userId;
    //用于退出activity,避免countdown，造成资源浪费。
    private SparseArray<CountDownTimer> countDownMap = new SparseArray<>();
    //记录每次刷新时的时间
    private long tempTime;
    private MediaPlayer mediaPlayer;
    private String voiceUrl;
    public ChatAdapter(Context mContext) {
        this.mContext = mContext;
        userId = ShareUtils.getString(mContext,"userId","");
        myHeadUrl = ShareUtils.getString(mContext,"headimgurl","");
        myNickName = ShareUtils.getString(mContext,"nickname","");
    }

    /**
     * 加载数据
     *
     * @param list
     */
    public void addData(List<MessageInfo.MsgObjBean> list) {
        this.mList.addAll(getItemCount(),list);
        notifyItemInserted(getItemCount());
    }

    public void addHistoryData(List<MessageInfo.MsgObjBean> list){
        this.mList.addAll(0,list);
        notifyDataSetChanged();
    }

    public void clearData(){
        this.mList.clear();
        notifyDataSetChanged();
    }

    /**
     * 更新游戏状态
     * @param pos
     * @param direction
     */
    public void updateGameItem(int pos,String direction){
        if("right".equals(direction)){
            mList.get(pos).setGameStatus(3);
        }else{
            mList.get(pos).setGameStatus(1);
        }
        notifyItemChanged(pos);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(mContext);
        if (viewType == Constants.CHAT_ITEM_TYPE_LEFT_TEXT) {
            return new LeftTextViewHolder(ItemLeftChatTextBinding.inflate(inflater, parent, false));
        } else if (viewType == Constants.CHAT_ITEM_TYPE_LEFT_IMAGE) {
            return new LeftImageViewHolder(ItemLeftChatImgBinding.inflate(inflater, parent, false));
        }else if (viewType == Constants.CHAT_ITEM_TYPE_LEFT_VOICE) {
            return new LeftVoiceViewHolder(ItemLeftChatVoiceBinding.inflate(inflater, parent, false));
        }else if (viewType == Constants.CHAT_ITEM_TYPE_LEFT_RED_PACKAGE) {
            return new LeftRedPacketsViewHolder(ItemLeftChatRedPackageBinding.inflate(inflater, parent, false));
        }else if (viewType == Constants.CHAT_ITEM_TYPE_LEFT_GAME) {
            return new LeftGameViewHolder(ItemLeftChatGameBinding.inflate(inflater, parent, false));
        } else if (viewType == Constants.CHAT_ITEM_TYPE_RIGHT_TEXT) {
            return new RightTextViewHolder(ItemRightChatTextBinding.inflate(inflater, parent, false));
        } else if (viewType == Constants.CHAT_ITEM_TYPE_RIGHT_IMAGE) {
            return new RightImageViewHolder(ItemRightChatImgBinding.inflate(inflater, parent, false));
        } else if (viewType == Constants.CHAT_ITEM_TYPE_RIGHT_VOICE) {
            return new RightVoiceViewHolder(ItemRightChatVoiceBinding.inflate(inflater, parent, false));
        }else if (viewType == Constants.CHAT_ITEM_TYPE_RIGHT_RED_PACKAGE) {
            return new RightRedPacketsViewHolder(ItemRightChatRedPackageBinding.inflate(inflater, parent, false));
        }else if (viewType == Constants.CHAT_ITEM_TYPE_RIGHT_GAME) {
            return new RightGameViewHolder(ItemRightChatGameBinding.inflate(inflater, parent, false));
        }  else if (viewType == Constants.CHAT_ITEM_TYPE_MIDDLE) {
            return new MiddleViewHolder(ItemChatTipBinding.inflate(inflater, parent, false));
        } else {
            return null;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        holder.setIsRecyclable(false); // 禁止复用
        MessageInfo.MsgObjBean data = mList.get(position);
        if(data.getPositionType() ==  Constants.CHAT_ITEM_TYPE_RIGHT){
            //右边文字消息
            if (Constants.CHAT_TEXT.equals(mList.get(position).getType())) {
                RightTextViewHolder rightTextViewHolder = (RightTextViewHolder)holder;
                displayTime(rightTextViewHolder.itemChatTime,position);

                GlideUtils.groupHead(mContext,myHeadUrl,rightTextViewHolder.itemChatHead);
                rightTextViewHolder.itemNickname.setText(myNickName);
                rightTextViewHolder.itemChatContentText.setSpanText(new Handler(), data.getContent(), false);
                rightTextViewHolder.itemChatContentText.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View view) {
                        mOnItemClickListener.onLongClick(data.getContent());
                        return false;
                    }
                });
            } else if (Constants.CHAT_IMAGE.equals(mList.get(position).getType())) {
                //右边图片消息
                RightImageViewHolder rightImageViewHolder = (RightImageViewHolder)holder;
                displayTime(rightImageViewHolder.itemChatTime,position);

                GlideUtils.groupHead(mContext,myHeadUrl,rightImageViewHolder.itemChatHead);
                rightImageViewHolder.itemNickname.setText(myNickName);

                if(TextUtils.isEmpty(data.getImageUrl())){
                    GlideUtils.loadChatImage(mContext,BaseUrl.imageUrl+data.getContent(),rightImageViewHolder.itemChatContentImage);
                }else{
//                    Glide.with(mContext).load(data.getImageUrl()).into(rightImageViewHolder.itemChatContentImage);
                    GlideUtils.loadChatImage(mContext,data.getImageUrl(),rightImageViewHolder.itemChatContentImage);
                }

                //图片点击事件
                rightImageViewHolder.itemChatContentImage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        mOnItemClickListener.onImageClick(view,position,data);
                    }
                });
            }else if(Constants.CHAT_RED_PACKETS.equals(mList.get(position).getType())){
                RightRedPacketsViewHolder rightRedPacketsViewHolder = (RightRedPacketsViewHolder)holder;
                displayTime(rightRedPacketsViewHolder.itemChatTime,position);

                GlideUtils.groupHead(mContext,myHeadUrl,rightRedPacketsViewHolder.itemChatHead);
                rightRedPacketsViewHolder.itemNickname.setText(myNickName);

                if(Constants.SINGLE_CHAT.equals(data.getBigType())){
                    MessageInfo.MsgObjBean.RedPacketsPrivateBean redPrivateBean = data.getRedPacketsPrivate();
                    if(redPrivateBean !=null){
                        if(TextUtils.isEmpty(redPrivateBean.getMessage())){
                            rightRedPacketsViewHolder.itemRemark.setText(mContext.getResources().getString(R.string.send_redpackets_remark));
                        }else{
                            rightRedPacketsViewHolder.itemRemark.setText(redPrivateBean.getMessage());
                        }

                        if("wait".equals(redPrivateBean.getStatus())){
                            rightRedPacketsViewHolder.itemChatRedPackage.setBackgroundResource(R.mipmap.hongbao_send_bg);
                        }else{
                            rightRedPacketsViewHolder.itemChatRedPackage.setBackgroundResource(R.mipmap.hongbao_send_bg1);
                        }
                    }
                }else{
                    MessageInfo.MsgObjBean.RedPacketsGroupBean redPacketsGroupBean = data.getRedPacketsGroup();
                    if(redPacketsGroupBean !=null){
                        if(TextUtils.isEmpty(redPacketsGroupBean.getMessage())){
                            rightRedPacketsViewHolder.itemRemark.setText(mContext.getResources().getString(R.string.send_redpackets_remark));
                        }else{
                            rightRedPacketsViewHolder.itemRemark.setText(redPacketsGroupBean.getMessage());
                        }

                        if("wait".equals(redPacketsGroupBean.getStatus()) || "partreceive".equals(redPacketsGroupBean.getStatus())){
                            rightRedPacketsViewHolder.itemChatRedPackage.setBackgroundResource(R.mipmap.hongbao_send_bg);
                        }else{
                            rightRedPacketsViewHolder.itemChatRedPackage.setBackgroundResource(R.mipmap.hongbao_send_bg1);
                        }
                    }
                }
                rightRedPacketsViewHolder.itemChatRedPackage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(FastClickUtils.isFastClick())
                            return;
                        mOnItemClickListener.onRedpackageClick(view,position,data);
                    }
                });

            }else if(Constants.CHAT_VOICE.equals(mList.get(position).getType())){
                RightVoiceViewHolder rightVoiceViewHolder = (RightVoiceViewHolder)holder;
                displayTime(rightVoiceViewHolder.itemChatTime,position);

                GlideUtils.groupHead(mContext,myHeadUrl,rightVoiceViewHolder.itemChatHead);
                rightVoiceViewHolder.itemNickname.setText(myNickName);

                VoiceBean voiceBean = GsonUtils.getResultBeanFromJsonString(data.getContent(),VoiceBean.class);
                if (voiceBean !=null) {
                    rightVoiceViewHolder.itemVoiceTime.setText(voiceBean.getTime()+"''");
                }else{
                    rightVoiceViewHolder.itemVoiceTime.setText("0''");
                }
                rightVoiceViewHolder.itemChatVoiceLayout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (voiceBean !=null) {
                            if (FastClickUtils.isFastClick())
                                return;
                            VoiceBean voiceBean = GsonUtils.getResultBeanFromJsonString(data.getContent(),VoiceBean.class);
                            AnimationDrawable anim =  (AnimationDrawable) rightVoiceViewHolder.itemVoice.getBackground();
                            playVoice(voiceBean,anim);

                        }

                    }
                });
            }else if(Constants.CHAT_GAME.equals(mList.get(position).getType())){
                RightGameViewHolder rightGameViewHolder = (RightGameViewHolder)holder;

                displayTime(rightGameViewHolder.itemChatTime,position);
                GlideUtils.groupHead(mContext,myHeadUrl,rightGameViewHolder.itemChatHead);
                rightGameViewHolder.itemNickname.setText(myNickName);

                if("xxl".equals(data.getGameName())){
                    rightGameViewHolder.itemChatImage.setBackgroundResource(R.mipmap.game_image_xxl);
                    rightGameViewHolder.itemChatGameName.setText(mContext.getResources().getString(R.string.game_xxl));
                }else{
                    rightGameViewHolder.itemChatImage.setBackgroundResource(R.mipmap.game_image_elsfk);
                    rightGameViewHolder.itemChatGameName.setText(mContext.getResources().getString(R.string.game_tetris));
                }
                rightGameViewHolder.itemChatCountDownTime.setVisibility(View.VISIBLE);
                if(data.getGameStatus() == 0){
                    rightGameViewHolder.itemChatStatus.setText(mContext.getResources().getString(R.string.wait_accept_invitation));
                        Long time = data.getInterval() - System.currentTimeMillis();
                        //将前一个缓存清除
                        if (rightGameViewHolder.countDownTimer != null) {
                            rightGameViewHolder.countDownTimer.cancel();
                        }
                        if(time > 0) {
                            rightGameViewHolder.countDownTimer = new CountDownTimer(time, 1000) {
                                public void onTick(long millisUntilFinished) {
                                    rightGameViewHolder.itemChatCountDownTime.setText(millisUntilFinished/1000+"s");
                                }

                                public void onFinish() {
                                    rightGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                                }
                            }.start();
                            countDownMap.put(rightGameViewHolder.itemChatCountDownTime.hashCode(), rightGameViewHolder.countDownTimer);
                        }else{
                            rightGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                        }

                }else if(data.getGameStatus() == 1){
                    rightGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                    rightGameViewHolder.itemChatStatus.setText(mContext.getResources().getString(R.string.progressing));
                }else if(data.getGameStatus() == 2){
                    rightGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                    rightGameViewHolder.itemChatStatus.setText(mContext.getResources().getString(R.string.friend_refused));
                }else{
                    rightGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                    rightGameViewHolder.itemChatStatus.setText(mContext.getResources().getString(R.string.game_over));
                }

                rightGameViewHolder.itemChatGame.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(FastClickUtils.isFastClick())
                            return;
                        mOnItemClickListener.onGameClick(view,position,data);
                    }
                });
            }
        }else if(data.getPositionType() ==  Constants.CHAT_ITEM_TYPE_LEFT){
            String [] userInfo= null;
            if(Constants.SINGLE_CHAT.equals(data.getBigType())){
                userInfo = GlobalVariable.getFriendInfo(data.getUid());
            }else{
                userInfo = GlobalVariable.getGroupMembersInfo(data.getUid());
            }

            //左边文字消息
            if (Constants.CHAT_TEXT.equals(mList.get(position).getType())) {
                LeftTextViewHolder leftTextViewHolder = (LeftTextViewHolder)holder;
                displayTime(leftTextViewHolder.itemChatTime,position);
                if(userInfo != null && userInfo.length > 0){
                    GlideUtils.groupHead(mContext,userInfo[0],leftTextViewHolder.itemChatHead);
                    leftTextViewHolder.itemNickname.setText(userInfo[1]);
                }else{
                    GlideUtils.groupHead(mContext,"",leftTextViewHolder.itemChatHead);
                    leftTextViewHolder.itemNickname.setText("");
                }
                leftTextViewHolder.itemChatContentText.setSpanText(new Handler(), data.getContent(), false);
                leftTextViewHolder.itemChatHead.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(!"GROUP".equals(data.getBigType())){
                            mOnItemClickListener.onHeadClick(view,position,data);
                        }

                    }
                });
                leftTextViewHolder.itemChatContentText.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View view) {
                        mOnItemClickListener.onLongClick(data.getContent());
                        return false;
                    }
                });
            } else if (Constants.CHAT_IMAGE.equals(mList.get(position).getType())) {
                //左边图片消息
                LeftImageViewHolder leftImageViewHolder = (LeftImageViewHolder)holder;
                displayTime(leftImageViewHolder.itemChatTime,position);

                if(userInfo != null && userInfo.length > 0){
                    GlideUtils.groupHead(mContext,userInfo[0],leftImageViewHolder.itemChatHead);
                    leftImageViewHolder.itemNickname.setText(userInfo[1]);
                }else{
                    GlideUtils.groupHead(mContext,"",leftImageViewHolder.itemChatHead);
                    leftImageViewHolder.itemNickname.setText("");
                }

                GlideUtils.loadChatImage(mContext,BaseUrl.imageUrl+data.getContent(),leftImageViewHolder.itemChatContentImage);

                //头像点击事件
                leftImageViewHolder.itemChatHead.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(!"GROUP".equals(data.getBigType())){
                            mOnItemClickListener.onHeadClick(view,position,data);
                        }
                    }
                });
                //图片点击事件
                leftImageViewHolder.itemChatContentImage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        mOnItemClickListener.onImageClick(view,position,data);
                    }
                });
            }else if(Constants.CHAT_RED_PACKETS.equals(mList.get(position).getType())){
                LeftRedPacketsViewHolder leftRedPacketsViewHolder = (LeftRedPacketsViewHolder)holder;
                displayTime(leftRedPacketsViewHolder.itemChatTime,position);

                if(userInfo != null && userInfo.length > 0){
                    GlideUtils.groupHead(mContext,userInfo[0],leftRedPacketsViewHolder.itemChatHead);
                    leftRedPacketsViewHolder.itemNickname.setText(userInfo[1]);
                }else{
                    GlideUtils.groupHead(mContext,"",leftRedPacketsViewHolder.itemChatHead);
                    leftRedPacketsViewHolder.itemNickname.setText("");
                }

                if(Constants.SINGLE_CHAT.equals(data.getBigType())){
                    MessageInfo.MsgObjBean.RedPacketsPrivateBean redPrivateBean = data.getRedPacketsPrivate();
                    if(redPrivateBean !=null){
                        if(TextUtils.isEmpty(redPrivateBean.getMessage())){
                            leftRedPacketsViewHolder.itemRemark.setText(mContext.getResources().getString(R.string.send_redpackets_remark));
                        }else{
                            leftRedPacketsViewHolder.itemRemark.setText(redPrivateBean.getMessage());
                        }

                        if("wait".equals(redPrivateBean.getStatus())){
                            leftRedPacketsViewHolder.itemChatRedPackage.setBackgroundResource(R.mipmap.hongbao_accept_bg1);
                        }else{
                            leftRedPacketsViewHolder.itemChatRedPackage.setBackgroundResource(R.mipmap.hongbao_accept_bg);
                        }
                    }
                }else{
                    MessageInfo.MsgObjBean.RedPacketsGroupBean redPacketsGroupBean = data.getRedPacketsGroup();
                    if(redPacketsGroupBean !=null){
                        if(TextUtils.isEmpty(redPacketsGroupBean.getMessage())){
                            leftRedPacketsViewHolder.itemRemark.setText(mContext.getResources().getString(R.string.send_redpackets_remark));
                        }else{
                            leftRedPacketsViewHolder.itemRemark.setText(redPacketsGroupBean.getMessage());
                        }

                        if("wait".equals(redPacketsGroupBean.getStatus())||"partreceive".equals(redPacketsGroupBean.getStatus())){
                            leftRedPacketsViewHolder.itemChatRedPackage.setBackgroundResource(R.mipmap.hongbao_send_bg);
                        }else{
                            leftRedPacketsViewHolder.itemChatRedPackage.setBackgroundResource(R.mipmap.hongbao_send_bg1);
                        }
                    }
                }


                leftRedPacketsViewHolder.itemChatRedPackage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(FastClickUtils.isFastClick())
                            return;
                        mOnItemClickListener.onRedpackageClick(view,position,data);
                    }
                });

            }else if(Constants.CHAT_VOICE.equals(mList.get(position).getType())){
                LeftVoiceViewHolder leftVoiceViewHolder = (LeftVoiceViewHolder)holder;
                displayTime(leftVoiceViewHolder.itemChatTime,position);

                if(userInfo != null && userInfo.length > 0){
                    GlideUtils.groupHead(mContext,userInfo[0],leftVoiceViewHolder.itemChatHead);
                    leftVoiceViewHolder.itemNickname.setText(userInfo[1]);
                }else{
                    GlideUtils.groupHead(mContext,"",leftVoiceViewHolder.itemChatHead);
                    leftVoiceViewHolder.itemNickname.setText("");
                }

                VoiceBean voiceBean = GsonUtils.getResultBeanFromJsonString(data.getContent(),VoiceBean.class);
                if (voiceBean !=null) {
                    leftVoiceViewHolder.itemVoiceTime.setText(voiceBean.getTime()+"''");
                }else{
                    leftVoiceViewHolder.itemVoiceTime.setText("0''");
                }
                leftVoiceViewHolder.itemChatVoiceLayout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (FastClickUtils.isFastClick())
                            return;
                        VoiceBean voiceBean = GsonUtils.getResultBeanFromJsonString(data.getContent(),VoiceBean.class);
                        AnimationDrawable anim =  (AnimationDrawable) leftVoiceViewHolder.itemVoice.getBackground();
                        playVoice(voiceBean,anim);

                    }
                });
            }else if(Constants.CHAT_GAME.equals(mList.get(position).getType())){
                LeftGameViewHolder leftGameViewHolder = (LeftGameViewHolder)holder;
                displayTime(leftGameViewHolder.itemChatTime,position);
                if(userInfo != null && userInfo.length > 0){
                    GlideUtils.groupHead(mContext,userInfo[0],leftGameViewHolder.itemChatHead);
                    leftGameViewHolder.itemNickname.setText(userInfo[1]);
                }else{
                    GlideUtils.groupHead(mContext,"",leftGameViewHolder.itemChatHead);
                    leftGameViewHolder.itemNickname.setText("");
                }
                if("xxl".equals(data.getGameName())){
                    leftGameViewHolder.itemChatImage.setBackgroundResource(R.mipmap.game_image_xxl);
                    leftGameViewHolder.itemChatGameName.setText(mContext.getResources().getString(R.string.game_xxl));
                }else{
                    leftGameViewHolder.itemChatImage.setBackgroundResource(R.mipmap.game_image_elsfk);
                    leftGameViewHolder.itemChatGameName.setText(mContext.getResources().getString(R.string.game_tetris));
                }
                leftGameViewHolder.itemChatCountDownTime.setVisibility(View.VISIBLE);
                if(data.getGameStatus() == 0){
                    leftGameViewHolder.itemChatStatus.setText(mContext.getResources().getString(R.string.invite_you_to_play_together));
                    Long time = data.getInterval() - System.currentTimeMillis();
                    //将前一个缓存清除
                    if (leftGameViewHolder.countDownTimer != null) {
                        leftGameViewHolder.countDownTimer.cancel();
                    }
                    if(time > 0) {
                        leftGameViewHolder.countDownTimer = new CountDownTimer(time, 1000) {
                            public void onTick(long millisUntilFinished) {
                                leftGameViewHolder.itemChatCountDownTime.setText(millisUntilFinished/1000+"s");
                            }

                            public void onFinish() {
                                leftGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                            }
                        }.start();
                        countDownMap.put(leftGameViewHolder.itemChatCountDownTime.hashCode(), leftGameViewHolder.countDownTimer);
                    }else{
                        leftGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                    }
                }else if(data.getGameStatus() == 1){
                    leftGameViewHolder.itemChatStatus.setText(mContext.getResources().getString(R.string.invite_you_to_play_together));
                    leftGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                }else if(data.getGameStatus() == 2){
                    leftGameViewHolder.itemChatStatus.setText(mContext.getResources().getString(R.string.friend_refused));
                    leftGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                }else{
                    leftGameViewHolder.itemChatStatus.setText(mContext.getResources().getString(R.string.game_over));
                    leftGameViewHolder.itemChatCountDownTime.setVisibility(View.GONE);
                }


                leftGameViewHolder.itemChatGame.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(FastClickUtils.isFastClick())
                            return;
                        mOnItemClickListener.onGameClick(view,position,data);
                    }
                });
            }
        }else if(data.getPositionType() ==  Constants.CHAT_ITEM_TYPE_MIDDLE){
            //提示显示
            MiddleViewHolder middleViewHolder = (MiddleViewHolder) holder;
            displayTime(middleViewHolder.itemChatTime,position);
            if("add_success".equals(data.getType())){
                if("GROUP".equals(data.getBigType())){
                    middleViewHolder.itemChatDisplay.setText("你可以开始和大家聊天了");
                }else{
//                    middleViewHolder.itemChatDisplay.setText("你可以开始"+GlobalVariable.getFriendInfo(data.getRuid())+"聊天了");
                }
            }else if("not_friends".equals(data.getType())){
                middleViewHolder.itemChatDisplay.setText("你和他（她）还不是好友");
            }else if("not_groups".equals(data.getType())){
                middleViewHolder.itemChatDisplay.setText("你不在该群");
            }else if("at_blacklist".equals(data.getType())){
                middleViewHolder.itemChatDisplay.setText(data.getContent());
            }else if("recall".equals(data.getType())){
                middleViewHolder.itemChatDisplay.setText("消息已撤回");
            }
        }else{
            Log.e("TAG","该消息没有对应的布局");
        }
    }

    /**
     * 显示聊天时间
     * @param tvTime
     * @param position
     */
    private void displayTime(TextView tvTime,int position){
        tvTime.setText(ChatDateUtils.getNewChatTime(mContext,mList.get(position).getCreated()));
        if(position == 0){
            tvTime.setVisibility(View.VISIBLE);
        }else{
            if((position +1) == getItemCount()){
                if((mList.get(position).getCreated() - mList.get(position - 1).getCreated())/1000/60 >= 1){
                    tvTime.setVisibility(View.VISIBLE);
                }else{
                    tvTime.setVisibility(View.GONE);
                }
            }else{
                if((mList.get(position).getCreated() - mList.get(position-1).getCreated())/1000/60 >= 1){
                    tvTime.setVisibility(View.VISIBLE);
                }else{
                    tvTime.setVisibility(View.GONE);
                }

            }
        }
    }


    public void playVoice(VoiceBean voiceBean,AnimationDrawable anim){
        if (voiceBean !=null) {
            try {
                if(TextUtils.isEmpty(voiceBean.getUrl()) && voiceBean.getUrl().equals(voiceUrl)){
                    if(mediaPlayer.isPlaying()){
                        mediaPlayer.pause();
                    }else{
                        mediaPlayer.start();
                    }
                    return;
                }else{
                    mediaPlayer.stop();
                    mediaPlayer.release();
                    mediaPlayer = null;
                    if(mediaPlayer == null){
                        mediaPlayer = new MediaPlayer();
                        mediaPlayer.setDataSource(mContext, Uri.parse(BaseUrl.imageUrl + voiceBean.getUrl()));

                        mediaPlayer.prepareAsync();
                        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                            @Override
                            public void onPrepared(MediaPlayer mediaPlayer) {
                                mediaPlayer.start();
                                anim.start();
                            }
                        });
                        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                            @Override
                            public void onCompletion(MediaPlayer mp) {
                                mp.release();
                                anim.selectDrawable(0);      //选择当前动画的第一帧，然后停止
                                anim.stop();
                            }
                        });
                        mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                            @Override
                            public boolean onError(MediaPlayer mp, int what, int extra) {
                                mp.release();
                                anim.selectDrawable(0);      //选择当前动画的第一帧，然后停止
                                anim.stop();
                                return false;
                            }
                        });
                    }else{
                        if(mediaPlayer.isPlaying()){
                            mediaPlayer.pause();
                        }else{
                            mediaPlayer.start();
                        }
                    }
                }

            } catch (IOException e) {
                e.printStackTrace();
            }

        }
    }

  @Override
    public int getItemViewType(int position) {
        if (mList.get(position).getPositionType() == Constants.CHAT_ITEM_TYPE_RIGHT) {
            if (Constants.CHAT_TEXT.equals(mList.get(position).getType())) {
                return Constants.CHAT_ITEM_TYPE_RIGHT_TEXT;
            } else if (Constants.CHAT_IMAGE.equals(mList.get(position).getType())) {
                return Constants.CHAT_ITEM_TYPE_RIGHT_IMAGE;
            }else if(Constants.CHAT_RED_PACKETS.equals(mList.get(position).getType())){
                return Constants.CHAT_ITEM_TYPE_RIGHT_RED_PACKAGE;
            }else if(Constants.CHAT_VOICE.equals(mList.get(position).getType())){
                return Constants.CHAT_ITEM_TYPE_RIGHT_VOICE;
            }else if(Constants.CHAT_GAME.equals(mList.get(position).getType())){
                return Constants.CHAT_ITEM_TYPE_RIGHT_GAME;
            }
        } else if (mList.get(position).getPositionType() == Constants.CHAT_ITEM_TYPE_LEFT) {
            if (Constants.CHAT_TEXT.equals(mList.get(position).getType())) {
                return Constants.CHAT_ITEM_TYPE_LEFT_TEXT;
            } else if (Constants.CHAT_IMAGE.equals(mList.get(position).getType())) {
                return Constants.CHAT_ITEM_TYPE_LEFT_IMAGE;
            }else if(Constants.CHAT_RED_PACKETS.equals(mList.get(position).getType())){
                return Constants.CHAT_ITEM_TYPE_LEFT_RED_PACKAGE;
            }else if(Constants.CHAT_VOICE.equals(mList.get(position).getType())){
                return Constants.CHAT_ITEM_TYPE_LEFT_VOICE;
            }else if(Constants.CHAT_GAME.equals(mList.get(position).getType())){
                return Constants.CHAT_ITEM_TYPE_LEFT_GAME;
            }
        } else if (mList.get(position).getPositionType() == Constants.CHAT_ITEM_TYPE_MIDDLE) {
            return Constants.CHAT_ITEM_TYPE_MIDDLE;
        }
        return position;
    }

    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }

    public static class RightTextViewHolder extends RecyclerView.ViewHolder {
        private ItemRightChatTextBinding binding;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        GifTextView itemChatContentText;

        public RightTextViewHolder(@NonNull ItemRightChatTextBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemChatContentText = binding.itemChatContentText;
        }
    }

    public static class RightVoiceViewHolder extends RecyclerView.ViewHolder {
        private ItemRightChatVoiceBinding binding;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        LinearLayout itemChatVoiceLayout;
        TextView itemVoiceTime;
        ImageView itemVoice;

        public RightVoiceViewHolder(@NonNull ItemRightChatVoiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemChatVoiceLayout = binding.itemChatVoiceLayout;
            this.itemVoiceTime = binding.itemChatVoiceTime;
            this.itemVoice = binding.itemChatVoice;
        }
    }


    public static class RightImageViewHolder extends RecyclerView.ViewHolder {
        private ItemRightChatImgBinding binding;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        BubbleImageView itemChatContentImage;
        
        public RightImageViewHolder(@NonNull ItemRightChatImgBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemChatContentImage = binding.itemChatContentImage;
        }
    }


    public static class RightRedPacketsViewHolder extends RecyclerView.ViewHolder {
        private ItemRightChatRedPackageBinding binding;
        RelativeLayout itemChatRedPackage;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        TextView itemRemark;
        TextView itemRedPacketstype;

        public RightRedPacketsViewHolder(@NonNull ItemRightChatRedPackageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatRedPackage = binding.itemChatRedPackage;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemRemark = binding.itemRemark;
            this.itemRedPacketstype = binding.itemRedPacketsType;
        }
    }


    public static class RightGameViewHolder extends RecyclerView.ViewHolder {
        private ItemRightChatGameBinding binding;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        LinearLayout itemChatGame;
        ImageView itemChatImage;
        TextView itemChatStatus;
        TextView itemChatGameName;
        TextView itemChatCountDownTime;
        public CountDownTimer countDownTimer;
        
        public RightGameViewHolder(@NonNull ItemRightChatGameBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemChatGame = binding.itemChatGame;
            this.itemChatImage = binding.itemChatImage;
            this.itemChatStatus = binding.itemChatStatus;
            this.itemChatGameName = binding.itemChatGameName;
            this.itemChatCountDownTime = binding.itemChatCountDownTime;
        }
    }


    public static class LeftTextViewHolder extends RecyclerView.ViewHolder {
        private ItemLeftChatTextBinding binding;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        GifTextView itemChatContentText;

        public LeftTextViewHolder(@NonNull ItemLeftChatTextBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemChatContentText = binding.itemChatContentText;
        }
    }

    public static class LeftImageViewHolder extends RecyclerView.ViewHolder {
        private ItemLeftChatImgBinding binding;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        BubbleImageView itemChatContentImage;
        
        public LeftImageViewHolder(@NonNull ItemLeftChatImgBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemChatContentImage = binding.itemChatContentImage;
        }
    }

    public static class LeftVoiceViewHolder extends RecyclerView.ViewHolder {
        private ItemLeftChatVoiceBinding binding;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        LinearLayout itemChatVoiceLayout;
        TextView itemVoiceTime;
        ImageView itemVoice;

        public LeftVoiceViewHolder(@NonNull ItemLeftChatVoiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemChatVoiceLayout = binding.itemChatVoiceLayout;
            this.itemVoiceTime = binding.itemChatVoiceTime;
            this.itemVoice = binding.itemChatVoice;
        }
    }

    public static class LeftRedPacketsViewHolder extends RecyclerView.ViewHolder {
        private ItemLeftChatRedPackageBinding binding;
        RelativeLayout itemChatRedPackage;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        TextView itemRemark;
        TextView itemRedPacketstype;
        
        public LeftRedPacketsViewHolder(@NonNull ItemLeftChatRedPackageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatRedPackage = binding.itemChatRedPackage;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemRemark = binding.itemRemark;
            this.itemRedPacketstype = binding.itemRedPacketsType;
        }
    }

    public static class LeftGameViewHolder extends RecyclerView.ViewHolder {
        private ItemLeftChatGameBinding binding;
        TextView itemChatTime;
        ImageView itemChatHead;
        TextView itemNickname;
        LinearLayout itemChatGame;
        ImageView itemChatImage;
        TextView itemChatStatus;
        TextView itemChatGameName;
        TextView itemChatCountDownTime;
        public CountDownTimer countDownTimer;
        
        public LeftGameViewHolder(@NonNull ItemLeftChatGameBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatHead = binding.itemChatHead;
            this.itemNickname = binding.itemNickname;
            this.itemChatGame = binding.itemChatGame;
            this.itemChatImage = binding.itemChatImage;
            this.itemChatStatus = binding.itemChatStatus;
            this.itemChatGameName = binding.itemChatGameName;
            this.itemChatCountDownTime = binding.itemChatCountDownTime;
        }
    }



    public static class MiddleViewHolder extends RecyclerView.ViewHolder {
        private ItemChatTipBinding binding;
        TextView itemChatTime;
        TextView itemChatDisplay;
        
        public MiddleViewHolder(@NonNull ItemChatTipBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemChatTime = binding.itemChatTime;
            this.itemChatDisplay = binding.chatItemDisplay;
        }
    }


    public onItemClickListener mOnItemClickListener;
    public interface onItemClickListener {
        void onRedpackageClick(View view, int position, MessageInfo.MsgObjBean data);
        void onHeadClick(View view, int position, MessageInfo.MsgObjBean data);
        void onImageClick(View view, int position, MessageInfo.MsgObjBean data);
        void onLongClick(String content);
        void onGameClick(View view, int position, MessageInfo.MsgObjBean data);
    }
    public void setonItemClickListener(onItemClickListener listener) {
        this.mOnItemClickListener = listener;
    }

    /**
     * 清空资源
     */
    public void cancelAllTimers() {
        if (countDownMap == null) {
            return;
        }
        Log.e("TAG",  "size :  " + countDownMap.size());
        for (int i = 0,length = countDownMap.size(); i < length; i++) {
            CountDownTimer cdt = countDownMap.get(countDownMap.keyAt(i));
            if (cdt != null) {
                cdt.cancel();
            }
        }
    }
}
