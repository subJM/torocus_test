package com.torocus23.activitys;

import android.graphics.Color;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.adapter.MyGameAdapter;
import com.torocus23.adapter.SguoAdapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.model.MyGameBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import java.util.List;
import com.torocus23.databinding.ActivityMyGameBinding;

/**
 * 我的游戏
 */
public class MyGameActivity extends BaseActivity {
    private ActivityMyGameBinding binding;

    private MyGameAdapter adapter;
    private SguoAdapter sguoAdapter;
    private LinearLayoutManager layoutManager;
    private String gameName = "slot";
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityMyGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.my_game));

        layoutManager = new LinearLayoutManager(this);
        binding.rv.setLayoutManager(layoutManager);
        adapter = new MyGameAdapter(this);
        binding.rv.setAdapter(adapter);
        getSlotRecord();
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.tvXxl.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            gameName = "xxl";
            selectTab();
        });
        
        binding.tvElsfk.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            gameName = "elsfk";
            selectTab();
        });
        
        binding.tvSlot.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            gameName = "slot";
            selectTab();
        });
        
        binding.tvNc.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            gameName = "nc";
            selectTab();
        });
        
        binding.tvSg.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            gameName = "sg";
            selectTab();
        });
    }

    private void selectTab(){
        adapter.clearData();
        binding.tvXxl.setTextColor(Color.parseColor("#2F2F2F"));
        binding.tvElsfk.setTextColor(Color.parseColor("#2F2F2F"));
        binding.tvSg.setTextColor(Color.parseColor("#2F2F2F"));
        binding.tvSlot.setTextColor(Color.parseColor("#2F2F2F"));
        binding.tvNc.setTextColor(Color.parseColor("#2F2F2F"));

        binding.ivXxl.setVisibility(View.GONE);
        binding.ivElsfk.setVisibility(View.GONE);
        binding.ivSg.setVisibility(View.INVISIBLE);
        binding.ivSlot.setVisibility(View.INVISIBLE);
        binding.ivNc.setVisibility(View.INVISIBLE);

        switch (gameName){
            case "slot":
                binding.tvSlot.setTextColor(Color.parseColor("#ff6720"));
                binding.ivSlot.setVisibility(View.VISIBLE);
                getSlotRecord();
                break;
            case "nc":
                binding.tvNc.setTextColor(Color.parseColor("#ff6720"));
                binding.ivNc.setVisibility(View.VISIBLE);
                getData();
                break;
            case "xxl":
                binding.tvXxl.setTextColor(Color.parseColor("#ff6720"));
                binding.ivXxl.setVisibility(View.VISIBLE);
                getData();
                break;
            case "elsfk":
                binding.tvElsfk.setTextColor(Color.parseColor("#ff6720"));
                binding.ivElsfk.setVisibility(View.VISIBLE);
                getData();
                break;
            case "sg":
                binding.tvSg.setTextColor(Color.parseColor("#ff6720"));
                binding.ivSg.setVisibility(View.VISIBLE);
                getSguoRecord();
                break;
        }
    }



    private void getData(){
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getGameRecord(gameName,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<List<MyGameBean>>(this) {
                    @Override
                    public void onSuccess(BaseInfo<List<MyGameBean>> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            hideLoading();
                            adapter.addData(baseInfo.getData(),"");
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(MyGameActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }

                    }
                });
    }

    private void getOutGameRecord(){
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getOutGameRecord(ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<List<MyGameBean>>(this) {
                    @Override
                    public void onSuccess(BaseInfo<List<MyGameBean>> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            hideLoading();
                            adapter.addData(baseInfo.getData(), "");
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(MyGameActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }

                    }
                });
    }


    private void getSguoRecord(){
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getSguoRecord("33",ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<List<MyGameBean>>(this) {
                    @Override
                    public void onSuccess(BaseInfo<List<MyGameBean>> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            hideLoading();
                            adapter.addData(baseInfo.getData(),"sg");
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(MyGameActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }

                    }
                });
    }

    private void getSlotRecord(){
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getSlotRecord("2022033117138888",ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<List<MyGameBean>>(this) {
                    @Override
                    public void onSuccess(BaseInfo<List<MyGameBean>> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            hideLoading();
                            adapter.addData(baseInfo.getData(),"slot");
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(MyGameActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }

                    }
                });
    }


}
