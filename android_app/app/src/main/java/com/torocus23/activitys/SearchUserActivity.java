package com.torocus23.activitys;

import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.adapter.SearchAdapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.SearchBean;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import java.util.List;
import com.torocus23.databinding.ActivitySearchUserBinding;

/**
 * 搜索
 */
public class SearchUserActivity extends BaseActivity {
    private ActivitySearchUserBinding binding;
    private SearchAdapter adapter;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivitySearchUserBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchAdapter(this);
        binding.rv.setAdapter(adapter);
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.goBack.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.search.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            if(!TextUtils.isEmpty(binding.etNumber.getText().toString().trim())){
                search();
            }
        });
    }

    private void search(){
        showLoading(getResources().getString(R.string.requesting));
        ApiService apiService = RetrofitManager.getApiService();
        apiService.searchOld(binding.etNumber.getText().toString().trim(), ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<List<SearchBean>>(this) {
                    @Override
                    public void onSuccess(BaseInfo<List<SearchBean>> baseInfo) {
                        if(baseInfo.getData() != null && baseInfo.getData().size() > 0){
                            binding.rv.setVisibility(View.VISIBLE);
                            adapter.addData(baseInfo.getData());
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(SearchUserActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
