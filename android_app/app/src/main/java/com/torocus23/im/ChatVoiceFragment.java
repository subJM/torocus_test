package com.torocus23.im;

import android.graphics.drawable.AnimationDrawable;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.gson.Gson;
import com.torocus23.R;
import com.torocus23.base.BaseFragment;
import com.torocus23.im.model.SendMessage;
import com.torocus23.im.model.VoiceBean;
import com.torocus23.im.utils.AudioRecoderUtils;
import com.torocus23.im.utils.Utils;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.ApiService;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.GsonUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import org.greenrobot.eventbus.EventBus;
import java.io.File;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import com.torocus23.databinding.FragmentChatVoiceBinding;
import android.view.LayoutInflater;
import android.view.ViewGroup;

/**
 * 语音
 */
public class ChatVoiceFragment extends BaseFragment {
    private FragmentChatVoiceBinding binding;
    AudioRecoderUtils mAudioRecoderUtils;
    
    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, android.os.Bundle savedInstanceState) {
        binding = FragmentChatVoiceBinding.inflate(inflater, container, false);
        mContext = this;
        return binding.getRoot();
    }

    @Override
    public void initData() {
        if(mAudioRecoderUtils == null){
            mAudioRecoderUtils = new AudioRecoderUtils(getContext());
        }
        AnimationDrawable anim =  (AnimationDrawable) binding.ivRecordingIcon.getBackground();
        binding.ivRecordingIcon.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                // 获得x轴坐标
                int x = (int) event.getX();
                // 获得y轴坐标
                int y = (int) event.getY();

                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        anim.start();
                        binding.tvRecordingText.setText(getResources().getString(R.string.release_end_slide_up_cancel));
                        binding.tvRecordingText.setTag("1");
                        mAudioRecoderUtils.startRecord(getContext());
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (wantToCancle(x, y)) {
                            binding.tvRecordingText.setText(getResources().getString(R.string.release_end_slide_up_cancel));
                            binding.tvRecordingText.setTag("2");
                        } else {
                            binding.tvRecordingText.setText(getResources().getString(R.string.release_end_slide_up_cancel));
                            binding.tvRecordingText.setTag("1");
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                        anim.selectDrawable(0);//选择当前动画的第一帧，然后停止
                        anim.stop();
                        if (binding.tvRecordingText.getTag().equals("2")) {
                            //取消录音（删除录音文件）
                            mAudioRecoderUtils.cancelRecord();
                        } else {
                            //结束录音（保存录音文件）
                            mAudioRecoderUtils.stopRecord();
                        }
                        binding.tvRecordingText.setText(getResources().getString(R.string.hold_to_talk));
                        binding.tvRecordingText.setTag("3");
                        break;
                }
                return true;
            }
        });


        //录音回调
        mAudioRecoderUtils.setOnAudioStatusUpdateListener(new AudioRecoderUtils.OnAudioStatusUpdateListener() {

            //录音中....db为声音分贝，time为录音时长
            @Override
            public void onUpdate(double db, long time) {
//                binding.ivRecordingIcon.getDrawable().setLevel((int) (3000 + 6000 * db / 100));
                binding.tvRecordingTime.setText(Utils.long2String(time));
            }

            //录音结束，filePath为保存路径
            @Override
            public void onStop(long time, String filePath) {
                SendMessage message = new SendMessage();
                SendMessage.DataBean dataBean = new SendMessage.DataBean();
                dataBean.setMsgType(Constants.CHAT_VOICE);
                //结束录音（保存录音文件）
                VoiceBean voiceBean = new VoiceBean();
                voiceBean.setTime(String.valueOf(Integer.parseInt(String.valueOf(time / 1000))));
                voiceBean.setUrl(filePath);
                dataBean.setMsg(new Gson().toJson(voiceBean));
                message.setData(dataBean);
                if(voiceBean != null && !TextUtils.isEmpty(voiceBean.getTime())){
                    if(!"0".equals(voiceBean.getTime())){
                        uploadVoiceFile(message);
                    }
                }
            }

            @Override
            public void onError() {
            }
        });
    }

    private boolean wantToCancle(int x, int y) {
        // 超过按钮的宽度
        if (x < 0 || x > binding.ivRecordingIcon.getWidth()) {
            return true;
        }
        // 超过按钮的高度
        if (y < -50 || y > binding.ivRecordingIcon.getHeight() + 50) {
            return true;
        }
        return false;
    }


    /**
     *  上传语音文件
     */
    private void uploadVoiceFile(SendMessage msg) {
        showLoading(getResources().getString(R.string.uploading));
        VoiceBean voiceBean = GsonUtils.getResultBeanFromJsonString(msg.getData().getMsg(),VoiceBean.class);
        File file = new File(voiceBean.getUrl());
        RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
        MultipartBody.Part part = MultipartBody.Part.createFormData("file", file.getName(), requestFile);
        ApiService mApiService = RetrofitManager.getApiService();
        mApiService.uploadVoiceFile(part, ShareUtils.getString(getContext(), "sessionId", ""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<String>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<String> baseInfo) {
                        if (file.exists()){
                            file.delete();
                        }
                        hideLoading();
                        voiceBean.setUrl(baseInfo.getData());
                        msg.getData().setMsg(new Gson().toJson(voiceBean));
                        EventBus.getDefault().post(msg);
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

}
