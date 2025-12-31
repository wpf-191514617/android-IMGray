package im.rightkinghts.ui.hcells;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hui.friendscircle_v1.glide.GlideUtils;

/**
 * 个人信息----朋友圈item
 */
public class PhotoCell extends RelativeLayout implements View.OnClickListener {
    private TextView tvPhotoCellName;
    private ImageView ivPic1;
    private ImageView ivPic2;
    private ImageView ivPic3;
    private ImageView ivPic4;
    private Context context;
    private ArrayList<String> urls;
    private View divider;

    public PhotoCell(@NonNull Context context) {
        this(context, null);
    }

    public PhotoCell(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PhotoCell(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initCell(context);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {

        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private void initCell(Context context) {
        this.context = context;
        LayoutInflater.from(context).inflate(R.layout.item_photo_cell, this);
        tvPhotoCellName = findViewById(R.id.tv_photo_cell_name);
        tvPhotoCellName.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvPhotoCellName.setTextSize(14);
        tvPhotoCellName.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);

        divider = findViewById(R.id.divider);

        ivPic1 = findViewById(R.id.iv_pic1);
        ivPic2 = findViewById(R.id.iv_pic2);
        ivPic3 = findViewById(R.id.iv_pic3);
        ivPic4 = findViewById(R.id.iv_pic4);
    }

    public void setData(ArrayList<String> urls) {
        ivPic1.setVisibility(GONE);
        ivPic2.setVisibility(GONE);
        ivPic3.setVisibility(GONE);
        ivPic4.setVisibility(GONE);
        if (urls != null && urls.size() > 0) {
            Collections.reverse(urls);
            this.urls = urls;
            for (int i = 0; i < urls.size(); i++) {
                if (i == 0) {
                    ivPic1.setOnClickListener(this);
                    ivPic1.setVisibility(TextUtils.isEmpty(urls.get(i)) ? GONE : VISIBLE);
                    GlideUtils.getInstance().load(urls.get(i), context, ivPic1, R.drawable.fc_default_pic);
                } else if (i == 1) {
                    ivPic2.setOnClickListener(this);
                    ivPic2.setVisibility(TextUtils.isEmpty(urls.get(i)) ? GONE : VISIBLE);
                    GlideUtils.getInstance().load(urls.get(i), context, ivPic2, R.drawable.fc_default_pic);
                } else if (i == 2) {
                    ivPic3.setOnClickListener(this);
                    ivPic3.setVisibility(TextUtils.isEmpty(urls.get(i)) ? GONE : VISIBLE);
                    GlideUtils.getInstance().load(urls.get(i), context, ivPic3, R.drawable.fc_default_pic);
                } else if (i == 3) {
                    ivPic4.setOnClickListener(this);
                    ivPic4.setVisibility(TextUtils.isEmpty(urls.get(i)) ? GONE : VISIBLE);
                    GlideUtils.getInstance().load(urls.get(i), context, ivPic4, R.drawable.fc_default_pic);
                }

            }
        }
    }

    public void setText(String name, boolean needDivider) {
        if (tvPhotoCellName != null) {
            tvPhotoCellName.setText(TextUtils.isEmpty(name) ? "" : name);
        }
        if (divider != null) {
            divider.setVisibility(needDivider ? VISIBLE : GONE);
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_pic1:
                if (listener != null && urls.size() >= 1) {
                    listener.onPhotoClick(ivPic1, 0, urls.get(0));
                }
                break;
            case R.id.iv_pic2:
                if (listener != null && urls.size() >= 2) {
                    listener.onPhotoClick(ivPic2, 1, urls.get(1));
                }
                break;
            case R.id.iv_pic3:
                if (listener != null && urls.size() >= 3) {
                    listener.onPhotoClick(ivPic3, 2, urls.get(2));
                }
                break;
            case R.id.iv_pic4:
                if (listener != null && urls.size() >= 4) {
                    listener.onPhotoClick(ivPic4, 3, urls.get(3));
                }
                break;
        }
    }

    public interface OnPhotoCellClickListener {
        void onPhotoClick(ImageView view, int position, String url);
    }

    private OnPhotoCellClickListener listener;

    public void setListener(OnPhotoCellClickListener listener) {
        this.listener = listener;
    }
}
