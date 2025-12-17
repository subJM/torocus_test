package com.torocus23.activitys.fragment;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.zxing.activity.CaptureActivity;
import com.torocus23.R;
import com.torocus23.activitys.AddFriendActivity;
import com.torocus23.activitys.FriendInfoActivity;
import com.torocus23.activitys.SearchUserActivity;
import com.torocus23.adapter.ChatRecordAdapter;
import com.torocus23.base.BaseFragment;
import com.torocus23.base.Constant;
import com.torocus23.dialog.MorePopWindow;
import com.torocus23.event.MsgFragmentEvent;
import com.torocus23.event.UnReadMsgEvent;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.activitys.CreateGroupActivity;
import com.torocus23.im.event.IMMsgEvent;
import com.torocus23.im.model.ChatRecord;
import com.torocus23.im.model.GroupBean;
import com.torocus23.im.utils.ChatRecordUtils;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.Contact;
import com.torocus23.model.FriendBean;
import com.torocus23.model.NoticeBean;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.StartQrCode;
import com.torocus23.view.MarqueeTextView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.FragmentMsgBinding;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import static android.app.Activity.RESULT_OK;

public class MsgFragment extends BaseFragment {
    private FragmentMsgBinding binding;

    private ChatRecordAdapter adapter;
    private List<ChatRecord> mList = new ArrayList<>();
    private ChatRecordUtils chatRecordUtils;
    
    // 무한 호출 방지를 위한 플래그
    private boolean isGetFriendListLoading = false;
    private boolean isGetGroupListLoading = false;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMsgBinding.inflate(inflater, container, false);
        mContext = this;
        return binding.getRoot();
    }

    @Override
    public void initData() {
        EventBus.getDefault().register(this);
        chatRecordUtils = new ChatRecordUtils(getContext());
        binding.rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ChatRecordAdapter(getContext());
        binding.rv.setAdapter(adapter);

        getFriendList();
        getNotice();
        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary);

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getFriendList();
            }
        });

        adapter.setonItemClickListener(new ChatRecordAdapter.onItemClickListener() {
            @Override
            public void onDelete(View view, int position, ChatRecord data) {
                if(Constants.SINGLE_CHAT.equals(data.getType())){
                    deletePrivateMsg(data.getChatId());
                }else{
                    deleteGroupMsg(data.getChatId().replace("GROUP",""));
                }
            }
        });

    }

    private void deletePrivateMsg(String id){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().deletePrivateMsg(id,ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<Object>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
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

    private void deleteGroupMsg(String id){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().deleteGroupMsg(id,ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<Object>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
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

    private void getNotice(){
        RetrofitManager.getApiService().getNotice(ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<NoticeBean>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<NoticeBean> baseInfo) {
                        if(baseInfo.getData() != null && baseInfo.getData().getContent() != null && !baseInfo.getData().getContent().trim().isEmpty()){
                            binding.tvNotice.setText(baseInfo.getData().getContent());
                            binding.tvNotice.setVisibility(View.VISIBLE);
                        } else {
                            binding.tvNotice.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        showShortToast(errorMsg);
                    }
                });
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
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
                    startActivity(new Intent(getActivity(), AddFriendActivity.class));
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
     * 获取好友列表
     */
    private void getFriendList(){
        // 중복 호출 방지
        if (isGetFriendListLoading) {
            android.util.Log.w("MsgFragment", "getFriendList() already in progress, skipping");
            return;
        }
        
        isGetFriendListLoading = true;
//        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getFriendList(ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<List<Contact>>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<List<Contact>> baseInfo) {
                        isGetFriendListLoading = false;
                        binding.refreshLayout.setRefreshing(false);
                        hideLoading();
                         if(baseInfo.getData() != null && baseInfo.getData().size() > 0){
                             GlobalVariable.ContactsList.clear();
                             GlobalVariable.ContactsList.addAll(baseInfo.getData());
                         }
                         getGroupList();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        isGetFriendListLoading = false;
                        hideLoading();
                        binding.refreshLayout.setRefreshing(false);
                        if(code == 401){
                            LogoutUtils.logout(getContext());
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 获取群列表
     */
    private void getGroupList(){
        // 중복 호출 방지
        if (isGetGroupListLoading) {
            android.util.Log.w("MsgFragment", "getGroupList() already in progress, skipping");
            return;
        }
        
        isGetGroupListLoading = true;
//        showLoading(getResources().getString(R.string.loading));
        ApiService mApiService = RetrofitManager.getApiService();
        mApiService.getGroupList(ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<List<GroupBean>>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<List<GroupBean>> baseInfo) {
                        isGetGroupListLoading = false;
                        if(baseInfo.getData() != null && baseInfo.getData().size() >0){
                            GlobalVariable.groupBean.clear();
                            GlobalVariable.groupBean.addAll(baseInfo.getData());
                        }
                        mList = chatRecordUtils.queryUserChatList();
                        GlobalVariable.unReadMsg = 0;
                        for(ChatRecord c : mList){
                            GlobalVariable.unReadMsg += c.getUnReadMsgNum();
                        }
                        adapter.addData(mList);
                        EventBus.getDefault().post(new UnReadMsgEvent(GlobalVariable.unReadMsg));
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        isGetGroupListLoading = false;
                        hideLoading();
                        if(401 == code ){
                            LogoutUtils.logout(getContext());
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onRefresh(MsgFragmentEvent event){
        if(event != null){
            mList = chatRecordUtils.queryUserChatList();
            if(event.getType() == 1){
                getFriendList();
            }else{
                GlobalVariable.unReadMsg = 0;
                for(ChatRecord c : mList){
                    GlobalVariable.unReadMsg += c.getUnReadMsgNum();
                }
                adapter.addData(mList);
                EventBus.getDefault().post(new UnReadMsgEvent(GlobalVariable.unReadMsg));
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void refresh(IMMsgEvent event){
        if(event != null){
            getFriendList();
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
                    // 被禁止授权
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
                            intent.putExtra("isAdd",true);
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
