package im.rightkinghts.ui.hui.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.viewpager.widget.PagerAdapter;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;

public class WatchUserPagerAdapter extends PagerAdapter {
    private List<TLRPC.User> list;
    private Context context;

    public WatchUserPagerAdapter(Context context, List<TLRPC.User> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }


    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }


    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        BackupImageView iv = new BackupImageView(context);
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        TLRPC.User user = list.get(position);
        if(user != null) {
            avatarDrawable.setInfo(user);
            iv.setRoundRadius(AndroidUtilities.dp(25));
            iv.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
        }
        container.addView(iv);
        return iv;
    }

    @Override
    public float getPageWidth(int position) {
        if (AndroidUtilities.isScreenOriatationPortrait(context))
            return 0.37f;
        else
            return 0.1f;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((View) object);
    }
}
