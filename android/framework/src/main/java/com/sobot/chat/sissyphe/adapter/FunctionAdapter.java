package com.sobot.chat.sissyphe.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sisyphe.framework.R;
import com.sobot.chat.SobotUIConfig;
import com.sobot.chat.widget.kpswitch.view.ChattingPanelUploadView;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by chm
 * on 2020/12/10
 */
public class FunctionAdapter extends RecyclerView.Adapter<FunctionAdapter.ViewHolder> {

    private final Context mContext;

    private List<ChattingPanelUploadView.SobotPlusEntity> list = new ArrayList<>();

    public FunctionAdapter(Context context) {
        mContext = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_sobot_function_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final ChattingPanelUploadView.SobotPlusEntity bean = list.get(position);
        holder.itemImg.setImageResource(bean.iconResId);
        holder.itemMenu.setText(bean.name);
        holder.itemImg.setOnClickListener(v -> {
            if (SobotUIConfig.pulsMenu.sSobotPlusMenuListener != null) {
                SobotUIConfig.pulsMenu.sSobotPlusMenuListener.onClick(v, bean.action);
            }
        });
    }

    public void updateData(List<ChattingPanelUploadView.SobotPlusEntity> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private final ImageView itemImg;
        private final TextView itemMenu;

        public ViewHolder(View itemView) {
            super(itemView);
            itemImg = itemView.findViewById(R.id.item_function_img);
            itemMenu = itemView.findViewById(R.id.item_function_menu);
        }
    }
}
