package com.torocus23.im.adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.torocus23.R;
import com.torocus23.util.FastClickUtils;

import java.util.ArrayList;
import com.torocus23.databinding.ItemImgBinding;
import com.torocus23.databinding.ItemAddBinding;

public class SelectPicAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private Activity context;
    private ArrayList<String> mList = new ArrayList<>();
    private final LayoutInflater inflater;
    private static final int ITEM_TYPE_ONE = 0x00001;
    private static final int ITEM_TYPE_TWO = 0x00002;


    public SelectPicAdapter(Activity context) {
        this.context = context;
        inflater = LayoutInflater.from(context);
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        switch (viewType) {
            case ITEM_TYPE_ONE:
                return new MyHolder(ItemImgBinding.inflate(inflater, parent, false));
            case ITEM_TYPE_TWO:
                return new MyTWOHolder(ItemAddBinding.inflate(inflater, parent, false));
            default:
                return null;
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof MyHolder) {
            bindItemMyHolder((MyHolder) holder, position);
        } else if (holder instanceof MyTWOHolder) {
            bindItemTWOMyHolder((MyTWOHolder) holder, position);
        }
    }

    private void bindItemTWOMyHolder(final MyTWOHolder holder, int position) {
        if (listSize() >= 9) {//集合长度大于等于9张时，隐藏 图片
            holder.itemAdd.setVisibility(View.GONE);
        }else{
            holder.itemAdd.setVisibility(View.VISIBLE);
        }
        holder.itemAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(FastClickUtils.isFastClick()){
                    return;
                }else{
                    mOnItemClickListener.onItemClick(position);
                }

            }
        });
    }

    private void bindItemMyHolder(MyHolder holder, int position) {
        Glide.with(context)
                .load(mList.get(position))
                .centerCrop()
                .into(holder.itemImg);

        holder.itemDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(FastClickUtils.isFastClick()){
                    return;
                }else{
                    mList.remove(position);
                    mOnItemClickListener.onItemRemoveClick(position);
                    notifyDataSetChanged();
                }
            }
        });
    }

    @Override
    public int getItemViewType(int position) {
        if (position + 1 == getItemCount()) {
            return ITEM_TYPE_TWO;
        } else {
            return ITEM_TYPE_ONE;
        }
    }

    @Override
    public int getItemCount() {
        return mList.size() + 1;
    }

    class MyHolder extends RecyclerView.ViewHolder {
        private ItemImgBinding binding;
        ImageView itemImg;
        ImageView itemDelete;
        
        public MyHolder(ItemImgBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemImg = binding.itemImg;
            this.itemDelete = binding.itemDelete;
        }
    }

    class MyTWOHolder extends RecyclerView.ViewHolder {
        private ItemAddBinding binding;
        LinearLayout itemAdd;
        
        public MyTWOHolder(ItemAddBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.itemAdd = binding.itemAdd;
        }
    }
    //对外暴露方法  。点击添加图片
    public void addData(ArrayList<String> list) {
        mList.clear();
        mList.addAll(list);
        notifyDataSetChanged();
    }
    //得到集合长度
    public int listSize() {
        int size = mList.size();
        return size;
    }



    //**********************itemClick************************
    public interface OnItemClickListener {
        void onItemClick(int position);
        void onItemRemoveClick(int position);
    }

    private OnItemClickListener mOnItemClickListener;

    public void setOnItemClickListener(OnItemClickListener mOnItemClickListener) {
        this.mOnItemClickListener = mOnItemClickListener;
    }
}

