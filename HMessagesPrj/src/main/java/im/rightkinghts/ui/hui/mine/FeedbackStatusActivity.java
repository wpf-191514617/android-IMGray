package im.rightkinghts.ui.hui.mine;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.hviews.MryTextView;

public class FeedbackStatusActivity extends BaseFragment {


    @BindView(R.id.ivFeedStatusImg)
    ImageView ivFeedStatusImg;
    @BindView(R.id.mryFeedStatusText)
    MryTextView mryFeedStatusText;
    @BindView(R.id.mryFeedDescText)
    MryTextView mryFeedDescText;
    @BindView(R.id.btnFinish)
    Button btnFinish;

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_feed_back_success_layout, null, false);
        useButterKnife();
        initActionBar();
        initView();
        return fragmentView;
    }


    private void initActionBar() {
        actionBar.setTitle("反馈问题或建议");
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

    private void initView() {
    }

    @OnClick(R.id.btnFinish)
    public void onViewClicked() {
        finishFragment();
    }
}
