package com.sisyphe.framework.widget.flow.adapter;

import android.view.View;

import com.sisyphe.framework.widget.flow.SingleAvgFlowLayout;
import com.troy.Trojan;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class SingleAvgFlowAdapter<T> {

    public static final Trojan trojan = Trojan.Companion.getFactory(SingleAvgFlowAdapter.class);
    private final List<T> mTagDatas;
    @Deprecated
    private final HashSet<Integer> mCheckedPosList = new HashSet<Integer>();
    public OnDataChangedListener mOnDataChangedListener;

    public SingleAvgFlowAdapter(List<T> datas) {
        mTagDatas = datas;
    }

    @Deprecated
    public SingleAvgFlowAdapter(T[] datas) {
        mTagDatas = new ArrayList<T>(Arrays.asList(datas));
    }

    public void setOnDataChangedListener(OnDataChangedListener listener) {
        mOnDataChangedListener = listener;
    }

    @Deprecated
    public void setSelectedList(int... poses) {
        Set<Integer> set = new HashSet<>();
        for (int pos : poses) {
            set.add(pos);
        }
        setSelectedList(set);
    }

    @Deprecated
    public void setSelectedList(Set<Integer> set) {
        mCheckedPosList.clear();
        if (set != null) {
            mCheckedPosList.addAll(set);
        }
        notifyDataChanged();
    }

    @Deprecated
    public HashSet<Integer> getPreCheckedList() {
        return mCheckedPosList;
    }

    public int getCount() {
        return mTagDatas == null ? 0 : mTagDatas.size();
    }

    public void notifyDataChanged() {
        if (mOnDataChangedListener != null)
            mOnDataChangedListener.onChanged();
    }

    public T getItem(int position) {
        return mTagDatas.get(position);
    }

    public abstract View getView(SingleAvgFlowLayout parent, int position, T t);

    public void onSelected(int position, View view) {
        trojan.debug("onSelected " + position);
    }

    public void unSelected(int position, View view) {
        trojan.debug("unSelected " + position);
    }

    public boolean setSelected(int position, T t) {
        return false;
    }

    public interface OnDataChangedListener {
        void onChanged();
    }

}
