package com.sobot.chat.widget.attachment;

import static com.pocket.doraemon.SystemBarUtilsKt.getScreenSize;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sisyphe.toolkit.PixelUtil;
import com.sobot.chat.api.model.SobotFileModel;
import com.sobot.chat.utils.LogUtils;

import java.util.ArrayList;

/**
 * 附件 适配器
 */
public class FileAttachmentAdapter extends RecyclerView.Adapter<FileAttachmentAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<SobotFileModel> arrayList;
    private final int fileColor;
    private final AttachmentView.Listener clickListener;

    public FileAttachmentAdapter(Context context, ArrayList<SobotFileModel> arrayList, int fileNameColor, AttachmentView.Listener clickListener) {
        this.context = context;
        this.arrayList = arrayList;
        fileColor = fileNameColor;
        this.clickListener = clickListener;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = new AttachmentView(context);
        int mWidth = (getScreenSize()[0] - PixelUtil.roundPx(60)) / 3;
        ViewGroup.LayoutParams layoutParams = new FrameLayout.LayoutParams(mWidth, PixelUtil.roundPx(85));
        view.setLayoutParams(layoutParams);
        ViewHolder viewHolder = new ViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {
        SobotFileModel fileModel = arrayList.get(i);
        viewHolder.attachmentView.setFileName(fileModel.getFileName());
        LogUtils.e(i + "\t" + fileModel.getFileType() + "\t" + fileModel.getFileUrl());
        viewHolder.attachmentView.setFileUrl(fileModel.getFileUrl());
        viewHolder.attachmentView.setFileTypeIcon(FileTypeConfig.getFileType(fileModel.getFileType()));
        viewHolder.attachmentView.setFileNameColor(fileColor);
        viewHolder.attachmentView.setPosition(i);
        viewHolder.attachmentView.setListener(clickListener);
        viewHolder.attachmentView.setFileModel(fileModel);


    }

    @Override
    public int getItemCount() {
        if (null == arrayList) {
            return 0;
        }
        return arrayList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final AttachmentView attachmentView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            attachmentView = (AttachmentView) itemView;
        }
    }
}
