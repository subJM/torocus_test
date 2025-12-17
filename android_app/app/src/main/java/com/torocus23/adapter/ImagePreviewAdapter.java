package com.torocus23.adapter;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.viewpager.widget.PagerAdapter;

import com.github.chrisbanes.photoview.PhotoView;
import com.bumptech.glide.Glide;
import com.torocus23.R;
import com.torocus23.network.BaseUrl;

import java.util.List;

public class ImagePreviewAdapter extends PagerAdapter {
    private Context context;
    private List<String> imageList;
    private int itemPosition;
    private PhotoView photoView;
    private boolean isLocation;
    public ImagePreviewAdapter(Context context, List<String> imageList, int itemPosition, boolean isLocation) {
        this.context = context;
        this.imageList = imageList;
        this.itemPosition = itemPosition;
        this.isLocation = isLocation;
    }

    @Override
    public int getCount() {
        return imageList==null?0:imageList.size();
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view==object;
    }

    @Override
    public Object instantiateItem(ViewGroup container, final int position) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_imageview, null);
        final PhotoView photoView = view.findViewById(R.id.photo_view);
        if(isLocation){
            Glide.with(context).load(imageList.get(position)).error(R.mipmap.error).into(photoView);
        }else{
            if(imageList.get(position).contains("http://")){
                Glide.with(context)
                        .load(imageList.get(position).substring(1,imageList.get(position).length()-1))
                        .error(R.mipmap.error)
                        .centerCrop()
                        .into(photoView);
            }else{
                Glide.with(context).load(BaseUrl.imageUrl + imageList.get(position)).error(R.mipmap.error).into(photoView);
            }
        }

        photoView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                photoView.setEnabled(false);
                ((Activity)context).onBackPressed();
            }
        });
        if(photoView.getParent()!=null){
            ((RelativeLayout)photoView.getParent()).removeAllViews();
        }
        container.addView(photoView);
        return photoView;
    }

    @Override
    public void setPrimaryItem(ViewGroup container, int position, Object object) {
        super.setPrimaryItem(container, position, object);
        photoView = (PhotoView) object;
        photoView.setTag(position+"");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            photoView.setTransitionName(position+"");
        }
    }


    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((View) object);
    }


    public PhotoView getPhotoView() {
        return photoView;
    }

}
