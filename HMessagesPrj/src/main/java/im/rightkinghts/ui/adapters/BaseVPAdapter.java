package im.rightkinghts.ui.adapters;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/11/15 17:47
 * last-modify-date:  2019/11/15 17:47
 * description:
 */
public class BaseVPAdapter<T> extends FragmentStatePagerAdapter {

    private List<T> mData;
    private List<Fragment> mFragments;

    public BaseVPAdapter(FragmentManager fm, T... mData) {
        this(fm, new ArrayList<>(Arrays.asList(mData)));
    }

    public BaseVPAdapter(FragmentManager fm, List<T> mData) {
        this(fm, mData, null);
    }

    public BaseVPAdapter(FragmentManager fm, List<T> mData, List<Fragment> mFragments) {
        super(fm);
        this.mData = mData;
        this.mFragments = mFragments;
    }

    public Fragment getIMItem(int position) {
        return null;
    }

    @Override
    public Fragment getItem(int position) {
        if (mFragments != null && position >= 0 && position < mFragments.size()) {
            return mFragments.get(position);
        }
        return getIMItem(position);
    }

    @Override
    public int getItemPosition(@NonNull Object object) {
        return POSITION_NONE ;
    }

    @Override
    public int getCount() {
        return mData == null ? 0 : mData.size();
    }

    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {
        return mData != null ? mData.get(position).toString() : "";
    }

    public void setData(List<T> mData) {
        this.mData = mData;
    }

    @Nullable
    public T getDataItem(int position) {
        return mData != null && position >= 0 && position <= mData.size() ? mData.get(position) : null;
    }

    public void setDataAndNotify(List<T> mData) {
        this.mData = mData;
        notifyDataSetChanged();
    }

    public void destroy() {
        if (mFragments != null) {
            mFragments = null;
        }
        if (mData != null) {
            mData = null;
        }
    }
}
