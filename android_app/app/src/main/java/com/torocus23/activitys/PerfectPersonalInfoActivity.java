package com.torocus23.activitys;

import android.content.Intent;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.donkingliang.imageselector.utils.ImageSelector;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.RequstModifyUserBean;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import top.zibin.luban.Luban;
import top.zibin.luban.OnCompressListener;
import com.torocus23.databinding.ActivityPerfectPersonalInfoBinding;


/**
 * 完善个人资料
 */
public class PerfectPersonalInfoActivity extends BaseActivity {
    private ActivityPerfectPersonalInfoBinding binding;

    private final int RESULT_CODE = 0x00000012;
    private Integer sex = null;
    private String headUrl = null;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityPerfectPersonalInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.head.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            //单选
            ImageSelector.builder()
                    .useCamera(true) // 设置是否使用拍照
                    .setSingle(true)  //设置是否单选
                    .canPreview(true) //是否可以预览图片，默认为true
                    .setLanguage(ShareUtils.getString(this,"language","ko_KR"))
                    .start(this, RESULT_CODE); // 打开相册
        });
        
        binding.maleLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            binding.maleLayout.setBackgroundResource(R.drawable.sex_sel);
            binding.femaleLayout.setBackgroundResource(R.drawable.sex_nor);
            binding.tvMale.setTextColor(getResources().getColor(R.color.white));
            binding.female.setTextColor(Color.parseColor("#C4C4C4"));
            sex = 1;
        });
        
        binding.femaleLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            binding.maleLayout.setBackgroundResource(R.drawable.sex_nor);
            binding.femaleLayout.setBackgroundResource(R.drawable.sex_sel);
            binding.tvMale.setTextColor(Color.parseColor("#C4C4C4"));
            binding.female.setTextColor(getResources().getColor(R.color.white));
            sex = 0;
        });
        
        binding.submit.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(TextUtils.isEmpty(binding.nickname.getText().toString().trim())){
                showShortToast(getResources().getString(R.string.pelase_input_nickname));
            }else if(sex == null){
                showShortToast(getResources().getString(R.string.pelase_select_sex));
            }else{
                modifyPersonalInfo();
            }
        });
    }


    /**
     *  headimg 用户头像,chatimg 聊天
     * @param path
     */
    private void uploadDirFile(String path) {
        showLoading(getResources().getString(R.string.requesting));
        File file = new File(path);
        RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
        MultipartBody.Part part = MultipartBody.Part.createFormData("file", file.getName(), requestFile);
        ApiService mApiService = RetrofitManager.getApiService();
        HashMap<String, String> map = new HashMap<>();
        map.put("ruleCode","head_img");
        mApiService.uploadFile(part,map, ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<String>(this) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        hideLoading();
                        headUrl = baseInfo.getData();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(PerfectPersonalInfoActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    private void modifyPersonalInfo(){
        showLoading(getResources().getString(R.string.requesting));
        RequstModifyUserBean requstModifyUserBean = new RequstModifyUserBean();
        requstModifyUserBean.setHeadimgurl(headUrl);
        requstModifyUserBean.setNickName(binding.nickname.getText().toString().trim());
        requstModifyUserBean.setSex(sex);
        ApiService apiService = RetrofitManager.getApiService();
        apiService.modifyPersonalInfo(requstModifyUserBean, ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<String>(this) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        hideLoading();
                        startActivity(new Intent(PerfectPersonalInfoActivity.this,MainActivity.class));
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(PerfectPersonalInfoActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RESULT_CODE && data != null) {
            //获取选择器返回的数据
            ArrayList<String> images = data.getStringArrayListExtra(ImageSelector.SELECT_RESULT);

            /**
             * 是否是来自于相机拍照的图片，
             * 只有本次调用相机拍出来的照片，返回时才为true。
             * 当为true时，图片返回的结果有且只有一张图片。
             */
            boolean isCameraImage = data.getBooleanExtra(ImageSelector.IS_CAMERA_IMAGE, false);
            compressImg(images.get(0));
        }
    }

    /**
     * 压缩图片
     * @param photos
     */
    private void compressImg (String photos){
        Luban.with(this)
                .load(photos)                                   // 传人要压缩的图片列表
                .ignoreBy(1024)                                  // 1M忽略不压缩图片的大小
//                .setTargetDir(getPath())                        // 设置压缩后文件存储位置
                .setCompressListener(new OnCompressListener() { //设置回调
                    @Override
                    public void onStart() {
                        // TODO 压缩开始前调用，可以在方法内启动 loading UI
                        Glide.with(mContext)
                                .load(photos)
                                .diskCacheStrategy(DiskCacheStrategy.NONE)
                                .apply(RequestOptions.bitmapTransform(new CircleCrop()))
                                .into(binding.head);
                    }

                    @Override
                    public void onSuccess(File file) {
                        // TODO 压缩成功后调用，返回压缩后的图片文件
                        uploadDirFile(file.getPath());
                    }

                    @Override
                    public void onError(Throwable e) {
                        // TODO 当压缩过程出现问题时调用
                        Log.e("","压缩图片失败");
                    }
                }).launch();    //启动压缩
    }

}
