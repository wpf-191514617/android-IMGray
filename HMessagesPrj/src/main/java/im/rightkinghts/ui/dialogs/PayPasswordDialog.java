package im.rightkinghts.ui.dialogs;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/11/19 13:42
 * @description: 支付密码弹出窗
 */

public class PayPasswordDialog extends BottomSheetDialog {

    private Context mContext;

    private TextView[] mTvPasswords = new TextView[6];
    private ImageView mIvBack;
    private TextView mTvForgotPassword;
    private GridView mGvBtn;
    private List<Integer> mNumbers = new ArrayList<>();
    private int notEmptyTvCount;
    private OnInputDoneListener mOnInputDoneListener;
    private OnForgotClickListener mOnForgotClickListener;

    public PayPasswordDialog(@NonNull Context context) {
        super(context);
        mContext = context;
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_pay_password, null);
        setContentView(view);
        setCancelable(false);
        Window window = getWindow();
        window.findViewById(R.id.design_bottom_sheet).setBackgroundResource(android.R.color.transparent);
        window.setGravity(Gravity.BOTTOM);
        WindowManager wm = ((Activity) context).getWindowManager();
        Display display = wm.getDefaultDisplay();
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = display.getWidth();
        window.setAttributes(lp);
        initView(window);
        initData();
    }

    private void initView(Window window) {
        mIvBack = window.findViewById(R.id.iv_back);
        mIvBack.setOnClickListener(v -> dismiss());
        TextView tvTitle = window.findViewById(R.id.tv_title);
        tvTitle.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        mTvForgotPassword = window.findViewById(R.id.tv_forgot_password);
        mTvForgotPassword.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        mTvForgotPassword.setOnClickListener(v -> {
            if (mOnForgotClickListener!= null) {
                mOnForgotClickListener.onClick(v);
            }
        });

        mTvPasswords[0] = window.findViewById(R.id.tv_password_1);
        mTvPasswords[1] = window.findViewById(R.id.tv_password_2);
        mTvPasswords[2] = window.findViewById(R.id.tv_password_3);
        mTvPasswords[3] = window.findViewById(R.id.tv_password_4);
        mTvPasswords[4] = window.findViewById(R.id.tv_password_5);
        mTvPasswords[5] = window.findViewById(R.id.tv_password_6);

        mGvBtn = window.findViewById(R.id.gv_btn);
        mGvBtn.setAdapter(new MyAdapter());
        mGvBtn.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 9 || position == 10) {
                if (notEmptyTvCount == mTvPasswords.length) {
                    return;
                }
                for (TextView textView : mTvPasswords) {
                    if (TextUtils.isEmpty(textView.getText())) {
                        textView.setText(String.valueOf(mNumbers.get(position)));
                        notEmptyTvCount++;
                        break;
                    }
                }
                if (notEmptyTvCount == mTvPasswords.length) {
                    StringBuilder password = new StringBuilder();
                    for (TextView textView : mTvPasswords) {
                        String text = textView.getText().toString();
                        if (!TextUtils.isEmpty(text)) {
                            password.append(text);
                        }
                    }
                    if (mOnInputDoneListener != null) {
                        mOnInputDoneListener.onCompleteDelegate(password.toString());
                    }
                }
            } else if (position == 11) {
                if (notEmptyTvCount == 0) {
                    return;
                }
                for (int i = mTvPasswords.length - 1; i >= 0; i--) {
                    if (!TextUtils.isEmpty(mTvPasswords[i].getText())) {
                        mTvPasswords[i].setText(null);
                        notEmptyTvCount--;
                        break;
                    }
                }
            }
        });
    }

    private void initData() {
        for (int i = 1; i < 10;i++) {
            mNumbers.add(i);
        }
        mNumbers.add(-10);
        mNumbers.add(0);
        mNumbers.add(-11);
    }

    public void setOnInputDoneListener(OnInputDoneListener listener) {
        mOnInputDoneListener = listener;
    }

    public interface OnInputDoneListener {
        void onCompleteDelegate(String pwd);
    }

    public void setOnForgotClickListener(OnForgotClickListener listener) {
        mOnForgotClickListener = listener;
    }

    public interface OnForgotClickListener {
        void onClick(View v);
    }

    private class MyAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return mNumbers.size();
        }

        @Override
        public Integer getItem(int position) {
            return mNumbers.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = View.inflate(mContext, R.layout.item_password_number, null);
                holder = new ViewHolder();
                holder.tvNumber = convertView.findViewById(R.id.btn_number);
                holder.ivDelete = convertView.findViewById(R.id.iv_delete);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }
            if (position < 9 || position == 10) {
                holder.tvNumber.setText(String.valueOf(mNumbers.get(position)));
                holder.tvNumber.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
            } else if (position == 9) {
                holder.tvNumber.setVisibility(View.INVISIBLE);
            } else if (position == 11) {
                holder.tvNumber.setVisibility(View.INVISIBLE);
                holder.ivDelete.setVisibility(View.VISIBLE);
            }
            return convertView;
        }
    }

    class ViewHolder {
        TextView tvNumber;
        ImageView ivDelete;
    }
}
