package com.torocus23.adapter;

import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.List;

/**
 * 大量Fragment问题，这种情况下显然是不能使用FragmentPagerAdapter了，它会缓存所有的Fragment实例；
 * 这时候就要使用FragmentStatePagerAdapter了
 */
public class FragmentAdapter extends FragmentPagerAdapter {

    private List<Fragment> mFragmentList;//各导航的Fragment
    private String[] mTitle; //导航的标题
    private FragmentManager fm;

    public FragmentAdapter(FragmentManager fragmentManager, List<Fragment> fragments){
        super(fragmentManager);
        this.fm = fragmentManager;
        this.mFragmentList = fragments;

    }
    public FragmentAdapter(FragmentManager fragmentManager, List<Fragment> fragments, String[] title){
        super(fragmentManager);
        this.mFragmentList = fragments;
        this.mTitle = title;

    }
    @Override
    public Fragment getItem(int position) {
        return mFragmentList.get(position);
    }

    @Override
    public int getCount() {
        return mFragmentList == null ? 0 : mFragmentList.size();
    }
    @Override
    public CharSequence getPageTitle(int position) {
        if(mTitle == null || mTitle.length ==0){
            return null;
        }else{
            return mTitle[position];
        }

    }


    @Override
    public Object instantiateItem(ViewGroup container, final int position) {
        Object obj = super.instantiateItem(container, position);
        return obj;
    }
}
