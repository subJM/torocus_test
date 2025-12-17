package com.torocus23.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.torocus23.R;
import com.torocus23.model.GameItem;

import org.jetbrains.annotations.NotNull;


/**
 * @description: 生活趣事Adapter
 */

public class GameAdapter extends BaseQuickAdapter<GameItem, BaseViewHolder> {


    public GameAdapter() {
        super(R.layout.rv_item_game_list);
    }

    @Override
    protected void convert(@NotNull BaseViewHolder helper, @NonNull GameItem item) {
        helper.setBackgroundResource(R.id.iv_game_icon,item.getGameIcon());
        helper.setText(R.id.tv_game_name,item.getGameName());
    }


}
