package com.torocus23.im.activitys;

import android.content.Intent;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.donkingliang.imageselector.utils.ImageSelector;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.adapter.SelectPicAdapter;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.view.GridSpacingItemDecoration;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import com.torocus23.databinding.ActivityComplaintBinding;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

/**
 * 投诉
 */
public class ComplaintActivity extends BaseActivity {
    private ActivityComplaintBinding binding;
    private SelectPicAdapter adapter;
    private ArrayList<String> selected = new ArrayList<>();

    private String chatId,imgUrl;
    private int maxLength =100;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityComplaintBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.complaint));
        chatId = getIntent().getStringExtra("chatId");

        binding.etContent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if (s.toString().trim().length() > maxLength) {
                    binding.etContent.setText(s.toString().substring(0, maxLength));
                    binding.etContent.setSelection(maxLength);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });


        binding.rv.setLayoutManager(new GridLayoutManager(this,3));
        binding.rv.addItemDecoration(new GridSpacingItemDecoration(3, 15, true));
        adapter = new SelectPicAdapter(this);
        binding.rv.setAdapter(adapter);
        
        setupClickListeners();

        adapter.setOnItemClickListener(new SelectPicAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                //限数量的多选(最多9张)
                ImageSelector.builder()
                        .useCamera(true) // 设置是否使用拍照
                        .setSingle(false)  //设置是否单选
                        .setMaxSelectCount(9) // 图片的最大选择数量，小于等于0时，不限数量。
                        .setSelected(selected) // 把已选的图片传入默认选中。
                        .setLanguage(ShareUtils.getString(ComplaintActivity.this,"language","ko_KR"))
                        .start(ComplaintActivity.this, 200); // 打开相册
            }

            @Override
            public void onItemRemoveClick(int position) {
                selected.remove(position);
            }
        });
    }


    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.submit.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(selected.size()>0 || !TextUtils.isEmpty(binding.etContent.getText().toString().trim())){
                if(selected.size() > 0){
                    ArrayList uploadList = selected;
                    uploadDirFile(uploadList);
                }else{
                    complanin();
                }
            }
        });
    }

    private void complanin(){
        RetrofitManager.getApiService().complanin(chatId,binding.etContent.getText().toString().trim(),imgUrl, ShareUtils.getString(this,"sessionId",""))
            .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        finish();

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if (code == 401) {
                            LogoutUtils.logout(ComplaintActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 上传图片
     * @param path
     */
    private void uploadDirFile(ArrayList<String> path) {
        showLoading(getResources().getString(R.string.requesting));
        File file = new File(path.get(0));
        RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
        MultipartBody.Part part = MultipartBody.Part.createFormData("file", file.getName(), requestFile);
        ApiService mApiService = RetrofitManager.getApiService();
        HashMap<String, String> map = new HashMap<>();
        map.put("ruleCode","chatimg");
        mApiService.uploadFile(part,map, ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<String>(this) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        imgUrl += baseInfo.getData()+",";
                        path.remove(0);
                        if(path.size() > 0){
                            uploadDirFile(path);
                        }else{
                            imgUrl = imgUrl.substring(0,imgUrl.length()-1);
                            complanin();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        imgUrl = "";
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(ComplaintActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }




    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200) {
            if (resultCode == RESULT_OK) {
                //获取选择器返回的数据
                selected = data.getStringArrayListExtra(ImageSelector.SELECT_RESULT);
                adapter.addData(selected);
            }
        }
    }
}
