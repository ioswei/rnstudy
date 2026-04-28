package com.sisyphe.framework.widget.adapter;

import android.graphics.Color;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sisyphe.framework.R;
import com.sisyphe.gaea.entity.AreaEntity;
import com.sisyphe.gaea.pojo.response.AddressResponseX;

import java.util.List;

/**
 * 省
 */
public class SelectProvinceAdapter extends BaseQuickAdapter<AreaEntity, BaseViewHolder> {

    public SelectProvinceAdapter(@Nullable List<AreaEntity> data) {
        super(R.layout.lib_framework_address_item_select_city, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, AreaEntity item) {
        TextView tvTitle = helper.getView(R.id.tv_title);
        ImageView imgSelect = helper.getView(R.id.img_select);
        tvTitle.setText(item.getName());
        if (item.getName().contains("澳门") || item.getName().contains("台湾") || item.getName().contains("香港")) {
            imgSelect.setVisibility(View.GONE);
            tvTitle.setTextColor(Color.parseColor("#A6000000"));
        } else {
            if (item.isSelect()) {
                imgSelect.setVisibility(View.VISIBLE);
                tvTitle.setTextColor(Color.parseColor("#046626"));
            } else {
                imgSelect.setVisibility(View.GONE);
                tvTitle.setTextColor(Color.parseColor("#A6000000"));
            }
        }
    }


    public void updateData(int position) {
        if (position == -1) {
            return;
        }
        List<AreaEntity> items = getData();
        for (int i = 0; i < items.size(); i++) {
            items.get(i).setSelect(i == position);
        }
        replaceData(items);
    }

}
