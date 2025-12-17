package com.torocus23.activitys;

import android.content.Intent;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.donkingliang.imageselector.utils.ImageSelector;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.dialog.AgeDialog;
import com.torocus23.dialog.SelectSexDialog;
import com.torocus23.dialog.SingletureDialog;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.RequstModifyUserBean;
import com.torocus23.model.UserBean;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.BaseUrl;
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
import com.torocus23.databinding.ActivityEditPersonalBinding;

/**
 * 编辑资料
 */
public class EditPersonalActivity extends BaseActivity {
    private ActivityEditPersonalBinding binding;

    private String headUrl;
    private int sex;
    private final int RESULT_CODE = 0x00000012;
    private UserBean user;
    private SelectSexDialog selectSexDialog;
    private SingletureDialog singletureDialog;
    private AgeDialog ageDialog;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityEditPersonalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState);
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.personal_info));
        user = (UserBean) getIntent().getSerializableExtra("user");
        if(user != null){
            binding.titleLayout.titleRight.setText(getResources().getString(R.string.save));
            binding.titleLayout.titleRight.setTextColor(Color.parseColor("#FD0243"));
            headUrl = user.getHeadimgurl();
            // TODO 压缩开始前调用，可以在方法内启动 loading UI
            Glide.with(mContext)
                    .load(BaseUrl.imageUrl+headUrl)
                    .error(R.mipmap.login_logo)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .apply(RequestOptions.bitmapTransform(new CircleCrop()))
                    .into(binding.ivHead);
            binding.account.setText(TextUtils.isEmpty(user.getEmail()) ? user.getPhone() : user.getEmail());
            binding.tvNickname.setText(user.getNickName());
            sex = user.getSex();
            binding.tvSex.setText(sex == 1 ? getResources().getString(R.string.male) : getResources().getString(R.string.female));
            if(user.getAge() == null){
                binding.tvAge.setText("");
            }else{
                binding.tvAge.setText(user.getAge()+"");
            }

            binding.tvSingle.setText(user.getSignature());
        }
        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> finish());
        
        binding.headLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            //单选
            ImageSelector.builder()
                    .useCamera(true) // 设置是否使用拍照
                    .setSingle(true)  //设置是否单选
                    .canPreview(true) //是否可以预览图片，默认为true
                    .setLanguage(ShareUtils.getString(this,"language","ko_KR"))
                    .start(this, RESULT_CODE); // 打开相册
        });
        
        binding.nicknameLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(this, SetNoteActivity.class);
            intent.putExtra("fid","");
            startActivityForResult(intent, 200);
        });
        
        binding.sexLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(selectSexDialog == null){
                selectSexDialog = new SelectSexDialog(this).builder();
                selectSexDialog.show();
            }else{
                selectSexDialog.show();
            }
            selectSexDialog.setOnItemClickListener(new SelectSexDialog.OntemClickListener() {
                @Override
                public void onSelect(String str, int sexs) {
                    sex = sexs;
                    binding.tvSex.setText(str);
                }
            });
        });
        
        binding.ageLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(ageDialog == null){
                ageDialog = new AgeDialog(this).builder();
                ageDialog.show();
            }else{
                ageDialog.show();
            }
            ageDialog.setOnItemClickListener(new AgeDialog.OntemClickListener() {
                @Override
                public void onSelect(String str) {
                    binding.tvAge.setText(str);
                }
            });
        });
        
        binding.singleLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(singletureDialog == null){
                singletureDialog = new SingletureDialog(this).builder();
                singletureDialog.show();
            }else{
                singletureDialog.show();
            }
            singletureDialog.setOnItemClickListener(new SingletureDialog.OntemClickListener() {
                @Override
                public void onSelect(String str) {
                    binding.tvSingle.setText(str);
                }
            });
        });
        
        binding.titleLayout.titleRight.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            modifyPersonalInfo();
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
                            LogoutUtils.logout(EditPersonalActivity.this);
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
        requstModifyUserBean.setNickName(binding.tvNickname.getText().toString().trim());
        requstModifyUserBean.setSex(sex);
        if(!TextUtils.isEmpty(binding.tvAge.getText().toString().trim())){
            requstModifyUserBean.setAge(Integer.parseInt(binding.tvAge.getText().toString().trim()));
        }else{
            requstModifyUserBean.setAge(null);
        }
        requstModifyUserBean.setSignature(TextUtils.isEmpty(binding.tvSingle.getText().toString().trim()) ? null : binding.tvSingle.getText().toString().trim());
        ApiService apiService = RetrofitManager.getApiService();
        apiService.modifyPersonalInfo(requstModifyUserBean, ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<String>(this) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        hideLoading();
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(EditPersonalActivity.this);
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
        }else if(requestCode == 200 && data != null){
            binding.tvNickname.setText(data.getStringExtra("note"));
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
                                .into(binding.ivHead);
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
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (binding != null) {
            binding = null;
        }
    }
}
