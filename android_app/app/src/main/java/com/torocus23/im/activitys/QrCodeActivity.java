package com.torocus23.im.activitys;

import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.zxing.util.QRCodeUtil;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.im.Constants;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.SavePhoto;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityQrcodeBinding;

/**
 * 二维码
 */
public class QrCodeActivity extends BaseActivity {
    private ActivityQrcodeBinding binding;
    private Bitmap qrCodeBitmap;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityQrcodeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        if(Constants.SINGLE_CHAT.equals(getIntent().getStringExtra("chatType"))){
            binding.titleLayout.title.setText(getResources().getString(R.string.group_qr));
            GlideUtils.rectangleImg(this, ShareUtils.getString(this,"headimgurl",""),binding.head);
        }else{
            binding.titleLayout.title.setText(getResources().getString(R.string.my_qr_code));
            GlideUtils.rectangleImg(this, "",binding.head);
        }
        binding.name.setText(getIntent().getStringExtra("name"));
        String id = getIntent().getStringExtra("chatId");
        if(!TextUtils.isEmpty(id)){
            generateCode(id);
        }
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.save.setOnClickListener(v -> {
            if(FastClickUtils.isFastClick()) return;
            //保存二维码
            try {
                showLoading("");
                String[] PERMISSIONS = {
                        "android.permission.READ_EXTERNAL_STORAGE",
                        "android.permission.WRITE_EXTERNAL_STORAGE"};
                //检测是否有写的权限
                int permission = ContextCompat.checkSelfPermission(this,
                        "android.permission.WRITE_EXTERNAL_STORAGE");
                if (permission != PackageManager.PERMISSION_GRANTED) {
                    // 没有写的权限，去申请写的权限，会弹出对话框
                    ActivityCompat.requestPermissions(this, PERMISSIONS, 1);
                }
                //创建savephoto类保存图片
                SavePhoto savePhoto = new SavePhoto(this);
                savePhoto.saveBitmap(qrCodeBitmap);
                hideLoading();
            }catch (Exception e){
                hideLoading();
                e.printStackTrace();
            }
        });
    }

    /**
     * 生成二维码
     */
    private void generateCode(String id){
        qrCodeBitmap = QRCodeUtil.createQRCodeBitmap(id, 200, 200, "UTF-8",
                "", "0", Color.BLACK, Color.WHITE, null, 0.2F, null);
        binding.qrcodePictrue.setImageBitmap(qrCodeBitmap);
    }

    /**
     * 将RelativeLayout中的内容保存为Bitmap
     * @param v
     * @return
     */
    public static Bitmap getCacheBitmapFromView(View v) {
        Bitmap bitmap = Bitmap.createBitmap(v.getWidth(), v.getHeight(),
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        v.draw(canvas);
        return bitmap;
    }
}
