package im.rightkinghts.ui;

import android.content.Context;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.utils.number.NumberUtil;

public class IpChangeActivity extends BaseFragment {

    private TextView doneTextBtn;
    private final int done = 1;

    private TextView tvChangeIp;
    private TextView tvChangePort;

    @Override
    public boolean onFragmentCreate() {
        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_change_ip_layout, null, false);
        useButterKnife();
        initActionBar();
        initView();
        return fragmentView;
    }

    private void initView(){
        tvChangeIp =  fragmentView.findViewById(R.id.et_ip_text);
        tvChangePort =  fragmentView.findViewById(R.id.et_port_text);
    }


    private void initActionBar() {
        actionBar.setTitle("IP切换");
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        ActionBarMenu menu = actionBar.createMenu();
        doneTextBtn = new TextView(getParentActivity());
        doneTextBtn.setText("完成");
        doneTextBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        doneTextBtn.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        doneTextBtn.setGravity(Gravity.CENTER_VERTICAL);
        menu.addItemView(done, doneTextBtn);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == done) {
                    changeIp();
                    finishFragment();
                }
            }
        });
    }


    private void changeIp() {
        String ip = tvChangeIp.getText().toString();
        String port = tvChangePort.getText().toString();
        if (!TextUtils.isEmpty(ip) && !TextUtils.isEmpty(port) && NumberUtil.isNumber(port)) {
            ConnectionsManager.getInstance(UserConfig.selectedAccount).applyDatacenterAddress(2, ip, Integer.parseInt(port));
            ConnectionsManager.getInstance(UserConfig.selectedAccount).resumeNetworkMaybe();
        } else {
            ToastUtils.show("请检查输入的地址和端口");
        }
    }

}
