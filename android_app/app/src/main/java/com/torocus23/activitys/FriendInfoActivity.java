package com.torocus23.activitys;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.dialog.FriendPopWindow;
import com.torocus23.event.ContactEvent;
import com.torocus23.im.Constants;
import com.torocus23.im.activitys.ConversationActivity;
import com.torocus23.im.utils.ChatRecordUtils;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.FriendBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.BaseUrl;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import org.greenrobot.eventbus.EventBus;
import com.torocus23.databinding.ActivityFriendInfoBinding;

/**
 * 好友详情页
 */
public class FriendInfoActivity extends BaseActivity {
    private ActivityFriendInfoBinding binding;

    private FriendBean friendBean;
    private int isFriend;
    private boolean isAdd;
    private String fid;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityFriendInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        isAdd = getIntent().getBooleanExtra("isAdd",false);
        if(isAdd){
            friendBean = (FriendBean)getIntent().getSerializableExtra("friend");
            if(friendBean != null){
                Glide.with(mContext)
                        .load(BaseUrl.imageUrl+friendBean.getHeadImgUrl())
                        .error(R.mipmap.error)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .into(binding.headBg);

                Glide.with(mContext)
                        .load(BaseUrl.imageUrl+friendBean.getHeadImgUrl())
                        .error(R.mipmap.login_logo)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .apply(RequestOptions.bitmapTransform(new CircleCrop()))
                        .into(binding.head);
                binding.nickname.setText(friendBean.getNickName());
                binding.friendId.setText("ID:"+friendBean.getId());
                if(friendBean.getSex() == 1){
                    binding.sex.setBackgroundResource(R.mipmap.register_male);
                }else{
                    binding.sex.setBackgroundResource(R.mipmap.register_female);
                }
                if(TextUtils.isEmpty(friendBean.getSignature())){
                    binding.sign.setText(getResources().getString(R.string.friend_sign));
                }else{
                    binding.sign.setText(friendBean.getSignature());
                }
                isFriend = friendBean.getIsFriend();
                if(isFriend == 0){
                    binding.add.setText(getResources().getString(R.string.add_contact));
                }else{
                    binding.add.setText(getResources().getString(R.string.send_msg));
                }
            }
        }else{
            fid = getIntent().getStringExtra("fid");
            binding.add.setText(getResources().getString(R.string.send_msg));
            getFriendInfo();
        }
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.goBack.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.pop.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            FriendPopWindow friendPopWindow = new FriendPopWindow(this);
            friendPopWindow.showPopupWindow(binding.pop);
            friendPopWindow.setOnClick(new FriendPopWindow.OnPopWindowItemClickListener() {
                @Override
                public void onModifyNote() {
                    Intent intent = new Intent(FriendInfoActivity.this,SetNoteActivity.class);
                    intent.putExtra("fid",fid);
                    startActivityForResult(intent,200);
                }

                @Override
                public void onDeleteFriend() {
                    deleteFriend();
                }

                @Override
                public void onRecommendToFriends() {

                }
            });
        });
        
        binding.add.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(isFriend == 0){
                Intent intent = new Intent(this,ApplyAddFreindActivity.class);
                intent.putExtra("fid",friendBean.getId());
                startActivity(intent);
            }else{
                Intent intent = new Intent(this, ConversationActivity.class);
                intent.putExtra("chatType", Constants.SINGLE_CHAT);
                if(friendBean == null){
                    intent.putExtra("chatId",fid);
                }else{
                    intent.putExtra("chatId",friendBean.getId());
                }

                startActivity(intent);
                finish();
            }
        });
    }

    private void getFriendInfo(){
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getFriendInfo(fid, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<FriendBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<FriendBean> baseInfo) {
                        if(baseInfo.getData() != null){
                            Glide.with(mContext)
                                    .load(BaseUrl.imageUrl+baseInfo.getData().getHeadImgUrl())
                                    .error(R.mipmap.error)
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .into(binding.headBg);

                            Glide.with(mContext)
                                    .load(BaseUrl.imageUrl+baseInfo.getData().getHeadImgUrl())
                                    .error(R.mipmap.login_logo)
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .apply(RequestOptions.bitmapTransform(new CircleCrop()))
                                    .into(binding.head);
                            if(TextUtils.isEmpty(baseInfo.getData().getNote())){
                                binding.nickname.setText(baseInfo.getData().getNickName());
                            }else{
                                binding.nickname.setText(baseInfo.getData().getNote());
                            }
                            binding.friendId.setText("ID:"+baseInfo.getData().getFid());
                            isFriend = baseInfo.getData().getIsFriend();
                            if(baseInfo.getData().getSex() == 1){
                                binding.sex.setBackgroundResource(R.mipmap.register_male);
                            }else{
                                binding.sex.setBackgroundResource(R.mipmap.register_female);
                            }
                            if(TextUtils.isEmpty(baseInfo.getData().getSignature())){
                                binding.sign.setText(getResources().getString(R.string.friend_sign));
                            }else{
                                binding.sign.setText(baseInfo.getData().getSignature());
                            }
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(FriendInfoActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    private void deleteFriend(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().deleteFriend(fid,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        ChatRecordUtils chatRecordUtils = new ChatRecordUtils(FriendInfoActivity.this);
                        chatRecordUtils.delete(Constants.SINGLE_CHAT,fid);
                        EventBus.getDefault().post(new ContactEvent());
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(FriendInfoActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == 200 && data != null){
            binding.nickname.setText(data.getStringExtra("note"));
        }
    }
}
