package com.example.aaa.androidpro005.Utils;

import android.support.v4.view.PagerAdapter;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

/**
 * Created by aaa on 2021/6/13.
 */

public class ViewPagerAdapter extends PagerAdapter {

    ArrayList<View> mViewList;

    public ViewPagerAdapter(ArrayList<View> mViewList) {
        this.mViewList = mViewList;
    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        container.addView(mViewList.get(position));
        return mViewList.get(position);
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView(mViewList.get(position));
    }

    @Override
    public int getCount() {
        return mViewList.size();
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view==object;
    }
}
