package im.rightkinghts.ui.hui.adapter.grouping;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.view.View;
import android.widget.ImageView;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.expand.models.ExpandableGroup;
import im.rightkinghts.ui.expand.viewholders.GroupViewHolder;
import im.rightkinghts.ui.hcells.MryDividerCell;
import im.rightkinghts.ui.hviews.MryTextView;

public class GenreViewHolder extends GroupViewHolder {

    private MryTextView tvGenreName;
    private MryTextView tvGenreOnlineNumber;
    private ImageView ivArrow;
    private MryDividerCell divider;

    private ExpandableGroup genre;
    private int flatPosition;
    private List<? extends ExpandableGroup> groups;

    public GenreViewHolder(View itemView) {
        super(itemView);
        tvGenreName = itemView.findViewById(R.id.list_item_genre_name);
        tvGenreOnlineNumber = itemView.findViewById(R.id.list_item_genre_online_number);
        ivArrow = itemView.findViewById(R.id.list_item_genre_arrow);
        divider = itemView.findViewById(R.id.divider);
    }

    public void setGenreData(ExpandableGroup genre, int flatPosition, List<? extends ExpandableGroup> groups) {
        this.genre = genre;
        this.flatPosition = flatPosition;
        this.groups = groups;
        initData();
    }

    private void initData() {
        if (genre instanceof Genre) {
            tvGenreName.setText(genre.getTitle());
            tvGenreOnlineNumber.setText(((Genre) genre).getOnlineCount() + "/" + genre.getItemCount());
        }
        if (groups.size() == 1) {
            itemView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
            divider.setVisibility(View.GONE);
        } else {
            if (flatPosition == 0) {
                itemView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
            } else if (genre == groups.get(groups.size() - 1)) {
                divider.setVisibility(View.GONE);
                itemView.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
            }
        }
    }

    @Override
    public void expand() {
        animateExpand();
    }

    @Override
    public void collapse() {
        animateCollapse();
    }

    private void animateExpand() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(ivArrow, "rotation", 0f, 90f);
        animator.setDuration(300);
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                if (groups.size() == 1) {
                    itemView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                } else {
                    if (genre == groups.get(groups.size() - 1)) {
                        itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    } else {
                        divider.setVisibility(View.GONE);
                    }
                }
                animator.removeListener(this);
            }
        });
        animator.start();
    }

    private void animateCollapse() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(ivArrow, "rotation", 90f, 0f);
        animator.setDuration(300);
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (groups.size() == 1) {
                    itemView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                } else {
                    if (genre == groups.get(groups.size() - 1)) {
                        itemView.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else {
                        divider.setVisibility(View.VISIBLE);
                    }
                }
                animator.removeListener(this);
            }
        });
        animator.start();
    }
}