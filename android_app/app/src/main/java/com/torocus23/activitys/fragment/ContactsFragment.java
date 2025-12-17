package com.torocus23.activitys.fragment;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.zxing.activity.CaptureActivity;
import com.torocus23.R;
import com.torocus23.activitys.AddFriendActivity;
import com.torocus23.activitys.FriendInfoActivity;
import com.torocus23.activitys.SearchUserActivity;
import com.torocus23.adapter.ContactAdapter;
import com.torocus23.base.BaseFragment;
import com.torocus23.base.Constant;
import com.torocus23.dialog.MorePopWindow;
import com.torocus23.event.AddEvent;
import com.torocus23.event.ContactEvent;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.activitys.CreateGroupActivity;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.Contact;
import com.torocus23.model.FriendBean;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.StartQrCode;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.FragmentContactsBinding;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.Nullable;

import static android.app.Activity.RESULT_OK;

public class ContactsFragment extends BaseFragment{
    private FragmentContactsBinding binding;

    private ContactAdapter adapter;
    private LinearLayoutManager layoutManager;
    private List<Contact> mList = new ArrayList<>();
    private int num;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentContactsBinding.inflate(inflater, container, false);
        mContext = this;
        return binding.getRoot();
    }

    @Override
    public void initData() {
        EventBus.getDefault().register(this);
        layoutManager = new LinearLayoutManager(getContext());
        binding.contactsRv.setLayoutManager(layoutManager);
        adapter = new ContactAdapter(getContext());
        binding.contactsRv.setAdapter(adapter);
        getAddNum();
        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary);

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getFriendList();
            }
        });
        binding.contactsRv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                int lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();
                if (lastVisibleItemPosition + 1 == adapter.getItemCount()) {
                    Log.d("test", "loading executed");

                    boolean isRefreshing = binding.refreshLayout.isRefreshing();
                    if (isRefreshing) {

                        return;
                    }

                }
            }
        });
        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.add.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            MorePopWindow morePopWindow = new MorePopWindow(getContext());
            morePopWindow.showPopupWindow(binding.add);
            morePopWindow.setOnClick(new MorePopWindow.OnPopWindowItemClickListener() {
                @Override
                public void onCreateGroupClick() {
                    startActivity(new Intent(getActivity(), CreateGroupActivity.class));
                }

                @Override
                public void onAddFriendClick() {
                    startActivity(new Intent(getContext(), AddFriendActivity.class));
                }

                @Override
                public void onScanClick() {
                    if(StartQrCode.startQrCode(getContext())){
                        // 二维码扫码
                        Intent intents = new Intent(getContext(), CaptureActivity.class);
                        intents.putExtra("language",ShareUtils.getString(getContext(),"language","ko_KR"));
                        startActivityForResult(intents, Constant.REQ_QR_CODE);
                    }
                }
            });
        });

        binding.search.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(getContext(), SearchUserActivity.class));
        });
    }
    /**
     * 获取好友申请数量
     */
    private void getAddNum(){
        showLoading(getResources().getString(R.string.loading));
        ApiService mApiService = RetrofitManager.getApiService();
        mApiService.getAddNum(ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<String>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        hideLoading();
                        if(!TextUtils.isEmpty(baseInfo.getData())){
                            num = Integer.parseInt(baseInfo.getData());
                            GlobalVariable.unReadContactMsg = num;
                            EventBus.getDefault().post(new AddEvent(GlobalVariable.unReadContactMsg));
                        }
                        getFriendList();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(getContext());
                        }else{
                            // Suppress transient toast to avoid flashing "System Exception"
                            getFriendList();
                        }

                    }
                });
    }
    /**
     * 获取好友列表
     */
    private void getFriendList(){
        RetrofitManager.getApiService().getFriendList(ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<List<Contact>>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<List<Contact>> baseInfo) {
                        GlobalVariable.ContactsList.clear();
                        GlobalVariable.ContactsList.addAll(baseInfo.getData());
                        mList.clear();
                        binding.refreshLayout.setRefreshing(false);
                        mList = baseInfo.getData();
                        Contact contact2 = new Contact();
                        contact2.setNote(getResources().getString(R.string.mobile_contact));
                        mList.add(0, contact2);

                        Contact contact = new Contact();
                        contact.setNote(getResources().getString(R.string.group));
                        mList.add(0, contact);


                        Contact contact1 = new Contact();
                        contact1.setNote(getResources().getString(R.string.new_friends));
                        contact1.setNum(num);
                        mList.add(0, contact1);

                        adapter.addData(mList);
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        binding.refreshLayout.setRefreshing(false);
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(getContext());
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onRefresh(ContactEvent event){
        if(event != null){
            getAddNum();
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case Constant.REQ_PERM_CAMERA:
                // 摄像头权限申请
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 获得授权
                    if(StartQrCode.startQrCode(getContext())){
                        // 二维码扫码
                        Intent intent = new Intent(getContext(), CaptureActivity.class);
                        intent.putExtra("language",ShareUtils.getString(getContext(),"language","ko_KR"));
                        startActivityForResult(intent, Constant.REQ_QR_CODE);
                    }
                } else {
                    showShortToast(getResources().getString(R.string.permission_camera));
                }
                break;
            case Constant.REQ_PERM_EXTERNAL_STORAGE:
                // 文件读写权限申请
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 获得授权
                    if(StartQrCode.startQrCode(getContext())){
                        // 二维码扫码
                        Intent intent = new Intent(getContext(), CaptureActivity.class);
                        intent.putExtra("language",ShareUtils.getString(getContext(),"language","ko_KR"));
                        startActivityForResult(intent, 200);
                    }
                } else {
                    // 被禁止授权
                    showShortToast(getResources().getString(R.string.permission_external_storage));
                }
                break;
        }
    }
    private void searchNewFriend(String id){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().searchNewFriend(id, ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<FriendBean>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<FriendBean> baseInfo) {
                        if(baseInfo.getData() != null){
                            Intent intent = new Intent(getContext(), FriendInfoActivity.class);
                            intent.putExtra("isAdd",baseInfo.getData().getIsFriend() == 1 ? true : false);
                            intent.putExtra("friend",baseInfo.getData());
                            startActivity(intent);
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(getContext());
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //扫描结果回调
        if (requestCode == Constant.REQ_QR_CODE && resultCode == RESULT_OK) {
            Bundle bundle = data.getExtras();
            String scanResult = bundle.getString(Constant.INTENT_EXTRA_KEY_QR_SCAN);
            searchNewFriend(scanResult);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        if (binding != null) {
            binding = null;
        }
    }
}
