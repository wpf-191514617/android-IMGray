package im.rightkinghts.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import com.google.android.exoplayer2.util.Log;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;

@Deprecated
public class TestActivity extends BaseFragment {

    /*
    * 1、适配创建频道时GROUP_REPEAT_CREATE错误码
    * 2、修改朋友圈删除评论底部弹窗删除按钮颜色
    * 3、修改朋友圈评论回复成功失败提示
    * 4、添加模拟器判断
    * 5、修改是否保留未发布朋友圈提示按钮的文字和颜色
    *
    *
    *
    *
    *
    *
    *
    *
    * */



    int num = 0;
    int p = 0;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Test");

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

       /* FrameLayout frameLayout = new FrameLayout(context);
        fragmentView = frameLayout;

        MediaActionDrawable actionDrawable2 = new MediaActionDrawable();
        actionDrawable2.setIcon(MediaActionDrawable.ICON_DOWNLOAD, false);

        frameLayout.addView(new EnterMenuView(context), LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 242));*/
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_test, null, false);

        fragmentView.setBackgroundColor(0xff00ffff);
        fragmentView.findViewById(R.id.siView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.e("------->"," xxxxx");
            }
        });

        /*ImageView imageView = new ImageView(context);
        imageView.setImageDrawable(actionDrawable2);
        actionDrawable2.setDelegate(imageView::invalidate);
        frameLayout.addView(imageView, LayoutHelper.createFrame(48, 48, Gravity.CENTER));
        frameLayout.setOnClickListener(v -> {
            int icon = actionDrawable2.getCurrentIcon();
            boolean animated = true;
            if (icon == MediaActionDrawable.ICON_DOWNLOAD) {
                icon = MediaActionDrawable.ICON_CANCEL;
            } else if (icon == MediaActionDrawable.ICON_CANCEL) {
                icon = MediaActionDrawable.ICON_PLAY;
            } else if (icon == MediaActionDrawable.ICON_PLAY) {
                icon = MediaActionDrawable.ICON_DOWNLOAD;
                animated = false;
            }
            actionDrawable2.setIcon(icon, animated);
        });*/

        return fragmentView;
    }
}
