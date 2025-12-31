package im.rightkinghts.ui.actionbar;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.os.Bundle;
import android.view.View;

import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.helper.MryDisplayHelper;
import im.rightkinghts.ui.hviews.search.MrySearchView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/11/27 13:51
 * last-modify-date:  2019/11/27 13:51
 * description: 带有searchView的基类，自带有显示 or 隐藏searchView功能
 */
public abstract class BaseSearchViewFragment extends BaseFragment implements MrySearchView.ISearchViewDelegate {

    protected MrySearchView searchView;
    protected boolean mblnMove = true;

    public BaseSearchViewFragment() {
        super();
    }

    public BaseSearchViewFragment(Bundle args) {
        super(args);
    }

    @Override
    public void onBeginSlide() {
        super.onBeginSlide();
        closeSearchView();
    }

    /**
     * 必须在子类中调用 super.createView(context) 而非 return super.createView(context)，或者自己主动调用
     */
    @Override
    public View createView(Context context) {
        searchView = getSearchView();
        initSearchView();
        return super.createView(context);
    }

    protected abstract MrySearchView getSearchView();

    /**
     *
     * @date 2019/11/18 10:23
     * <p>
     * @description 初始化搜索框
     */
    protected void initSearchView() {
        if (searchView != null) {
            searchView.setiSearchViewDelegate(this);
        }
    }

    /**
     * 开始展开or折叠
     *
     * @param focus true：已聚焦（状态为开始展开）  false：失去焦点（状态为折叠）
     */
    @Override
    public void onStart(boolean focus) {
        if(mblnMove) {
            if (focus) {
                hideTitle(fragmentView);
            } else {
                showTitle(fragmentView);
            }
        }
    }

    /**
     * searchView展开，搜索状态
     */
    @Override
    public void onSearchExpand() {
        //do nothing
    }

    /**
     * 是否允许折叠searchView
     *
     * @return true：允许  false：不允许
     */
    @Override
    public boolean canCollapseSearch() {
        return true;
    }

    /**
     * searchView折叠，恢复初始状态（未搜索状态）
     */
    @Override
    public void onSearchCollapse() {
        //do nothing
    }

    /**
     * 对输入的字符的监听
     *
     * @param value 输入的字符
     */
    @Override
    public void onTextChange(String value) {
        //do nothing
    }

    @Override
    public void onActionSearch(String trim) {

    }

    /**
     *
     * <p>
     *
     * @param rootView searchView的parent
     * @description: 隐藏标题栏actionBar
     */
    public void hideTitle(View rootView) {
        if (rootView == null) return;
        ObjectAnimator animator = ObjectAnimator.ofFloat(rootView, "translationY", 0, -ActionBar.getCurrentActionBarHeight());
        animator.setDuration(300);
        animator.start();
        if (actionBar != null) {
            actionBar.setVisibility(View.INVISIBLE);
        }

        RecyclerListView rv_list = rootView.findViewWithTag("rv_list");
        if(rv_list != null) {
            rootView.getLayoutParams().height = MryDisplayHelper.getScreenHeight(getParentActivity()) + ActionBar.getCurrentActionBarHeight();
            rv_list.getLayoutParams().height = rv_list.getHeight() + ActionBar.getCurrentActionBarHeight();
        }
    }

    /**
     *
     * <p>
     *
     * @param rootView searchView的parent
     * @description: 显示标题栏actionBar
     */
    public void showTitle(View rootView) {
        if (rootView == null) return;
        ObjectAnimator animator = ObjectAnimator.ofFloat(rootView, "translationY", -ActionBar.getCurrentActionBarHeight(), 0);
        animator.setDuration(300);
        animator.start();
        if (actionBar != null) {
            actionBar.setVisibility(View.VISIBLE);
        }

        RecyclerListView rv_list = rootView.findViewWithTag("rv_list");
        if(rv_list != null) {
            rootView.getLayoutParams().height = MryDisplayHelper.getScreenHeight(getParentActivity());
            rv_list.getLayoutParams().height = rv_list.getHeight() - ActionBar.getCurrentActionBarHeight();
        }
    }

    public void closeSearchView() {
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
        }
    }

    @Override
    public boolean onBackPressed() {
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
            return false;
        }
        return super.onBackPressed();
    }
}
