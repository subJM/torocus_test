package com.torocus23.activitys;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.network.RetrofitManager;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityChangeLanguageBinding;

/**
 * 多语言
 */
public class ChangeLanguageActivity extends BaseActivity {
    private ActivityChangeLanguageBinding binding;
    private int type = 1;
    private String language;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityChangeLanguageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.titleRight.setText(getResources().getString(R.string.save));
        language = ShareUtils.getString(this,"language","ko_KR");
        if(TextUtils.isEmpty(language)){
        }else{
            if(language.equals("zh_CN")){
                type = 1;
            }else if(language.equals("en_US")){
                type = 2;
            }else if(language.equals("ko_KR")){
                type = 3;
            }else{
                type = 3;
            }
            selectLanguage(type);
        }
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
        
        binding.titleLayout.titleRight.setOnClickListener(v -> changeLanguage(language));
        
        binding.chineseLayout.setOnClickListener(v -> {
            type = 1;
            selectLanguage(type);
        });
        
        binding.englishLayout.setOnClickListener(v -> {
            type = 2;
            selectLanguage(type);
        });
        
        binding.koreanLayout.setOnClickListener(v -> {
            type = 3;
            selectLanguage(type);
        });
    }

    public void selectLanguage(int index){
        binding.iconChinese.setVisibility(View.GONE);
        binding.iconEnglish.setVisibility(View.GONE);
        binding.iconKorean.setVisibility(View.GONE);
        switch (index){
            case 1:
                language = "zh_CN";
                binding.iconChinese.setVisibility(View.VISIBLE);
                break;
            case 2:
                language = "en_US";
                binding.iconEnglish.setVisibility(View.VISIBLE);
                break;
            case 3:
                language = "ko_KR";
                binding.iconKorean.setVisibility(View.VISIBLE);
                break;
        }
    }


    /**
     * 如果是7.0以下，我们需要调用changeAppLanguage方法，
     * 如果是7.0及以上系统，直接把我们想要切换的语言类型保存在SharedPreferences中即可
     * 然后重新启动MainActivity
     * @param language
     */
    private void changeLanguage(String language) {
        RetrofitManager.clear();
        ShareUtils.putString(this,"language",language);
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);

    }
}
