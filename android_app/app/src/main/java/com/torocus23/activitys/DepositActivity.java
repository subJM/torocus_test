package com.torocus23.activitys;

import android.content.Intent;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.torocus23.R;
import com.torocus23.adapter.DepositAdapter;
import com.torocus23.adapter.DepositAdapter.OnClickListener;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.DepositBean.ListCfgBean;

import java.util.List;
import com.torocus23.databinding.ActivityDepositBinding;

/**
 * 选择游戏押金
 */
public class DepositActivity extends BaseActivity {
    private ActivityDepositBinding binding;

    private DepositAdapter adapter;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityDepositBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.select_torocus));
        binding.rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DepositAdapter(this);
        binding.rv.setAdapter(adapter);

        adapter.addData((List<ListCfgBean>)getIntent().getSerializableExtra("data"));

        adapter.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(ListCfgBean data) {
                Intent intent = new Intent();
                intent.putExtra("data",data);
                setResult(RESULT_OK,intent);
                finish();
            }
        });
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
    }



}
