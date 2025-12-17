package com.torocus23.im.activitys;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.donkingliang.imageselector.utils.ImageSelector;
import com.google.gson.Gson;
import com.torocus23.R;
import com.torocus23.activitys.FriendInfoActivity;
import com.torocus23.activitys.GameActivity;
import com.torocus23.base.BaseActivity;
import com.torocus23.dialog.GameDialog;
import com.torocus23.event.JpushEvent;
import com.torocus23.im.ChatEmotionFragment;
import com.torocus23.im.ChatGameFragment;
import com.torocus23.im.ChatRedPackageFragment;
import com.torocus23.im.ChatVoiceFragment;
import com.torocus23.im.Constants;
import com.torocus23.im.GlobalVariable;
import com.torocus23.im.adapter.ChatAdapter;
import com.torocus23.im.adapter.CommonFragmentPagerAdapter;
import com.torocus23.im.model.AttributesBean;
import com.torocus23.im.model.CheckPrivateRedpackageBean;
import com.torocus23.im.model.CheckRedpackageBean;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.im.model.MessageInfo;
import com.torocus23.im.model.MsgGameBean;
import com.torocus23.im.model.PushMessage;
import com.torocus23.im.model.SendMessage;
import com.torocus23.im.utils.ChatRecordUtils;
import com.torocus23.im.utils.GlobalOnItemClickManagerUtils;
import com.torocus23.im.widget.EmotionInputDetector;
import com.torocus23.im.widget.NoScrollViewPager;
//import com.torocus23.jpush.JpushBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.FriendBean;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.GsonUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.view.redpacket.CustomDialog;
import com.torocus23.view.redpacket.OnRedPacketDialogClickListener;
import com.torocus23.view.redpacket.RedPacketEntity;
import com.torocus23.view.redpacket.RedPacketViewHolder;
import com.torocus23.webscoket.WebSocketClient;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import top.zibin.luban.Luban;
import top.zibin.luban.OnCompressListener;
import com.torocus23.databinding.ActivityConversationBinding;

/**
 * 会话界面
 */
public class ConversationActivity extends BaseActivity {
    private ActivityConversationBinding binding;


    private EmotionInputDetector mDetector;
    private CommonFragmentPagerAdapter commonFragmentPagerAdapter;
    private ArrayList<Fragment> fragments;
    private static final int REQUEST_CODE = 0x00000011;

    private ChatAdapter chatAdapter;
    private List<MessageInfo.MsgObjBean> mList = new ArrayList<>();
    private String chatType,chatId,userId;
    private int pageNo,pageSize =20;
    private boolean isHaveData,isButtom;

    private List<MessageInfo.MsgObjBean> messageInfos = new ArrayList<>();
    private List<MessageInfo.MsgObjBean> addList = new ArrayList<>();
    private LinearLayoutManager linearLayoutManager;

    public static boolean isCurrentPasge = false;//是否在当前界面
    private  ChatRecordUtils chatRecordUtils ;
    
    // 무한 호출 방지를 위한 플래그
    private boolean isGetGroupInfoLoading = false;
    private boolean isPullGroupChatLoading = false;
    private boolean isGetFriendInfoLoading = false;
    private boolean isPullFriendChatLoading = false;

    private View mRedPacketDialogView;
    private RedPacketViewHolder mRedPacketViewHolder;
    private CustomDialog mRedPacketDialog;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityConversationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        EventBus.getDefault().register(this);

        isCurrentPasge = true;
        setStatusBar(STATUSBAR_COLOR);
        userId = ShareUtils.getString(this,"userId","");
        chatRecordUtils = new ChatRecordUtils(this);

        linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        binding.rv.setLayoutManager(linearLayoutManager);
        chatAdapter = new ChatAdapter(this);
        binding.rv.setAdapter(chatAdapter);

        chatType = getIntent().getStringExtra("chatType");
        chatId = getIntent().getStringExtra("chatId");
        
        Log.d("ConversationActivity", "initData() - chatType: " + chatType + ", chatId: " + chatId);

        // Validate required parameters
        if (chatType == null || chatType.trim().isEmpty()) {
            Log.e("ConversationActivity", "Missing chatType parameter");
            finish();
            return;
        }
        
        if (chatId == null || chatId.trim().isEmpty()) {
            Log.e("ConversationActivity", "Missing chatId parameter");
            finish();
            return;
        }
        
        // chatId가 "GROUP" 접두사를 포함하고 있는지 확인
        if (chatId.startsWith("GROUP")) {
            Log.w("ConversationActivity", "chatId contains 'GROUP' prefix, removing it: " + chatId);
            chatId = chatId.replace("GROUP", "");
            if (chatId.trim().isEmpty()) {
                Log.e("ConversationActivity", "chatId is empty after removing 'GROUP' prefix");
                finish();
                return;
            }
        }

        binding.chatTitle.titleStatus.setText(getString(R.string.direct_chat_subtitle));
        GlideUtils.circleImg(this, "", binding.chatTitle.chatAvatar);

        fragments = new ArrayList<>();
        
        // ChatVoiceFragment - 기본 Fragment, 항상 추가
        try {
            fragments.add(new ChatVoiceFragment());
        } catch (Exception e) {
            Log.e("ConversationActivity", "Error creating ChatVoiceFragment", e);
        }
        
        // ChatGameFragment - chatType, chatId 필요
        try {
            if (chatType != null && chatId != null && !chatType.trim().isEmpty() && !chatId.trim().isEmpty()) {
                fragments.add(new ChatGameFragment(chatType, chatId));
            } else {
                Log.w("ConversationActivity", "Skipping ChatGameFragment: invalid chatType or chatId");
            }
        } catch (Exception e) {
            Log.e("ConversationActivity", "Error creating ChatGameFragment", e);
            // Fragment 생성 실패해도 Activity는 계속 진행
        }
        
        // ChatRedPackageFragment - chatType, chatId 필요
        try {
            if (chatType != null && chatId != null && !chatType.trim().isEmpty() && !chatId.trim().isEmpty()) {
                fragments.add(new ChatRedPackageFragment(chatType, chatId));
            } else {
                Log.w("ConversationActivity", "Skipping ChatRedPackageFragment: invalid chatType or chatId");
            }
        } catch (Exception e) {
            Log.e("ConversationActivity", "Error creating ChatRedPackageFragment", e);
            // Fragment 생성 실패해도 Activity는 계속 진행
        }
        
        // ChatEmotionFragment - 기본 Fragment, 항상 추가
        try {
            fragments.add(new ChatEmotionFragment());
        } catch (Exception e) {
            Log.e("ConversationActivity", "Error creating ChatEmotionFragment", e);
        }
        
        // fragments 리스트가 비어있지 않은지 확인
        if (fragments.isEmpty()) {
            Log.e("ConversationActivity", "No fragments created, finishing activity");
            finish();
            return;
        }
        
        try {
            commonFragmentPagerAdapter = new CommonFragmentPagerAdapter(getSupportFragmentManager(), fragments);
            binding.chatButtom.viewpager.setAdapter(commonFragmentPagerAdapter);
            binding.chatButtom.viewpager.setCurrentItem(0);
        } catch (Exception e) {
            Log.e("ConversationActivity", "Error setting up ViewPager", e);
            // ViewPager 설정 실패해도 Activity는 계속 진행
        }

