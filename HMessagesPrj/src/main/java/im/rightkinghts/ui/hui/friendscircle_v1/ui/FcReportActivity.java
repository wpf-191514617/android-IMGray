package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import im.rightkinghts.javaBean.fc.RequestFcReportBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.ColorTextView;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.player.utils.Utils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;


/**
 * Copyright (C), 2020,
 *
 *
 *
 * @version: 1.0
 * @create-date: 2020/9/21 16:36
 * @last-modify-date: 2020/9/21 16:36
 * @description:
 */
public class FcReportActivity extends CommFcActivity {

    private FrameLayout container;
    private ImageView img_report1;
    private ImageView img_report2;
    private ImageView img_report3;
    private ImageView img_report4;

    private LinearLayout lin_report1;
    private LinearLayout lin_report2;
    private LinearLayout lin_report3;
    private LinearLayout lin_report4;

    private ColorTextView submit;

    private RequestFcReportBean mRequestFcReportBean;


    private long ForumID;//朋友圈id
    private int ReportType = 0;//举报类型

    private static final String TAG= FcReportActivity.class.getSimpleName();

    public FcReportActivity(long ForumID) {
        this.ForumID = ForumID;
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_friends_cricle_report;
    }

    protected void initActionBar() {
        actionBar.setTitle(LocaleController.getString("friends_circle_report",  R.string.friends_circle_report));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }


    @Override
    protected void initView() {

        initActionBar();
        container = fragmentView.findViewById(R.id.container);
        container.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        submit = fragmentView.findViewById(R.id.submit);
        lin_report1 = fragmentView.findViewById(R.id.lin_report1);
        lin_report2 = fragmentView.findViewById(R.id.lin_report2);
        lin_report3 = fragmentView.findViewById(R.id.lin_report3);
        lin_report4= fragmentView.findViewById(R.id.lin_report4);
        lin_report1.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        lin_report2.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        lin_report3.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        lin_report4.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        img_report1 = fragmentView.findViewById(R.id.img_report1);
        img_report2 = fragmentView.findViewById(R.id.img_report2);
        img_report3 = fragmentView.findViewById(R.id.img_report3);
        img_report4 = fragmentView.findViewById(R.id.img_report4);

        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{mContext.getResources().getColor(R.color.color_87DFFA),mContext.getResources().getColor(R.color.color_2ECEFD)});
        gradientDrawable.setCornerRadius(AndroidUtilities.dp(50));
        gradientDrawable.setShape(GradientDrawable.RECTANGLE);

        submit.setBackground(gradientDrawable);
        submit.setAlpha(0.5f);

        //色情低俗
        fragmentView.findViewById(R.id.lin_report1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeImgStatus(1);
            }
        });
        //政治敏感
        fragmentView.findViewById(R.id.lin_report2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeImgStatus(2);
            }
        });
        //违法
        fragmentView.findViewById(R.id.lin_report3).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeImgStatus(3);
            }
        });
        //其他
        fragmentView.findViewById(R.id.lin_report4).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeImgStatus(4);
            }
        });


        fragmentView.findViewById(R.id.submit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //提交
                doReport();

            }
        });

    }

    private void changeImgStatus(int position) {
        submit.setAlpha(1f);
        img_report1.setVisibility(View.GONE);
        img_report2.setVisibility(View.GONE);
        img_report3.setVisibility(View.GONE);
        img_report4.setVisibility(View.GONE);
        switch (position) {
            case 1:
                img_report1.setVisibility(View.VISIBLE);
                ReportType = 1;
                break;
            case 2:
                img_report2.setVisibility(View.VISIBLE);
                ReportType = 2;
                break;
            case 3:
                img_report3.setVisibility(View.VISIBLE);
                ReportType = 3;
                break;
            case 4:
                img_report4.setVisibility(View.VISIBLE);
                ReportType = 4;
                break;

        }

    }

    @Override
    protected void initData() {

    }

    /**
     * 举报
     */
    private void doReport() {
        if (ReportType == 0) {
            FcToastUtils.show(R.string.firendscircle_choose_report_type);
            return;
        }

//        RequestBody requestBody = JsonCreateUtils.build()
//                .addParam("UserID", getUserConfig().getCurrentUser().id)
//                .addParam("ForumID", ForumID)
//                .addParam("ReportString", ReportType + "")
//                .addParam("ReportType", ReportType)
//                .getHttpBody();
//        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doReport(requestBody);
//        RxHelper.getInstance().sendRequestNoData(TAG, observable, responseNoData -> {
//            if(responseNoData.isState()) {
//                finishFragment();
//            }
//            FcToastUtils.show(responseNoData.Message);
//        }, throwable -> FcToastUtils.show(RxHelper.getInstance().getErrorInfo(throwable)));

//        有网的情况,提示成功，没有的时候提示失败
        if (Utils.isConnected(mContext)){
            FcToastUtils.show(LocaleController.getString("fc_reportsuc",R.string.fc_reportsuc));
        }else {
            FcToastUtils.show(LocaleController.getString("fc_reportfail",R.string.fc_reportfail));

        }


    }
}
