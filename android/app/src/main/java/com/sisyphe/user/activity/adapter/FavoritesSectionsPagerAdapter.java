package com.sisyphe.user.activity.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.List;

/**
 * com.zhehe.sisyphe.ui.adapter
 */
public class FavoritesSectionsPagerAdapter extends FragmentPagerAdapter {
    private final List<Fragment> fragmentList;

    public FavoritesSectionsPagerAdapter(@NonNull FragmentManager fm, List<Fragment> list) {
        super(fm);
        this.fragmentList = list;
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        return fragmentList.get(position);
    }

    @Override
    public int getCount() {
        return fragmentList.size();
    }
}