        GlobalOnItemClickManagerUtils globalOnItemClickListener = GlobalOnItemClickManagerUtils.getInstance(this);
        globalOnItemClickListener.attachToEditText(binding.chatButtom.editText);

        mDetector = EmotionInputDetector.with(this)
                .setEmotionView(binding.chatButtom.functionLayout)
                .setViewPager(binding.chatButtom.viewpager)
                .bindToContent(binding.rv)
                .bindToEditText(binding.chatButtom.editText)
                .bindToVioceButton(binding.chatButtom.functionVoiceLayout)
                .bindToRedpackageButton(binding.chatButtom.functionRedpackageLayout)
                .bindToEmotionButton(binding.chatButtom.functionEmotionLayout)
                .bindToGameButton(binding.chatButtom.functionGameLayout)
                .bindToSendButton(binding.chatButtom.emotionSend)
                .build();

        /**
         * 极光推送
         */
        handleOpenClick();
        if(TextUtils.isEmpty(chatId)){
            return;
        }
        if(chatType.equals(Constants.SINGLE_CHAT)){
            getFriendInfo();
        }else{
            binding.chatButtom.functionGameLayout.setVisibility(View.GONE);
            binding.chatTitle.rightIcon.setVisibility(View.VISIBLE);
            getGroupInfo();
        }

        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary);

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                if(isHaveData){
                    pageNo = pageSize;
                    pageSize = pageNo + 20;
                }else{
                    binding.refreshLayout.setRefreshing(false);
                    return;
                }
                if(chatType.equals(Constants.SINGLE_CHAT)){
                    pullFriendChat();
                }else{
                    pullGroupChat();
                }
            }
        });

        setupClickListeners();

        chatAdapter.setonItemClickListener(new ChatAdapter.onItemClickListener() {
            @Override
            public void onRedpackageClick(View view, int position, MessageInfo.MsgObjBean data) {

                if(Constants.SINGLE_CHAT.equals(data.getBigType())){
                    if(data.getRedPacketsPrivate() != null){
                        if(data.getPositionType() == Constants.CHAT_ITEM_TYPE_RIGHT){
                            Intent intent = new Intent(ConversationActivity.this,RedPackageDetailsActivity.class);
                            intent.putExtra("chatId",chatId);
                            intent.putExtra("logId",data.getRedPacketsPrivate().getId());
                            intent.putExtra("chatType",chatType);
                            startActivity(intent);
                        }else{
                            checkPrivateRedEnvelopeDetail(data.getRedPacketsPrivate().getId());
                        }
                    }
                }else{
                    if(data.getPositionType() == Constants.CHAT_ITEM_TYPE_RIGHT){
                        Intent intent = new Intent(ConversationActivity.this,RedPackageDetailsActivity.class);
                        intent.putExtra("chatId",chatId);
                        intent.putExtra("logId",data.getRedPacketsGroup().getId());
                        intent.putExtra("chatType",chatType);
                        startActivity(intent);
                    }else{
                        checkRedEnvelopeDetail(data.getRedPacketsGroup().getId());
                    }
                }

            }

            @Override
            public void onHeadClick(View view, int position, MessageInfo.MsgObjBean data) {
                Intent intent = new Intent(ConversationActivity.this, FriendInfoActivity.class);
                if(TextUtils.isEmpty(data.getRuid())){
                    intent.putExtra("fid",data.getUid());
                }else{
                    String fid = userId.equals(data.getRuid()) ? data.getUid() : data.getRuid();
                    intent.putExtra("fid",fid);
                }
                startActivity(intent);
                finish();

            }

            @Override
            public void onImageClick(View view, int position, MessageInfo.MsgObjBean data) {
                Boolean isLocation;
                Intent intent = new Intent(ConversationActivity.this, ImagePreviewActivity.class);
                ArrayList<String> urlList = new ArrayList<>();
                if(TextUtils.isEmpty(data.getImageUrl())){
                    urlList.add(data.getContent());
                    isLocation = false;
                }else{
                    urlList.add(data.getImageUrl());
                    isLocation = true;
                }
                intent.putStringArrayListExtra("imageList",urlList);
                intent.putExtra("isLocation", isLocation);
                intent.putExtra(Constants.START_ITEM_POSITION, 0);
                intent.putExtra(Constants.START_IAMGE_POSITION, 0);
                startActivity(intent);
            }

            @Override
            public void onLongClick(String content) {
                //获取剪贴板管理器：
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                // 创建普通字符型ClipData
                ClipData mClipData = ClipData.newPlainText("Label", content);
                // 将ClipData内容放到系统剪贴板里。
                cm.setPrimaryClip(mClipData);
                showShortToast(getResources().getString(R.string.copy_success));
            }

            @Override
            public void onGameClick(View view, int position, MessageInfo.MsgObjBean data) {
                checkGameStatus(data,position);
            }
        });


        binding.rv.addOnScrollListener(new RecyclerView.OnScrollListener(){
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if(!recyclerView.canScrollVertically(1)){
                    isButtom = true;
                }else{
                    isButtom = false;
                }
            }
        });


    }
    private void setupClickListeners() {
        binding.chatTitle.back.setOnClickListener(v -> finish());
        
        binding.chatTitle.rightIcon.setOnClickListener(v -> {
            Intent intent = new Intent(this,GroupDetailsActivity.class);
            intent.putExtra("chatId",chatId);
            startActivity(intent);
        });
        
        binding.chatButtom.functionImgLayout.setOnClickListener(v -> {
            //不限数量的多选
            ImageSelector.builder()
                    .useCamera(true) // 设置是否使用拍照
                    .setSingle(false)  //设置是否单选
                    .setMaxSelectCount(9) // 图片的最大选择数量，小于等于0时，不限数量。
                    .canPreview(true) //是否可以预览图片，默认为true
                    .setLanguage(ShareUtils.getString(this,"language","ko_KR"))
                    .start(this, REQUEST_CODE); // 打开相册
        });
    }

    /**
     * 查看游戏状态
     * @param data
     */
    private void checkGameStatus(MessageInfo.MsgObjBean data,final int position){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().checkGameStatus(data.getGameLogId(),ShareUtils.getString(mContext,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<MsgGameBean>(this) {

                    @Override
                    public void onSuccess(BaseInfo<MsgGameBean> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            if(data.getPositionType() == Constants.CHAT_ITEM_TYPE_RIGHT){
                                if(baseInfo.getData().getStatus() == 0){
                                    showShortToast(getResources().getString(R.string.wait_accept_invitation));
                                }else if(baseInfo.getData().getStatus() == 1){
                                    Intent intent = new Intent(ConversationActivity.this, GameActivity.class);
                                    intent.putExtra("type","invite");
                                    intent.putExtra("chatId",chatId);
                                    intent.putExtra("gameLogId",data.getGameLogId());
                                    intent.putExtra("myScore",baseInfo.getData().getStartUidScore());
                                    intent.putExtra("friendScore",baseInfo.getData().getRecUidScore());
                                    intent.putExtra("gameEndTime",baseInfo.getData().getEndTime());
                                    if("xxl".equals(data.getGameName())){
                                        intent.putExtra("gameName","xxl");
                                    }else{
                                        intent.putExtra("gameName","elsfk");
                                    }
                                    startActivity(intent);
                                    chatAdapter.updateGameItem(position,"right");
                                }else if(baseInfo.getData().getStatus() == 2){
                                    showShortToast(getResources().getString(R.string.friend_refused));
                                    chatAdapter.updateGameItem(position,"right");
                                }else if(baseInfo.getData().getStatus() == 3){
                                    showShortToast(getResources().getString(R.string.game_over));
                                }
                            }else{
                                if(baseInfo.getData().getStatus() == 0){
                                    GameDialog gameDialog = new GameDialog(ConversationActivity.this);
                                    gameDialog.setTitle(data.getGameName())
                                            .setGameLogId(data.getGameLogId())
                                            .setFriendId(chatId)
                                            .setDeposit(data.getDepositAmount())
                                            .builder()
                                            .show();
                                    gameDialog.setOnItemClickListener(new GameDialog.OntemClickListener() {
                                        @Override
                                        public void onAcceptClick() {
                                            if(userId.equals(baseInfo.getData().getStartUid())) {
                                                isJionGame(baseInfo.getData().getStartUidScore(), baseInfo.getData().getRecUidScore(), baseInfo.getData().getEndTime(), data.getGameName(), data.getGameLogId(), 1);
                                            }else{
                                                isJionGame(baseInfo.getData().getRecUidScore(), baseInfo.getData().getStartUidScore(), baseInfo.getData().getEndTime(), data.getGameName(), data.getGameLogId(), 1);
                                            }
                                            chatAdapter.updateGameItem(position,"left");
                                        }

                                        @Override
                                        public void onRefuseClick() {
                                            if(userId.equals(baseInfo.getData().getStartUid())) {
                                                isJionGame(baseInfo.getData().getStartUidScore(), baseInfo.getData().getRecUidScore(), baseInfo.getData().getEndTime(), data.getGameName(), data.getGameLogId(), 2);
                                            }else{
                                                isJionGame(baseInfo.getData().getRecUidScore(), baseInfo.getData().getStartUidScore(), baseInfo.getData().getEndTime(), data.getGameName(), data.getGameLogId(), 2);
                                            }
                                            chatAdapter.updateGameItem(position,"left");
                                        }
                                    });
                                }else if(baseInfo.getData().getStatus() == 1){
                                    showShortToast(getResources().getString(R.string.progressing));
                                }else if(baseInfo.getData().getStatus() == 2){
                                    showShortToast(getResources().getString(R.string.friend_refused));
                                }else if(baseInfo.getData().getStatus() == 3){
                                    showShortToast(getResources().getString(R.string.game_over));
                                }
                            }

                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(ConversationActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 是否加入游戏
     * @param gameName
     * @param gameLogId
     * @param status
     */

    private void isJionGame(String myScore,String friendScore,Long endTime,String gameName,String gameLogId,int status){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().isJionGame(gameLogId,status,ShareUtils.getString(mContext,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<MsgGameBean>(this) {

                    @Override
                    public void onSuccess(BaseInfo<MsgGameBean> baseInfo) {
                        hideLoading();
                        if (status == 2){
                            return;
                        }
                        Intent intent = new Intent(ConversationActivity.this, GameActivity.class);
                        intent.putExtra("type","invite");
                        intent.putExtra("chatId",chatId);
                        intent.putExtra("gameLogId",gameLogId);
                        intent.putExtra("myScore",baseInfo.getData().getStartUidScore());
                        intent.putExtra("friendScore","0");
                        intent.putExtra("gameEndTime",baseInfo.getData().getEndTime());
                        if("xxl".equals(gameName)){
                            intent.putExtra("gameName","xxl");
                        }else{
                            intent.putExtra("gameName","elsfk");
                        }
                        startActivity(intent);
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(ConversationActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 查看群红包状态详情
     * @param id
     */
    private void checkRedEnvelopeDetail(String id){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().checkRedEnvelopeDetail(chatType,id,ShareUtils.getString(mContext,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<CheckRedpackageBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<CheckRedpackageBean> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData().getIsReceive() == 1){
                            //IsReceivel =1 已领取
                            Intent intent = new Intent(ConversationActivity.this,RedPackageDetailsActivity.class);
                            intent.putExtra("chatId",chatId);
                            intent.putExtra("logId",baseInfo.getData().getRedPackets().getId());
                            intent.putExtra("chatType",chatType);
                            startActivity(intent);
                        }else{
                            //未领完
                            if("wait".equals(baseInfo.getData().getRedPackets().getStatus())
                                    || "partreceive".equals(baseInfo.getData().getRedPackets().getStatus())){
                                RedPacketEntity entity = new RedPacketEntity(chatType,baseInfo.getData().getRedPackets().getId(),
                                        baseInfo.getData().getRedPackets().getMessage(),
                                        baseInfo.getData().getRedPackets().getUid(),false);
                                showRedPacketDialog(entity);
                            }else if("receive".equals(baseInfo.getData().getRedPackets().getStatus())){
                                Intent intent = new Intent(ConversationActivity.this,RedPackageDetailsActivity.class);
                                intent.putExtra("chatId",baseInfo.getData().getRedPackets().getUid());
                                intent.putExtra("logId",baseInfo.getData().getRedPackets().getId());
                                intent.putExtra("chatType",chatType);
                                startActivity(intent);
                            }else if("expire".equals(baseInfo.getData().getRedPackets().getStatus())){
                                RedPacketEntity entity = new RedPacketEntity(chatType,baseInfo.getData().getRedPackets().getId(),
                                        baseInfo.getData().getRedPackets().getMessage(),
                                        baseInfo.getData().getRedPackets().getUid(),true);
                                showRedPacketDialog(entity);
                            }else if("all".equals(baseInfo.getData().getRedPackets().getStatus())){
                                showShortToast(getResources().getString(R.string.red_envelope_received));
                            }

                        }


                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(ConversationActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }


    /**
     * 查看单聊红包状态详情
     * @param id
     */
    private void checkPrivateRedEnvelopeDetail(String id){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().checkPrivateRedEnvelopeDetail(chatType,id,ShareUtils.getString(mContext,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<CheckPrivateRedpackageBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<CheckPrivateRedpackageBean> baseInfo) {
                        hideLoading();
                        if(baseInfo.getData() != null){
                            //未领完
                            if("wait".equals(baseInfo.getData().getRedPackets().getStatus())
                                    || "partreceive".equals(baseInfo.getData().getRedPackets().getStatus())){
                                RedPacketEntity entity = new RedPacketEntity(chatType,baseInfo.getData().getRedPackets().getId(),
                                        baseInfo.getData().getRedPackets().getMessage(),
                                        baseInfo.getData().getRedPackets().getUid(),false);
                                showRedPacketDialog(entity);
                            }else if("receive".equals(baseInfo.getData().getRedPackets().getStatus())){
                                Intent intent = new Intent(ConversationActivity.this,RedPackageDetailsActivity.class);
                                intent.putExtra("chatId",chatId);
                                intent.putExtra("logId",baseInfo.getData().getRedPackets().getId());
                                intent.putExtra("chatType",chatType);
                                startActivity(intent);
                            }else if("expire".equals(baseInfo.getData().getRedPackets().getStatus())){
                                RedPacketEntity entity = new RedPacketEntity(chatType,baseInfo.getData().getRedPackets().getId(),
                                        baseInfo.getData().getRedPackets().getMessage(),
                                        baseInfo.getData().getRedPackets().getUid(),true);
                                showRedPacketDialog(entity);
                            }else if("all".equals(baseInfo.getData().getRedPackets().getStatus())){
                                showShortToast(getResources().getString(R.string.red_envelope_received));
                            }
                        }

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(ConversationActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }



    /**
     * 红包弹框
     * @param entity
     */
    public void showRedPacketDialog(RedPacketEntity entity) {

        if (mRedPacketDialogView == null) {
            mRedPacketDialogView = View.inflate(this, R.layout.dialog_red_packet, null);
            mRedPacketViewHolder = new RedPacketViewHolder(this, mRedPacketDialogView);
            mRedPacketDialog = new CustomDialog(this, mRedPacketDialogView, R.style.CustomDialog);
            mRedPacketDialog.setCancelable(false);
        }

        mRedPacketViewHolder.setData(entity);
        mRedPacketViewHolder.setOnRedPacketDialogClickListener(new OnRedPacketDialogClickListener() {

            @Override
            public void onCloseClick() {
                mRedPacketDialog.dismiss();
            }

            @Override
            public void onOpenClick() {
                //领取红包,调用接口
                if(Constants.SINGLE_CHAT.equals(entity.type)){
                    getPrivateRedEnvelope(entity.logId);
                } else {
                    getGroupRedEnvelope(entity.logId,entity.uid);
                }
            }

        });

        mRedPacketDialog.show();
    }

    /**
     * 领取单聊红包
     * @param id
     */
    private void getPrivateRedEnvelope(String id){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().getPrivateRedEnvelope(id,ShareUtils.getString(mContext,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        mRedPacketDialog.dismiss();
                        Intent intent = new Intent(ConversationActivity.this,RedPackageDetailsActivity.class);
                        intent.putExtra("chatId",chatId);
                        intent.putExtra("logId",id);
                        intent.putExtra("chatType",chatType);
                        startActivity(intent);
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        mRedPacketDialog.dismiss();
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(ConversationActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 领取群聊红包
     * @param id
     */
    private void getGroupRedEnvelope(String redpacketsId,String id){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().getGroupRedEnvelope(id,redpacketsId,ShareUtils.getString(mContext,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        mRedPacketDialog.dismiss();
                        Intent intent = new Intent(ConversationActivity.this,RedPackageDetailsActivity.class);
                        intent.putExtra("chatId",id);
                        intent.putExtra("logId",redpacketsId);
                        intent.putExtra("chatType",chatType);
                        startActivity(intent);
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        mRedPacketDialog.dismiss();
                        if(401 == code){
                            LogoutUtils.logout(ConversationActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 获取好友信息
     */
    private void getFriendInfo(){
        // 중복 호출 방지
        if (isGetFriendInfoLoading) {
            Log.w("ConversationActivity", "getFriendInfo() already in progress, skipping");
            return;
        }
        
        // chatId 검증
        if (chatId == null || chatId.trim().isEmpty() || "null".equalsIgnoreCase(chatId.trim())) {
            Log.e("ConversationActivity", "Invalid chatId for getFriendInfo: " + chatId);
            hideLoading();
            showShortToast("친구 ID가 유효하지 않습니다.");
            finish();
            return;
        }
        
        // sessionId 확인
        String sessionId = ShareUtils.getString(this, "sessionId", "");
        if (sessionId == null || sessionId.trim().isEmpty()) {
            Log.e("ConversationActivity", "Invalid sessionId for getFriendInfo");
            hideLoading();
            showShortToast("세션이 만료되었습니다. 다시 로그인해주세요.");
            finish();
            return;
        }
        
        Log.d("ConversationActivity", "getFriendInfo() - chatId: " + chatId + ", sessionId: " + (sessionId.length() > 0 ? "***" : "empty"));
        
        isGetFriendInfoLoading = true;
        showLoading(getResources().getString(R.string.loading));
        RetrofitManager.getApiService().getFriendInfo(chatId, sessionId)
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<FriendBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<FriendBean> baseInfo) {
                        isGetFriendInfoLoading = false;
                        if(baseInfo.getData() != null){
                            if(TextUtils.isEmpty(baseInfo.getData().getNote())){
                                binding.chatTitle.title.setText(baseInfo.getData().getNickName());
                            }else{
                                binding.chatTitle.title.setText(baseInfo.getData().getNote());
                            }

                            String signature = baseInfo.getData().getSignature();
                            if (TextUtils.isEmpty(signature) || "null".equalsIgnoreCase(signature)) {
                                signature = getString(R.string.direct_chat_subtitle);
                            }
                            binding.chatTitle.titleStatus.setText(signature);
                            GlideUtils.circleImg(ConversationActivity.this, baseInfo.getData().getHeadImgUrl(), binding.chatTitle.chatAvatar);

                            pullFriendChat();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        isGetFriendInfoLoading = false;
                        hideLoading();
                        Log.e("ConversationActivity", "getFriendInfo() failed - Code: " + code + ", Message: " + errorMsg + ", chatId: " + chatId);
                        
                        if(401 == code){
                            Log.w("ConversationActivity", "Session expired, logging out");
                            LogoutUtils.logout(ConversationActivity.this);
                            finish();
                        }else if(code == 404){
                            // 친구를 찾을 수 없는 경우
                            Log.e("ConversationActivity", "Friend not found (404) - chatId: " + chatId);
                            showShortToast("친구 정보를 찾을 수 없습니다.");
                            finish();
                        }else{
                            // "시스템 예외" 메시지인 경우 Activity 종료
                            if (errorMsg != null && (errorMsg.contains("시스템 예외") || errorMsg.contains("System Exception") || errorMsg.contains("系统异常"))) {
                                Log.e("ConversationActivity", "System Exception detected in getFriendInfo() - Code: " + code + ", chatId: " + chatId + ", chatType: " + chatType);
                                Log.e("ConversationActivity", "This may indicate: invalid chatId, server error, or API endpoint issue");
                                Log.e("ConversationActivity", "Finishing activity to prevent infinite retry");
                                showShortToast("친구 정보를 불러올 수 없습니다.");
                                finish();
                                return;
                            }
                            // 기타 에러도 Activity 종료하여 무한 호출 방지
                            Log.e("ConversationActivity", "getFriendInfo() failed, finishing activity to prevent infinite retry");
                            String displayMessage = errorMsg != null && !errorMsg.trim().isEmpty() ? errorMsg : "친구 정보를 불러올 수 없습니다. (Code: " + code + ")";
                            showShortToast(displayMessage);
                            finish();
                        }
                    }
                });
    }

    /**
     * 拉取与好友未读消息
     */
    private void pullFriendChat(){
        // 중복 호출 방지
        if (isPullFriendChatLoading) {
            Log.w("ConversationActivity", "pullFriendChat() already in progress, skipping");
            return;
        }
        
        // chatId 검증
        if (chatId == null || chatId.trim().isEmpty() || "null".equalsIgnoreCase(chatId.trim())) {
            Log.e("ConversationActivity", "Invalid chatId for pullFriendChat: " + chatId);
            hideLoading();
            binding.refreshLayout.setRefreshing(false);
            return;
        }
        
        // sessionId 확인
        String sessionId = ShareUtils.getString(this, "sessionId", "");
        if (sessionId == null || sessionId.trim().isEmpty()) {
            Log.e("ConversationActivity", "Invalid sessionId for pullFriendChat");
            hideLoading();
            binding.refreshLayout.setRefreshing(false);
            return;
        }
        
        Log.d("ConversationActivity", "pullFriendChat() - chatId: " + chatId + ", startIndex: " + pageNo + ", pageSize: " + pageSize);
        
        isPullFriendChatLoading = true;
        ApiService apiService = RetrofitManager.getApiService();
        apiService.pullSingleChatDetails(pageNo, pageSize, chatId, sessionId)
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<MessageInfo>(this) {
                    @Override
                    public void onSuccess(BaseInfo<MessageInfo> baseInfo) {
                        isPullFriendChatLoading = false;
                        binding.refreshLayout.setRefreshing(false);
                        
                        // API 응답 데이터 검증
                        if(baseInfo == null || baseInfo.getData() == null){
                            Log.w("ConversationActivity", "pullFriendChat() returned null data");
                            isHaveData = false;
                            hideLoading();
                            return;
                        }
                        
                        if(baseInfo.getData().getMsgObj() == null){
                            Log.w("ConversationActivity", "pullFriendChat() - msgObj is null");
                            isHaveData = false;
                            hideLoading();
                            return;
                        }
                        
                        if(baseInfo.getData().getMsgObj().size() > 0){
                            isHaveData = true;
                            addList.clear();
                            addList.addAll(baseInfo.getData().getMsgObj());
                            for(int i=0;i<addList.size();i++){
                                addList.get(i).setBigType("PRIVATE");
                                if(Constants.CHAT_IMAGE.equals(addList.get(i).getType()) || Constants.CHAT_TEXT.equals(addList.get(i).getType())
                                        ||Constants.CHAT_VOICE.equals(addList.get(i).getType())||Constants.CHAT_RED_PACKETS.equals(addList.get(i).getType())
                                        ||Constants.CHAT_GAME.equals(addList.get(i).getType())) {
                                    if (userId.equals(addList.get(i).getUid())) {
                                        addList.get(i).setPositionType(Constants.CHAT_ITEM_TYPE_RIGHT);
                                    } else {
                                        addList.get(i).setPositionType(Constants.CHAT_ITEM_TYPE_LEFT);
                                    }
                                    if("game".equals(baseInfo.getData().getMsgObj().get(i).getType())){
                                        if(baseInfo.getData().getMsgObj().get(i).getInterval() == null){
                                            addList.get(i).setInterval(System.currentTimeMillis());
                                        }else{
                                            addList.get(i).setInterval(System.currentTimeMillis()+ baseInfo.getData().getMsgObj().get(i).getInterval());
                                        }

                                    }
                                }else{
                                    addList.get(i).setPositionType(Constants.CHAT_ITEM_TYPE_MIDDLE);
                                }
                            }
                            messageInfos.addAll(0,addList);
                            chatAdapter.addHistoryData(addList);

                            if(pageNo == 0){
                                binding.rv.scrollToPosition(messageInfos.size() - 1);
                            }else{
                                binding.rv.scrollToPosition(messageInfos.size() - pageNo);
                            }

                        }else{
                            isHaveData = false;
                        }
                        if(baseInfo.getData().getShowRedPacket() == 0){
                            binding.chatButtom.functionRedpackageLayout.setVisibility(View.GONE);
                        }else{
                            binding.chatButtom.functionRedpackageLayout.setVisibility(View.VISIBLE);
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        isPullFriendChatLoading = false;
                        binding.refreshLayout.setRefreshing(false);
                        hideLoading();
                        Log.e("ConversationActivity", "pullFriendChat() failed - Code: " + code + ", Message: " + errorMsg + ", chatId: " + chatId);
                        
                        if(code == 401){
                            Log.w("ConversationActivity", "Session expired, logging out");
                            LogoutUtils.logout(ConversationActivity.this);
                            finish();
                        }else{
                            // "시스템 예외" 메시지인 경우 재시도하지 않음
                            if (errorMsg != null && (errorMsg.contains("시스템 예외") || errorMsg.contains("System Exception") || errorMsg.contains("系统异常"))) {
                                Log.e("ConversationActivity", "System Exception detected in pullFriendChat() - Code: " + code + ", chatId: " + chatId + ", chatType: " + chatType);
                                Log.e("ConversationActivity", "This may indicate: invalid chatId, server error, or API endpoint issue");
                                Log.e("ConversationActivity", "Not retrying to prevent infinite calls");
                                // 에러 메시지만 표시하고 재시도하지 않음
                                showShortToast("채팅 메시지를 불러올 수 없습니다.");
                                return;
                            }
                            // 기타 에러도 재시도하지 않음 (무한 호출 방지)
                            Log.e("ConversationActivity", "pullFriendChat() failed, not retrying to prevent infinite calls");
                            showShortToast(errorMsg != null ? errorMsg : "채팅 메시지를 불러올 수 없습니다.");
                        }
                    }
                });
    }


    /**
     * 获取群信息
     */
    private void getGroupInfo(){
        // 중복 호출 방지
        if (isGetGroupInfoLoading) {
            Log.w("ConversationActivity", "getGroupInfo() already in progress, skipping");
            return;
        }
        
        // chatId 검증
        if (chatId == null || chatId.trim().isEmpty() || "null".equalsIgnoreCase(chatId.trim())) {
            Log.e("ConversationActivity", "Invalid chatId for group info: " + chatId);
            hideLoading();
            showShortToast("그룹 ID가 유효하지 않습니다.");
            finish();
            return;
        }
        
        // chatId가 숫자로 변환 가능한지 확인
        long groupId;
        try {
            groupId = Long.parseLong(chatId.trim());
        } catch (NumberFormatException e) {
            Log.e("ConversationActivity", "Cannot parse chatId as Long: " + chatId, e);
            hideLoading();
            showShortToast("그룹 ID 형식이 올바르지 않습니다.");
            finish();
            return;
        }
        
        // sessionId 확인
        String sessionId = ShareUtils.getString(this, "sessionId", "");
        if (sessionId == null || sessionId.trim().isEmpty()) {
            Log.e("ConversationActivity", "Invalid sessionId for getGroupInfo");
            hideLoading();
            showShortToast("세션이 만료되었습니다. 다시 로그인해주세요.");
            finish();
            return;
        }
        
        Log.d("ConversationActivity", "getGroupInfo() - groupId: " + groupId + ", sessionId: " + (sessionId.length() > 0 ? "***" : "empty"));
        
        isGetGroupInfoLoading = true;
        showLoading("加载中...");
        ApiService apiService = RetrofitManager.getApiService();
        apiService.getGroupInfo(groupId, sessionId)
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<GroupDetailsBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<GroupDetailsBean> baseInfo) {
                        isGetGroupInfoLoading = false;
                        if(baseInfo.getData() != null){
                            GlobalVariable.groupDetailsBean = baseInfo.getData();
                            if(baseInfo.getData().getIsDel() == 1 || baseInfo.getData().getIsRemove() == 1){
                                if(baseInfo.getData().getIsDel() == 1 ){
                                    showShortToast(getResources().getString(R.string.group_dismiss));
                                }else{
                                    showShortToast(getResources().getString(R.string.you_are_no_longer_in_the_group));
                                }
                                finish();
                            }else{
                                AttributesBean attributesBean = GsonUtils.getResultBeanFromJsonString(baseInfo.getData().getAttributes(),AttributesBean.class);
                                if(attributesBean !=null && attributesBean.getOddsList() != null && attributesBean.getOddsList().size() >0){
                                    ChatRedPackageFragment.setRedPacketsOdds(attributesBean.getOddsList().get(0).getOdds());
                                }
                                binding.chatTitle.title.setText(baseInfo.getData().getName());
                                int memberCount = baseInfo.getData().getMembers() == null ? 0 : baseInfo.getData().getMembers().size();
                                binding.chatTitle.titleStatus.setText(getString(R.string.group_member_count, memberCount));
                                String groupImg = baseInfo.getData().getImg() == null ? "" : String.valueOf(baseInfo.getData().getImg());
                                GlideUtils.groupHead2(ConversationActivity.this, groupImg, binding.chatTitle.chatAvatar);
                                pullGroupChat();
                            }

                        } else {
                            Log.w("ConversationActivity", "getGroupInfo() returned null data");
                            hideLoading();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        isGetGroupInfoLoading = false;
                        hideLoading();
                        Log.e("ConversationActivity", "getGroupInfo() failed - Code: " + code + ", Message: " + errorMsg + ", chatId: " + chatId + ", groupId: " + groupId);
                        Log.e("ConversationActivity", "API URL: /app/group/view?id=" + groupId);
                        
                        if(code == 401){
                            Log.w("ConversationActivity", "Session expired, logging out");
                            LogoutUtils.logout(ConversationActivity.this);
                            finish();
                        }else if(code == 404){
                            // 그룹을 찾을 수 없는 경우
                            Log.e("ConversationActivity", "Group not found (404) - groupId: " + groupId);
                            showShortToast("그룹을 찾을 수 없습니다.");
                            finish();
                        }else{
                            // "시스템 예외" 메시지인 경우 Activity 종료
                            if (errorMsg != null && (errorMsg.contains("시스템 예외") || errorMsg.contains("System Exception") || errorMsg.contains("系统异常"))) {
                                Log.e("ConversationActivity", "System Exception detected - Code: " + code + ", chatId: " + chatId + ", chatType: " + chatType);
                                Log.e("ConversationActivity", "This may indicate: invalid chatId, server error, or API endpoint issue");
                                Log.e("ConversationActivity", "Finishing activity to prevent infinite retry");
                                showShortToast("그룹 정보를 불러올 수 없습니다.");
                                finish();
                                return;
                            }
                            // 기타 에러도 Activity 종료하여 무한 호출 방지
                            Log.e("ConversationActivity", "getGroupInfo() failed, finishing activity to prevent infinite retry");
                            String displayMessage = errorMsg != null && !errorMsg.trim().isEmpty() ? errorMsg : "그룹 정보를 불러올 수 없습니다. (Code: " + code + ")";
                            showShortToast(displayMessage);
                            finish();
                        }
                    }
                });
    }


    /**
     * 拉取与群未读消息
     */
    private void pullGroupChat(){
        // 중복 호출 방지
        if (isPullGroupChatLoading) {
            Log.w("ConversationActivity", "pullGroupChat() already in progress, skipping");
            return;
        }
        
        // chatId 검증
        if (chatId == null || chatId.trim().isEmpty() || "null".equalsIgnoreCase(chatId.trim())) {
            Log.e("ConversationActivity", "Invalid chatId for pullGroupChat: " + chatId);
            hideLoading();
            binding.refreshLayout.setRefreshing(false);
            return;
        }
        
        // API는 gid를 String으로 받지만, 유효한 값인지 확인
        String gid = chatId.trim();
        Log.d("ConversationActivity", "pullGroupChat() - gid: " + gid + ", startIndex: " + pageNo + ", pageSize: " + pageSize);
        
        // sessionId 확인
        String sessionId = ShareUtils.getString(this, "sessionId", "");
        if (sessionId == null || sessionId.trim().isEmpty()) {
            Log.e("ConversationActivity", "Invalid sessionId for pullGroupChat");
            hideLoading();
            binding.refreshLayout.setRefreshing(false);
            return;
        }
        
        isPullGroupChatLoading = true;
        ApiService apiService = RetrofitManager.getApiService();
        apiService.pullGroupChatDetails(pageNo, pageSize, gid, sessionId)
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<MessageInfo>(this) {
                    @Override
                    public void onSuccess(BaseInfo<MessageInfo> baseInfo) {
                        isPullGroupChatLoading = false;
                        binding.refreshLayout.setRefreshing(false);
                        hideLoading();
                        
                        // API 응답 데이터 검증
                        if(baseInfo == null || baseInfo.getData() == null){
                            Log.w("ConversationActivity", "pullGroupChat() returned null data");
                            isHaveData = false;
                            return;
                        }
                        
                        if(baseInfo.getData().getMsgObj() == null){
                            Log.w("ConversationActivity", "pullGroupChat() - msgObj is null");
                            isHaveData = false;
                            return;
                        }
                        
                        if(baseInfo.getData().getMsgObj().size() > 0){
                            isHaveData = true;
                            addList.clear();
                            addList.addAll(baseInfo.getData().getMsgObj());
                            for(int i=0;i<addList.size();i++){
                                addList.get(i).setBigType(Constants.GROUP_CHAT);
                                if(Constants.CHAT_IMAGE.equals(addList.get(i).getType()) || Constants.CHAT_TEXT.equals(addList.get(i).getType())
                                        ||Constants.CHAT_VOICE.equals(addList.get(i).getType())||Constants.CHAT_RED_PACKETS.equals(addList.get(i).getType())
                                ||Constants.CHAT_GAME.equals(addList.get(i).getType())) {
                                    if (userId.equals(addList.get(i).getUid())) {
                                        addList.get(i).setPositionType(Constants.CHAT_ITEM_TYPE_RIGHT);
                                    } else {
                                        addList.get(i).setPositionType(Constants.CHAT_ITEM_TYPE_LEFT);
                                    }
                                }else{
                                    addList.get(i).setPositionType(Constants.CHAT_ITEM_TYPE_MIDDLE);
                                }
                            }
                            messageInfos.addAll(0,addList);
                            chatAdapter.addHistoryData(addList);

                            if(pageNo == 0){
                                binding.rv.scrollToPosition(messageInfos.size() - 1);
                            }else{
                                binding.rv.scrollToPosition(messageInfos.size() - pageNo);
                            }

                        }else{
                            isHaveData = false;
                        }
                        if(baseInfo.getData().getShowRedPacket() == 0){
                            binding.chatButtom.functionRedpackageLayout.setVisibility(View.GONE);
                        }else{
                            binding.chatButtom.functionRedpackageLayout.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        isPullGroupChatLoading = false;
                        binding.refreshLayout.setRefreshing(false);
                        hideLoading();
                        Log.e("ConversationActivity", "pullGroupChat() failed - Code: " + code + ", Message: " + errorMsg + ", chatId: " + chatId);
                        
                        if(code == 401){
                            Log.w("ConversationActivity", "Session expired, logging out");
                            LogoutUtils.logout(ConversationActivity.this);
                            finish();
                        }else{
                            // "시스템 예외" 메시지인 경우 재시도하지 않음
                            if (errorMsg != null && (errorMsg.contains("시스템 예외") || errorMsg.contains("System Exception") || errorMsg.contains("系统异常"))) {
                                Log.e("ConversationActivity", "System Exception detected in pullGroupChat() - Code: " + code + ", chatId: " + chatId + ", chatType: " + chatType);
                                Log.e("ConversationActivity", "This may indicate: invalid chatId, server error, or API endpoint issue");
                                Log.e("ConversationActivity", "Not retrying to prevent infinite calls");
                                // 에러 메시지만 표시하고 재시도하지 않음
                                showShortToast("채팅 메시지를 불러올 수 없습니다.");
                                return;
                            }
                            // 기타 에러도 재시도하지 않음 (무한 호출 방지)
                            Log.e("ConversationActivity", "pullGroupChat() failed, not retrying to prevent infinite calls");
                            showShortToast(errorMsg != null ? errorMsg : "채팅 메시지를 불러올 수 없습니다.");
                        }
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE:
                    //获取选择器返回的数据
                    ArrayList<String> images = data.getStringArrayListExtra(ImageSelector.SELECT_RESULT);
                    for(String img :images){
                        SendMessage message = new SendMessage();
                        SendMessage.DataBean dataBean = new SendMessage.DataBean();
                        dataBean.setMsgType(Constants.CHAT_IMAGE);
                        dataBean.setMsg(img);
                        message.setData(dataBean);
                        EventBus.getDefault().post(message);
                    }

                    break;


            }
        }
    }




    /**
     *  headimg 用户头像,chatimg 聊天，communityimg 社区
     */
    private void uploadDirFile(SendMessage msg) {
        showLoading(getResources().getString(R.string.uploading));
        File file = new File(msg.getData().getMsg());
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
                        hideLoading();
                        msg.getData().setMsg(baseInfo.getData());
                        WebSocketClient.getInstance(ConversationActivity.this).sendMsg(new Gson().toJson(msg));
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(ConversationActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }


    /**
     * 压缩图片
     */
    private void compressImg (SendMessage msg){
        Luban.with(this)
                .load(msg.getData().getMsg())                                   // 传人要压缩的图片列表
                .ignoreBy(1024)                                  // 1M忽略不压缩图片的大小
//                .setTargetDir(getPath())                        // 设置压缩后文件存储位置
                .setCompressListener(new OnCompressListener() { //设置回调
                    @Override
                    public void onStart() {
                        // TODO 压缩开始前调用，可以在方法内启动 loading UI
                    }

                    @Override
                    public void onSuccess(File file) {
                        // TODO 压缩成功后调用，返回压缩后的图片文件
                        msg.getData().setMsg(file.getPath());
                        uploadDirFile(msg);
                    }

                    @Override
                    public void onError(Throwable e) {
                        // TODO 当压缩过程出现问题时调用
                        Log.e("","压缩图片失败");
                    }
                }).launch();    //启动压缩
    }



    /**
     * 插入自己发送的数据
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onSendMsg(SendMessage msg){
        if(msg == null){
            return;
        }
        msg.setType(chatType);
        msg.setGlobalLanguage(ShareUtils.getString(this,"language","ko_KR"));
        msg.getData().setUid(userId);
        if(chatType.equals(Constants.SINGLE_CHAT)){
            msg.getData().setRuid(chatId);
        }else{
            msg.getData().setGroupId(chatId);
        }
        msg.getData().setCreated(System.currentTimeMillis());
        if(Constants.CHAT_IMAGE.equals(msg.getData().getMsgType())){
            compressImg(msg);
        }else if(Constants.CHAT_GAME.equals(msg.getData().getMsgType()) || Constants.CHAT_RED_PACKETS.equals(msg.getData().getMsgType())){

        }else{
            WebSocketClient.getInstance(ConversationActivity.this).sendMsg(new Gson().toJson(msg));
        }
        chatRecordUtils.insertSendData(chatType,chatId,msg,isCurrentPasge);

        //组装数据显示到会话界面
        MessageInfo.MsgObjBean info = new MessageInfo.MsgObjBean();
        info.setContent(msg.getData().getMsg());
        info.setType(msg.getData().getMsgType());
        info.setBigType(msg.getType());
        info.setCreated(msg.getData().getCreated());
        info.setUid(userId);
        info.setRuid(chatId);
        info.setPositionType(Constants.CHAT_ITEM_TYPE_RIGHT);
        if(Constants.CHAT_RED_PACKETS.equals(msg.getData().getMsgType())){
            if(Constants.SINGLE_CHAT.equals(msg.getType())){
                MessageInfo.MsgObjBean.RedPacketsPrivateBean redPrivateBean = new MessageInfo.MsgObjBean.RedPacketsPrivateBean();
                redPrivateBean.setAmount(msg.getData().getRedPacketsAmount());
                redPrivateBean.setId(msg.getData().getRedPacketId());
                redPrivateBean.setMessage(msg.getData().getMsg());
                redPrivateBean.setStatus("wait");
                info.setRedPacketsPrivate(redPrivateBean);
            }else{
                MessageInfo.MsgObjBean.RedPacketsGroupBean redPacketsGroupBean = new MessageInfo.MsgObjBean.RedPacketsGroupBean();
                redPacketsGroupBean.setAmount(msg.getData().getRedPacketsAmount());
                redPacketsGroupBean.setId(msg.getData().getRedPacketId());
                redPacketsGroupBean.setMessage(msg.getData().getMsg());
                redPacketsGroupBean.setStatus("wait");
                info.setRedPacketsGroup(redPacketsGroupBean);
            }
        }else if(Constants.CHAT_GAME.equals(msg.getData().getMsgType())){
            MsgGameBean msgGameBean = GsonUtils.getResultBeanFromJsonString(msg.getData().getMsg(),MsgGameBean.class);
            if(msgGameBean != null){
                info.setGameLogId(msgGameBean.getGameLogId());
                info.setGameName(msgGameBean.getGameName());
                info.setGameStatus(msgGameBean.getGameStatus());
                info.setDepositAmount(msgGameBean.getDepositAmount());
                info.setInterval(System.currentTimeMillis()+msg.getData().getInterval());
            }
        }else if (Constants.CHAT_IMAGE.equals(msg.getData().getMsgType())){
            info.setImageUrl(msg.getData().getMsg());
        }
        addList.clear();
        addList.add(info);
        messageInfos.add(info);
        chatAdapter.addData(addList);

        binding.rv.scrollToPosition(chatAdapter.getItemCount() - 1);
        mDetector.hideEmotionLayout(false);
        mDetector.hideSoftInput();

    }


    /**
     * 插入推送发送的数据
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPushMsg(PushMessage msg){
        if(msg == null){
            return;
        }
        if(chatType.equals(Constants.SINGLE_CHAT) && chatId.equals(msg.getData().getUid())
        || chatType.equals(Constants.GROUP_CHAT) && chatId.equals(msg.getData().getGroupId())) {
            //组装数据显示到会话界面
            MessageInfo.MsgObjBean info = new MessageInfo.MsgObjBean();
            info.setContent(msg.getData().getMsg());
            info.setType(msg.getData().getMsgType());
            info.setBigType(msg.getType());
            info.setCreated(msg.getData().getCreated());
            if(Constants.SINGLE_CHAT.equals(msg.getType())){
                info.setUid(msg.getData().getUid());
                info.setRuid(msg.getData().getRuid());
            }else{
                info.setUid(msg.getData().getUid());
                info.setGroupId(msg.getData().getGroupId());
            }
            info.setPositionType(Constants.CHAT_ITEM_TYPE_LEFT);
            if(Constants.CHAT_RED_PACKETS.equals(msg.getData().getMsgType())){
                if(Constants.SINGLE_CHAT.equals(msg.getType())){
                    MessageInfo.MsgObjBean.RedPacketsPrivateBean redPrivateBean = new MessageInfo.MsgObjBean.RedPacketsPrivateBean();
                    redPrivateBean.setAmount(msg.getData().getRedPackets().getAmount());
                    redPrivateBean.setId(msg.getData().getRedPackets().getId());
                    redPrivateBean.setMessage(msg.getData().getRedPackets().getMessage());
                    redPrivateBean.setStatus(msg.getData().getRedPackets().getStatus());
                    info.setRedPacketsPrivate(redPrivateBean);
                }else{
                    MessageInfo.MsgObjBean.RedPacketsGroupBean redPacketsGroupBean = new MessageInfo.MsgObjBean.RedPacketsGroupBean();
                    redPacketsGroupBean.setAmount(msg.getData().getRedPackets().getAmount());
                    redPacketsGroupBean.setId(msg.getData().getRedPackets().getId());
                    redPacketsGroupBean.setMessage(msg.getData().getRedPackets().getMessage());
                    redPacketsGroupBean.setStatus(msg.getData().getRedPackets().getStatus());
                    info.setRedPacketsGroup(redPacketsGroupBean);
                }
            }else if(Constants.CHAT_GAME.equals(msg.getData().getMsgType())){
                info.setGameStatus(msg.getData().getGameStatus());
                info.setDepositAmount(msg.getData().getDepositAmount());
                info.setGameLogId(msg.getData().getGameLogId());
                info.setGameName(msg.getData().getGameName());
                info.setInterval(System.currentTimeMillis()+msg.getData().getInterval());
            }

            addList.clear();
            addList.add(info);
            messageInfos.add(info);
            chatAdapter.addData(addList);
            if(chatAdapter.getItemCount() > 0 && isButtom){
                binding.rv.scrollToPosition(messageInfos.size() - 1);
            }
        }
    }

    /**
     * 极光推送，用户点击通知栏刷新当前会话界面数据
     * @param event
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void jpush(JpushEvent event){
        if(event != null){
           finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        isCurrentPasge = false;
        chatAdapter.cancelAllTimers();
    }


    /**
     * 处理点击事件，当前启动配置的Activity都是使用
     */
    private static final String TAG = "OpenClickActivity";
    /**消息Id**/
    private static final String KEY_MSGID = "msg_id";
    /**该通知的下发通道**/
    private static final String KEY_WHICH_PUSH_SDK = "rom_type";
    /**通知标题**/
    private static final String KEY_TITLE = "n_title";
    /**通知内容**/
    private static final String KEY_CONTENT = "n_content";
    /**通知附加字段**/
    private static final String KEY_EXTRAS = "n_extras";
    private void handleOpenClick(){
        String data = null;

        //获取华为平台附带的jpush信息
        if (getIntent().getData() != null) {
            data = getIntent().getData().toString();
        }

        //获取fcm/oppo/小米/vivo 平台附带的jpush信息
        if (TextUtils.isEmpty(data) && getIntent().getExtras() != null) {
            data = getIntent().getExtras().getString("JMessageExtra");
        }
        if (TextUtils.isEmpty(data)) {
            return;
        }
        try {
            JSONObject jsonObject = new JSONObject(data);
            showShortToast(jsonObject.toString());
            String msgId = jsonObject.optString(KEY_MSGID);
            byte whichPushSDK = (byte) jsonObject.optInt(KEY_WHICH_PUSH_SDK);
            String title = jsonObject.optString(KEY_TITLE);
            String content = jsonObject.optString(KEY_CONTENT);
            String extras = jsonObject.optString(KEY_EXTRAS);
            //insertData(extras);

            //上报点击事件
//            JPushInterface.reportNotificationOpened(this, msgId, whichPushSDK);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
//    private void insertData(String extras){
//        if (!TextUtils.isEmpty(extras)) {
//            try {
//                JSONObject extraJson = new JSONObject(extras);
//                if (extraJson.length() > 0) {
//                    JpushBean data = GsonUtils.getResultBeanFromJsonString(extras, JpushBean.class);
//                    PushMessage msg = GsonUtils.getResultBeanFromJsonString(data.getData(), PushMessage.class);
//                    if(msg != null) {
//                        if ("add_friend".equals(msg.getData().getMsgType())
//                                || "add_success".equals(msg.getData().getMsgType())
//                                || "not_friends".equals(msg.getData().getMsgType())
//                                || "notice".equals(msg.getData().getMsgType())
//                                || "not_groups".equals(msg.getData().getMsgType())
//                                || "jion_groups".equals(msg.getData().getMsgType())
//                                || "dismiss_group".equals(msg.getData().getMsgType())) {
//
//                        }else{
//                            if(chatRecordUtils == null){
//                                chatRecordUtils = new ChatRecordUtils(mContext);
//                            }
//                            chatRecordUtils.insertPushData(msg);
//                            chatType = msg.getType();
//                            chatId = msg.getData().getUid();
//                            if(TextUtils.isEmpty(chatId)){
//                                return;
//                            }
//                            if(chatType.equals(Constants.SINGLE_CHAT)){
//                                getFriendInfo();
//                            }else{
//                                functionGameLayout.setVisibility(View.GONE);
//                                rightIcon.setVisibility(View.VISIBLE);
//                                getGroupInfo();
//                            }
//                        }
//                    }
//
//                }
//            } catch (JSONException e) {
//                e.printStackTrace();
//                return;
//            }
//
//        }
//
//    }
}
