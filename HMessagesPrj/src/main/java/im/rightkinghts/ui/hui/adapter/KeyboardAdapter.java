package im.rightkinghts.ui.hui.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/3 17:10
 * @description:
 */

public class KeyboardAdapter extends BaseAdapter {

    private List<Integer> mNumbers;
    private Context mContext;

    public KeyboardAdapter(List<Integer> mNumbers, Context mContext) {
        this.mNumbers = mNumbers;
        this.mContext = mContext;
    }

    @Override
    public int getCount() {
        return mNumbers != null ? mNumbers.size() : 0;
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

    class ViewHolder {
        TextView tvNumber;
        ImageView ivDelete;
    }
}
