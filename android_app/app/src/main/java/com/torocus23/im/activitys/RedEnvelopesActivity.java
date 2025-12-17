package com.torocus23.im.activitys;

import android.text.Editable;
import android.text.Html;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.dialog.ThunderDailog;
import com.torocus23.im.Constants;
import com.torocus23.im.model.SendGroupRedPacketsBean;
import com.torocus23.im.model.SendMessage;
import com.torocus23.im.model.SendPrivateRedPacketsBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.im.model.SendGroupRedPackets;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.view.paypassword.PayOrderFragment;
import com.torocus23.view.paypassword.PayPassWordView;

import org.greenrobot.eventbus.EventBus;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import com.torocus23.databinding.ActivitySendRedEnvelopesBinding;

/**
 * 发红包
 */
public class RedEnvelopesActivity extends BaseActivity implements PayPassWordView.InputCallBack{
    private ActivitySendRedEnvelopesBinding binding;
    private String chatType, chatId, redType,userId,odds;
    private boolean sitchRedType;
    PayOrderFragment fragment;
    private SendGroupRedPacketsBean sendGroupRedPacketsBean;
    private  SendPrivateRedPacketsBean sendPrivateRedPacketsBean;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivitySendRedEnvelopesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.send_red_envelopes));
        userId = ShareUtils.getString(this,"userId","");
        chatType = getIntent().getStringExtra("chatType");
        chatId = getIntent().getStringExtra("chatId");
        redType = getIntent().getStringExtra("redEnvelops");
        String html = getResources().getString(R.string.luck_envelopes) +"<font color='#2C93FF'>"+getResources().getString(R.string.normal_red_envelopes)+" </font>";
        binding.tvRedType.setText(Html.fromHtml(html));
        if (chatType.equals(Constants.SINGLE_CHAT)) {
            sendPrivateRedPacketsBean = new SendPrivateRedPacketsBean();
            binding.thunderValueLayout.setVisibility(View.GONE);
            binding.buriedMineTip.setVisibility(View.GONE);
            binding.tvRedType.setVisibility(View.GONE);
            binding.unitLayout.setVisibility(View.GONE);
            binding.tvRedTime.setText(getResources().getString(R.string.refund_24h));
        } else {
            sendGroupRedPacketsBean = new SendGroupRedPacketsBean();
            if (redType.equals("luck")) {
                binding.thunderValueLayout.setVisibility(View.GONE);
                binding.buriedMineTip.setVisibility(View.GONE);
                binding.tvRedTime.setText(getResources().getString(R.string.refund_24h));
                binding.tvRedType.setVisibility(View.VISIBLE);
            } else {
                odds = getIntent().getStringExtra("odds");
                binding.thunderValueLayout.setVisibility(View.VISIBLE);
                binding.buriedMineTip.setVisibility(View.GONE);
                binding.tvRedType.setVisibility(View.GONE);
                binding.tvRedTime.setText(getResources().getString(R.string.refund_half));
            }

        }


        binding.etIntegral.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                //删除.后面超过两位的数字
                if (s.toString().contains(".")) {
                    if (s.length() - 1 - s.toString().indexOf(".") > 2) {
                        s = s.toString().subSequence(0,
                                s.toString().indexOf(".") + 3);
                        binding.etIntegral.setText(s);
                        binding.etIntegral.setSelection(s.length());
                    }
                }

                //如果.在起始位置,则起始位置自动补0
                if (s.toString().trim().equals(".")) {
                    s = "0" + s;
                    binding.etIntegral.setText(s);
                    binding.etIntegral.setSelection(2);
                }

                //如果起始位置为0并且第二位跟的不是".",则无法后续输入
                if (s.toString().startsWith("0")
                        && s.toString().trim().length() > 1) {
                    if (!s.toString().substring(1, 2).equals(".")) {
                        binding.etIntegral.setText(s.subSequence(0, 1));
                        binding.etIntegral.setSelection(1);
                        return;
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (TextUtils.isEmpty(s.toString())) {
                    binding.tvRedPackageValue.setText("0.00");
                } else {
                    if (s.toString().trim().equals(".") || s.toString().trim().equals("0.")) {
                        binding.tvRedPackageValue.setText("0.00");
                    }else {
                        BigDecimal bigDecimal = new BigDecimal(s.toString()).setScale(2, BigDecimal.ROUND_DOWN);
                        DecimalFormat df = new DecimalFormat("#0.00");
                        binding.tvRedPackageValue.setText(df.format(bigDecimal.doubleValue()));
                    }
                }

            }
        });
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.tvRedType.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(sitchRedType){
                redType = "luck";
                String html = getResources().getString(R.string.luck_envelopes) +"<font color='#2C93FF'>"+getResources().getString(R.string.normal_red_envelopes)+" </font>";
                binding.tvRedType.setText(Html.fromHtml(html));
                sitchRedType = false;
            }else{
                redType = "ordinary";
                String html = getResources().getString(R.string.normal_envelopes) +"<font color='#2C93FF'>"+getResources().getString(R.string.luck_red_envelopes)+" </font>";
                binding.tvRedType.setText(Html.fromHtml(html));
                sitchRedType = true;
            }
        });
        
        binding.thunderValueLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            ThunderDailog.Builder builderThunder = new ThunderDailog.Builder(this, binding.tvThunderValue.getText().toString().trim());
            builderThunder.create().show();
            builderThunder.setOnClickListener(new ThunderDailog.Builder.OnClickListeners() {
                @Override
                public void setOnClick(String num) {
                    binding.tvThunderValue.setText(num);
                    binding.buriedMineTip.setText(getResources().getString(R.string.odds_tip)+odds+getResources().getString(R.string.times));
                }
            });
        });
        
        binding.sure.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(chatType.equals(Constants.GROUP_CHAT)){
                if(TextUtils.isEmpty(binding.etIntegral.getText().toString().trim())){
                        showShortToast(getResources().getString(R.string.please_intput_integral));
                        return;
                    }else if(TextUtils.isEmpty(binding.redNumberEt.getText().toString().trim())){
                        showShortToast(getResources().getString(R.string.please_intput_red_num));
                        return;
                    }
                    if("thunder".equals(redType)){
                        if(TextUtils.isEmpty(binding.tvThunderValue.getText().toString().trim())){
                            showShortToast(getResources().getString(R.string.please_set_thunder_value));
                            return;
                        }
                    }
                    sendGroupRedPacketsBean.setGroupId(chatId);
                    sendGroupRedPacketsBean.setMsgType(Constants.GROUP_CHAT);
                    sendGroupRedPacketsBean.setRedPacketsAmount(binding.etIntegral.getText().toString().trim());
                    sendGroupRedPacketsBean.setRedPacketsType(redType);
                    sendGroupRedPacketsBean.setMsg(binding.etRemark.getText().toString().trim());
                    sendGroupRedPacketsBean.setSenderId(userId);
                    sendGroupRedPacketsBean.setRedPacketsNum(binding.redNumberEt.getText().toString().trim());
                    if("thunder".equals(redType)){
                        sendGroupRedPacketsBean.setThunderValues(binding.tvThunderValue.getText().toString().trim());
                        sendGroupRedPacketsBean.setRedPacketsOdds(odds);
                    }else{
                        sendGroupRedPacketsBean.setThunderValues(null);
                        sendGroupRedPacketsBean.setRedPacketsOdds(null);
                    }

                    fragment = new PayOrderFragment();
                    fragment.setPaySuccessCallBack(this);//设置回调
                    fragment.show(getSupportFragmentManager(), "Pay");
                }else{
                    //发单聊红包
                    if(TextUtils.isEmpty(binding.etIntegral.getText().toString().trim())){
                        showShortToast(getResources().getString(R.string.please_intput_integral));
                        return;
                    }
                    sendPrivateRedPacketsBean.setRedPacketsAmount(binding.etIntegral.getText().toString().trim());
                    sendPrivateRedPacketsBean.setMsg(binding.etRemark.getText().toString().trim());
                    sendPrivateRedPacketsBean.setMsgType(Constants.SINGLE_CHAT);
                    sendPrivateRedPacketsBean.setRecipientId(chatId);
                    sendPrivateRedPacketsBean.setSenderId(userId);
                    fragment = new PayOrderFragment();
                    fragment.setPaySuccessCallBack(this);//设置回调
                    fragment.show(getSupportFragmentManager(), "Pay");
                }
        });
    }

    /**
     * 发单聊红包
     * @param sendPrivateRedPacketsBean
     */
    private void sendSingle(SendPrivateRedPacketsBean sendPrivateRedPacketsBean){
        RetrofitManager.getApiService().sendPrivateRedPackets(sendPrivateRedPacketsBean,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<SendGroupRedPackets>(this) {
                    @Override
                    public void onSuccess(BaseInfo<SendGroupRedPackets> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            SendMessage sendMessage = new SendMessage();
                            sendMessage.setType(Constants.SINGLE_CHAT);
                            SendMessage.DataBean sd = new SendMessage.DataBean();
                            sd.setMsgType(Constants.CHAT_RED_PACKETS);
                            sd.setMsgId(baseInfo.getData().getMsgId());
                            sd.setMsg(sendPrivateRedPacketsBean.getMsg());
                            sd.setRuid(sendPrivateRedPacketsBean.getRecipientId());
                            sd.setUid(sendPrivateRedPacketsBean.getSenderId());
                            sd.setRedPacketsAmount(sendPrivateRedPacketsBean.getRedPacketsAmount());
                            sd.setRedPacketId(baseInfo.getData().getRedPackets().getId());
                            sendMessage.setData(sd);
                            EventBus.getDefault().post(sendMessage);
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(RedEnvelopesActivity.this);
                        }else{
                         showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 发群聊红包
     * @param sendGroupRedPacketsBean
     */
    private void sendGroup(SendGroupRedPacketsBean sendGroupRedPacketsBean){
        RetrofitManager.getApiService().sendGroupRedPackets(sendGroupRedPacketsBean,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<SendGroupRedPackets>(this) {
                    @Override
                    public void onSuccess(BaseInfo<SendGroupRedPackets> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            SendMessage sendMessage = new SendMessage();
                            sendMessage.setType(Constants.GROUP_CHAT);
                            SendMessage.DataBean sd = new SendMessage.DataBean();
                            sd.setMsgType(Constants.CHAT_RED_PACKETS);
                            sd.setMsgId(baseInfo.getData().getMsgId());
                            sd.setGroupId(sendGroupRedPacketsBean.getGroupId());
                            sd.setMsg(sendGroupRedPacketsBean.getMsg());
                            sd.setRedPacketsNum(sendGroupRedPacketsBean.getRedPacketsNum());
                            sd.setRedPacketsAmount(sendGroupRedPacketsBean.getRedPacketsAmount());
                            sd.setRedPacketId(baseInfo.getData().getRedPackets().getId());
                            if("thunder".equals(sendGroupRedPacketsBean.getRedPacketsType())){
                                sendGroupRedPacketsBean.setThunderValues(sendGroupRedPacketsBean.getThunderValues());
                                sendGroupRedPacketsBean.setRedPacketsOdds(sendGroupRedPacketsBean.getRedPacketsOdds());
                            }else{
                                sendGroupRedPacketsBean.setThunderValues(null);
                                sendGroupRedPacketsBean.setRedPacketsOdds(null);
                            }
                            sendMessage.setData(sd);
                            EventBus.getDefault().post(sendMessage);
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(RedEnvelopesActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 校验密码
     * @param pwd
     */
    private void checkPwd(String pwd){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().checkPwd(pwd,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        fragment.dismiss();
                        if(chatType.equals(Constants.SINGLE_CHAT)) {
                            sendSingle(sendPrivateRedPacketsBean);
                        }else{
                            sendGroup(sendGroupRedPacketsBean);
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        fragment.dismiss();
                        if(code == 401){
                            LogoutUtils.logout(RedEnvelopesActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    @Override
    public void onInputFinish(String result) {
        checkPwd(result);
    }
}
