package com.torocus23.util;

import android.content.Context;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.torocus23.R;

public class GlideImageLoader {
    public static void load(Context context, Object path, ImageView imageView) {
        Glide.with(context)
                .load(path)
                .error(R.mipmap.zhanweitu_banner)
                .into(imageView);
    }
}
