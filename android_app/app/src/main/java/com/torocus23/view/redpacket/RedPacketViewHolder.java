package com.torocus23.view.redpacket;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.request.RequestOptions;
import com.torocus23.R;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.DialogRedPacketBinding;

/**
 * @description: 红包弹框
 */

public class RedPacketViewHolder {
    private DialogRedPacketBinding binding;
    private Context mContext;
    private OnRedPacketDialogClickListener mListener;

    private int[] mImgResIds = new int[]{
            R.mipmap.icon_open_red_packet1,
            R.mipmap.icon_open_red_packet2,
            R.mipmap.icon_open_red_packet3,
            R.mipmap.icon_open_red_packet4,
            R.mipmap.icon_open_red_packet5,
            R.mipmap.icon_open_red_packet6,
            R.mipmap.icon_open_red_packet7,
            R.mipmap.icon_open_red_packet7,
            R.mipmap.icon_open_red_packet8,
            R.mipmap.icon_open_red_packet9,
            R.mipmap.icon_open_red_packet4,
            R.mipmap.icon_open_red_packet10,
            R.mipmap.icon_open_red_packet11,
    };

    private FrameAnimation mFrameAnimation;

    public RedPacketViewHolder(Context context, View view) {
        mContext = context;
        binding = DialogRedPacketBinding.bind(view);
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.ivClose.setOnClickListener(v -> {
            stopAnim();
            if (mListener != null) {
                mListener.onCloseClick();
            }
        });
        
        binding.ivOpen.setOnClickListener(v -> {
            if (mFrameAnimation != null) {
                //如果正在转动，则直接返回
                return;
            }

            startAnim();

            if (mListener != null) {
                mListener.onOpenClick();
            }
        });
    }

    public void setData(RedPacketEntity entity) {
        RequestOptions options = new RequestOptions();
        options.centerCrop();
        if(entity.uid.equals(ShareUtils.getString(mContext,"userId",""))){
            GlideUtils.groupHead(mContext,ShareUtils.getString(mContext,"headimgurl",""),binding.ivAvatar);
            binding.tvName.setText(ShareUtils.getString(mContext,"nickname","")+mContext.getResources().getString(R.string.sent_you_a_red_envelope));
        }else{
            String user[] = GlobalVariable.getFriendInfo(entity.uid);
            if(user != null && user.length > 0){
                GlideUtils.groupHead(mContext,user[0],binding.ivAvatar);
                binding.tvName.setText(user[1]+"\n"+mContext.getResources().getString(R.string.sent_you_a_red_envelope));
            }
        }

        binding.tvMsg.setText(entity.remark);

        if(entity.isExpire){
            binding.ivOpen.setVisibility(View.GONE);
            binding.tip.setVisibility(View.VISIBLE);
        }else{
            binding.ivOpen.setVisibility(View.VISIBLE);
            binding.tip.setVisibility(View.GONE);
        }
        if(Constants.SINGLE_CHAT.equals(entity.type)){
            binding.tip.setText(mContext.getResources().getString(R.string.dialog_redpackage_24_tip));
        }else{
            binding.tip.setText(mContext.getResources().getString(R.string.dialog_redpackage_half_tip));
        }

    }

    public void startAnim() {
        mFrameAnimation = new FrameAnimation(binding.ivOpen, mImgResIds, 125, true);
        mFrameAnimation.setAnimationListener(new FrameAnimation.AnimationListener() {
            @Override
            public void onAnimationStart() {
                Log.i("", "start");
            }

            @Override
            public void onAnimationEnd() {
                Log.i("", "end");
            }

            @Override
            public void onAnimationRepeat() {
                Log.i("", "repeat");
            }

            @Override
            public void onAnimationPause() {
                binding.ivOpen.setBackgroundResource(R.mipmap.icon_open_red_packet1);
            }
        });
    }

    public void stopAnim() {
        if (mFrameAnimation != null) {
            mFrameAnimation.release();
            mFrameAnimation = null;
        }
    }

    public void setOnRedPacketDialogClickListener(OnRedPacketDialogClickListener listener) {
        mListener = listener;
    }

}
