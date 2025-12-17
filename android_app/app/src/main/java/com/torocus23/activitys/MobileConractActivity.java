package com.torocus23.activitys;

import android.Manifest;
import android.content.pm.PackageManager;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.adapter.PhoneAdapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.PhoneBean;
import com.torocus23.model.TelPhoneBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.PhoneUtil;
import com.torocus23.util.ShareUtils;

import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ActivityMobileContactBinding;

/**
 * 手机联系人
 */
public class MobileConractActivity extends BaseActivity
{
  private ActivityMobileContactBinding binding;

  private PhoneAdapter adapter;
  public static List<PhoneBean> mList = new ArrayList<>();
  private String phone;

  @Override
  public int bindLayout()
  {
    return 0; // ViewBinding 사용 시 0 반환
  }
  
  @Override
  protected void onCreate(android.os.Bundle savedInstanceState) {
    binding = ActivityMobileContactBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());
    mContext = this;
    super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
  }

  @Override
  public void initData()
  {
    setStatusBar(STATUSBAR_COLOR);
    binding.titleLayout.title.setText(getResources().getString(R.string.mobile_contact));
    check();
    setupClickListeners();
  }
  
  private void setupClickListeners() {
    binding.titleLayout.back.setOnClickListener(v -> finish());
  }

  private void check()
  {
    //判断是否有权限
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED)
    {
      ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, 201);
    }
    else
    {
      initViews();
    }
  }

  private void initViews()
  {
    binding.rv.setLayoutManager(new LinearLayoutManager(this));
    adapter = new PhoneAdapter(this);
    binding.rv.setAdapter(adapter);

    PhoneUtil phoneUtil = new PhoneUtil(this);
    mList = phoneUtil.getPhoneName();
    phone = phoneUtil.getPhone();
    if (!TextUtils.isEmpty(phone))
    {
      phone();
    }
  }

  @Override
  public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults)
  {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (requestCode == 201)
    {
      initViews();
    }
    else
    {
      return;
    }
  }

  private void phone()
  {
    showLoading(getResources().getString(R.string.requesting));
    RetrofitManager.getApiService().phoneBookAddrMatch(phone, ShareUtils.getString(this, "sessionId", "")).compose(RxHelper.observableIO2Main(this)).subscribe(new BaseObserver<List<TelPhoneBean>>(this)
    {
      @Override
      public void onSuccess(BaseInfo<List<TelPhoneBean>> baseInfo)
      {
        hideLoading();
        if (baseInfo.getData() != null)
        {
          adapter.addData(baseInfo.getData());
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        hideLoading();
        if (401 == code)
        {
          LogoutUtils.logout(MobileConractActivity.this);
        }
        else
        {
          showShortToast(errorMsg);
        }
      }
    });
  }


}
