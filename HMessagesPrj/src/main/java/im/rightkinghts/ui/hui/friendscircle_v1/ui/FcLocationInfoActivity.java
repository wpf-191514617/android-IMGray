package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import im.rightkinghts.javaBean.fc.FcLocationInfoBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * 朋友圈定位详情
 */
public class FcLocationInfoActivity extends BaseFragment {

    private Context mContext;
    private TextView tv_location_name;
    private TextView tv_location_address;
    private FcLocationInfoBean fcLocationInfoBean;
    private LinearLayout ll_location_address;

    public FcLocationInfoActivity(FcLocationInfoBean fcLocationInfoBean) {
        this.fcLocationInfoBean = fcLocationInfoBean;
    }

    @Override
    public View createView(Context context) {
        mContext = context;
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_friends_cricle_location_info, null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initView();
        initData();
        return fragmentView;
    }

    private void initData() {
        if (fcLocationInfoBean != null) {
            String locationName = fcLocationInfoBean.getLocationName();
            String locationAddress = fcLocationInfoBean.getLocationAddress();
            String locationCity = fcLocationInfoBean.getLocationCity();
            if (!TextUtils.isEmpty(locationName)) {
                if (TextUtils.equals(locationName, locationAddress)) {
                    tv_location_name.setText(locationName);
                    ll_location_address.setVisibility(View.GONE);
                } else {
                    if (!TextUtils.isEmpty(locationName)) {
                        if (!TextUtils.isEmpty(locationCity) && !TextUtils.equals(locationName, locationCity)) {
                            locationName = locationCity.replace("市", "") + "·" + locationName;
                        }
                        tv_location_name.setText(locationName);
                    }
                    if (TextUtils.isEmpty(locationAddress)) {
                        ll_location_address.setVisibility(View.GONE);
                    } else {
                        tv_location_address.setText(locationAddress);
                    }
                }
            }
        }
    }


    private void initView() {
        tv_location_name = fragmentView.findViewById(R.id.tv_location_name);
        ll_location_address = fragmentView.findViewById(R.id.ll_location_address);
        tv_location_address = fragmentView.findViewById(R.id.tv_location_address);
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("friendscircle_location_info_title", R.string.friendscircle_location_info_title));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        if (AndroidUtilities.isTablet()) {
            actionBar.setOccupyStatusBar(false);
        }
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

    }

}
