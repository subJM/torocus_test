package com.torocus23.im.activitys;

import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.adapter.ReceiveRecordAdapter;
import com.torocus23.im.model.CheckPrivateRedpackageBean;
import com.torocus23.im.model.CheckRedpackageBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityRedPackageDetailsBinding;

/**
 * 红包详情
 */
public class RedPackageDetailsActivity extends BaseActivity {
    private ActivityRedPackageDetailsBinding binding;
    private ReceiveRecordAdapter receiveRecordAdapter;
    private String logId = "" , chatType = "",chatId;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityRedPackageDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        logId = getIntent().getStringExtra("logId");
        chatType = getIntent().getStringExtra("chatType");
        chatId = getIntent().getStringExtra("chatId");
        if(Constants.GROUP_CHAT.equals(chatType)){
            if(!TextUtils.isEmpty(logId)){
                checkRedEnvelopeDetail();
            }
        }else{
            if(!TextUtils.isEmpty(logId)){
                checkPrivateRedEnvelopeDetail();
            }
        }


        binding.rv.setLayoutManager(new LinearLayoutManager(this));
        receiveRecordAdapter = new ReceiveRecordAdapter(this);
        binding.rv.setAdapter(receiveRecordAdapter);
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.goBack.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.titleRightText.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            // TODO: title_right_text 클릭 처리
        });
    }


    /**
     * 查看群聊红包状态详情
     */
    private void checkRedEnvelopeDetail(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().checkRedEnvelopeDetail(chatType,logId,ShareUtils.getString(mContext,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<CheckRedpackageBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<CheckRedpackageBean> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            if(baseInfo.getData().getRedPackets().getUid().equals(ShareUtils.getString(mContext,"userId",""))){
                                GlideUtils.groupHead(mContext,ShareUtils.getString(mContext,"headimgurl",""),binding.head);
                                binding.name.setText(ShareUtils.getString(mContext,"nickname",""));
                            }else{
                                String user[] = GlobalVariable.getFriendInfo(baseInfo.getData().getRedPackets().getUid());
                                if(user != null && user.length > 0){
                                    Glide.with(mContext)
                                            .load(user[0])
                                            .into(binding.head);
                                    GlideUtils.groupHead(mContext,user[0],binding.head);
                                    binding.name.setText(user[1]);
                                }
                            }
                            if(TextUtils.isEmpty(baseInfo.getData().getRedPackets().getMessage())){
                                binding.remark.setText(getResources().getString(R.string.send_redpackets_remark));
                            }else{
                                binding.remark.setText(baseInfo.getData().getRedPackets().getMessage());
                            }
                            binding.amount.setText(baseInfo.getData().getRedPackets().getAmount());
                            if("expire".equals(baseInfo.getData().getRedPackets().getStatus())){
                                binding.showAmount.setVisibility(View.INVISIBLE);
                                binding.tip.setText(getResources().getString(R.string.red_packets_expire));
                            }else if("wait".equals(baseInfo.getData().getRedPackets().getStatus())){
                                binding.showAmount.setVisibility(View.VISIBLE);
                                binding.tip.setText(getResources().getString(R.string.red_packets_wait));
                            }else if("receive".equals(baseInfo.getData().getRedPackets().getStatus())){
                                binding.showAmount.setVisibility(View.VISIBLE);
                                binding.tip.setText(getResources().getString(R.string.red_packets_receive));
                            }
                            if(baseInfo.getData().getUsers() !=null && baseInfo.getData().getUsers().size()>0){
                                receiveRecordAdapter.addData(baseInfo.getData().getUsers());
                            }

                            if(baseInfo.getData().getUsers().size() == baseInfo.getData().getRedPackets().getNum()){
                                binding.redPackageNumber.setText(baseInfo.getData().getRedPackets().getNum()+getResources().getString(R.string.red_envelopes_num)+baseInfo.getData().getRedPackets().getAmount()+getResources().getString(R.string.integral));
                            }else{
                                binding.redPackageNumber.setText(baseInfo.getData().getUsers().size()+"/"+baseInfo.getData().getRedPackets().getNum()+getResources().getString(R.string.red_envelopes_num)+baseInfo.getData().getRedPackets().getAmount()+getResources().getString(R.string.integral));
                            }
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(RedPackageDetailsActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }


    /**
     * 查看单聊红包状态详情
     */
    private void checkPrivateRedEnvelopeDetail(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().checkPrivateRedEnvelopeDetail(chatType,logId,ShareUtils.getString(mContext,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<CheckPrivateRedpackageBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<CheckPrivateRedpackageBean> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            GlideUtils.groupHead(RedPackageDetailsActivity.this,baseInfo.getData().getHeadUrl(),binding.head);
                            binding.name.setText(baseInfo.getData().getNickname());
                            if(TextUtils.isEmpty(baseInfo.getData().getRedPackets().getMessage())){
                                binding.remark.setText(getResources().getString(R.string.send_redpackets_remark));
                            }else{
                                binding.remark.setText(baseInfo.getData().getRedPackets().getMessage());
                            }
                            binding.amount.setText(baseInfo.getData().getRedPackets().getAmount());
                            if("expire".equals(baseInfo.getData().getRedPackets().getStatus())){
                                binding.showAmount.setVisibility(View.INVISIBLE);
                                binding.tip.setText(getResources().getString(R.string.red_packets_expire));
                            }else if("wait".equals(baseInfo.getData().getRedPackets().getStatus())){
                                binding.showAmount.setVisibility(View.VISIBLE);
                                binding.tip.setText(getResources().getString(R.string.red_packets_wait));
                            }else if("receive".equals(baseInfo.getData().getRedPackets().getStatus())){
                                binding.showAmount.setVisibility(View.VISIBLE);
                                binding.tip.setText(getResources().getString(R.string.red_packets_receive));
                            }
                        }

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(RedPackageDetailsActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
