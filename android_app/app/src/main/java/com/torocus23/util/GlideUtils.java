package com.torocus23.util;

import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.torocus23.R;
import com.torocus23.im.utils.BitmapUtil;
import com.torocus23.im.utils.ImageSize;
import com.torocus23.network.BaseUrl;

public class GlideUtils {
    private static String buildFullUrl(String url) {
        if (url == null) {
            return null;
        }
        String trimmed = url.trim();
        if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed)) {
            return null;
        }
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        return BaseUrl.imageUrl + trimmed;
    }
    /**
     * 加载正常图片
     * @param mContext
     * @param url
     * @param iv
     */
    public static void normalImg(Context mContext, String url, ImageView iv){
        String full = buildFullUrl(url);
        if (full == null) {
            Glide.with(mContext)
                    .load(R.mipmap.error)
                    .centerCrop()
                    .into(iv);
            return;
        }
        Glide.with(mContext)
                .load(full)
                .centerCrop()
                .error(R.mipmap.error)
                .into(iv);
    }

    /**
     * 加载圆形图片
     * @param mContext
     * @param url
     * @param iv
     */
    public static void circleImg(Context mContext, String url, ImageView iv){
        RequestOptions requestOptions = RequestOptions.bitmapTransform(new CircleCrop());
        String full = buildFullUrl(url);
        if (full == null) {
            Glide.with(mContext)
                    .load(R.mipmap.default_head)
                    .apply(requestOptions)
                    .into(iv);
            return;
        }
        Glide.with(mContext)
                .load(full)
                .error(R.mipmap.default_head)
                .apply(requestOptions)
                .into(iv);
    }

    /**
     * 加载圆角矩形图片
     * @param mContext
     * @param url
     * @param iv
     */
    public static void rectangleImg(Context mContext, String url, ImageView iv){
        RequestOptions requestOptions = RequestOptions.bitmapTransform(new RoundedCorners(20));
        String full = buildFullUrl(url);
        if (full == null) {
            Glide.with(mContext)
                    .load(R.mipmap.error)
                    .apply(requestOptions)
                    .centerCrop()
                    .into(iv);
            return;
        }
        Glide.with(mContext)
                .load(full)
                .error(R.mipmap.error)
                .apply(requestOptions)
                .centerCrop()
                .into(iv);
    }

    /**
     * 加载圆角矩形图片
     * @param mContext
     * @param url
     * @param iv
     */
    public static void groupHead(Context mContext, String url, ImageView iv){
        RequestOptions roundOptions = new RequestOptions()
                .transform(new CenterCrop(),new RoundedCorners(20));
        String full = buildFullUrl(url);
        if (full == null) {
            Glide.with(mContext)
                    .load(R.mipmap.default_head)
                    .apply(roundOptions)
                    .into(iv);
            return;
        }
        Glide.with(mContext)
                .load(full)
                .apply(roundOptions)
                .error(R.mipmap.default_head)
                .into(iv);
    }


    /**
     * 加载圆角矩形图片
     * @param mContext
     * @param url
     * @param iv
     */
    public static void groupHead2(Context mContext, String url, ImageView iv){
        RequestOptions roundOptions = new RequestOptions()
                .transform(new CenterCrop(),new RoundedCorners(20));
        String full = buildFullUrl(url);
        if (full == null) {
            Glide.with(mContext)
                    .load(R.drawable.ic_group_chat_modern)
                    .apply(roundOptions)
                    .into(iv);
            return;
        }
        Glide.with(mContext)
                .load(full)
                .apply(roundOptions)
                .error(R.drawable.ic_group_chat_modern)
                .into(iv);
    }



    public static void loadChatImage(final Context mContext, String imgUrl,final ImageView imageView) {

        final RequestOptions options = new RequestOptions()
                .placeholder(R.mipmap.error)// 正在加载中的图片
                .error(R.mipmap.error); // 加载失败的图片

        Glide.with(mContext)
                .load(imgUrl) // 图片地址
                .apply(options)
                .into(new SimpleTarget<Drawable>() {
                    @Override
                    public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                        ImageSize imageSize = BitmapUtil.getImageSize(((BitmapDrawable)resource).getBitmap() );
                        LinearLayout.LayoutParams imageLP =(LinearLayout.LayoutParams )(imageView.getLayoutParams());
                        imageLP.width = imageSize.getWidth();
                        imageLP.height = imageSize.getHeight();
                        imageView.setLayoutParams(imageLP);

                        Glide.with(mContext)
                                .load(resource)
                                .apply(options) // 参数
                                .into(imageView);
                    }
                });
    }

}