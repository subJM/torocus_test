package com.torocus23.im.activitys;

import android.widget.LinearLayout;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.model.OddsBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityOddsBinding;
import com.torocus23.util.FastClickUtils;

/**
 * 红包赔率详情
 */
public class OddsActivity extends BaseActivity {
    private ActivityOddsBinding binding;
    private String chatId;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityOddsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.red_package_odds));
        chatId = getIntent().getStringExtra("chatId");
        setupClickListeners();
        getData();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
    }
    private void getData(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().getOdds(chatId, ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<OddsBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<OddsBean> baseInfo) {
                        if(baseInfo.getData() != null){
                            binding.tvThunderName.setText(baseInfo.getData().getThunNum()+getResources().getString(R.string.package_set));
                            binding.tvOdds.setText(getResources().getString(R.string.odds) + baseInfo.getData().getOdds() + getResources().getString(R.string.times));
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if (code == 401) {
                            LogoutUtils.logout(OddsActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
