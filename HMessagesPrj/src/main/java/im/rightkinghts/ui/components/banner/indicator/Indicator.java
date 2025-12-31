package im.rightkinghts.ui.components.banner.indicator;

import android.view.View;

import androidx.annotation.NonNull;

import im.rightkinghts.ui.components.banner.config.IndicatorConfig;
import im.rightkinghts.ui.components.banner.listener.OnPageChangeListener;

public interface Indicator extends OnPageChangeListener {
    @NonNull
    View getIndicatorView();

    IndicatorConfig getIndicatorConfig();

    void onPageChanged(int count, int currentPosition);

}
