package im.rightkinghts.ui.hui.mine;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.MryTextView;

public class FeedbackActivity extends BaseFragment {


    @BindView(R.id.mryFeedTitle)
    MryTextView mryFeedTitle;
    @BindView(R.id.etFeedDescText)
    EditText etFeedDescText;
    @BindView(R.id.btnFeedSubmit)
    Button btnFeedSubmit;
    @BindView(R.id.tvFeedPromt)
    TextView tvFeedPromt;

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_feed_back_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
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
        mryFeedTitle.setBold();
        mryFeedTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        mryFeedTitle.setText("问题或建议（不少于5个字）");

        tvFeedPromt.setBackgroundColor(0xFFF74C31);
        tvFeedPromt.setVisibility(View.GONE);

        etFeedDescText.setHint("请输入描述性文字（必填）");
        etFeedDescText.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        etFeedDescText.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(7.5f), Theme.getColor(Theme.key_windowBackgroundWhite)));

        btnFeedSubmit.setText("提交");
        btnFeedSubmit.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        btnFeedSubmit.setBackground(Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(7.5f), Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)));
    }


    private void submitInfomation() {
        String info = etFeedDescText.getText().toString().trim();
        if (TextUtils.isEmpty(info)) {
            tvFeedPromt.setText("请填写描述文字");
            tvFeedPromt.setVisibility(View.VISIBLE);
            mryFeedTitle.setVisibility(View.GONE);
            AndroidUtilities.runOnUIThread(() -> {
                tvFeedPromt.setVisibility(View.GONE);
                mryFeedTitle.setVisibility(View.VISIBLE);
            }, 2000);

        } else if (info.length() < 5) {
            tvFeedPromt.setText("请填写不低于5个字的描述");
            tvFeedPromt.setVisibility(View.VISIBLE);
            mryFeedTitle.setVisibility(View.GONE);
            AndroidUtilities.runOnUIThread(() -> {
                tvFeedPromt.setVisibility(View.GONE);
                mryFeedTitle.setVisibility(View.VISIBLE);
            }, 2000);
        } else {
            tvFeedPromt.setVisibility(View.GONE);
            mryFeedTitle.setVisibility(View.VISIBLE);
        }
    }


    @OnClick(R.id.btnFeedSubmit)
    public void onViewClicked() {
        submitInfomation();
    }
}
