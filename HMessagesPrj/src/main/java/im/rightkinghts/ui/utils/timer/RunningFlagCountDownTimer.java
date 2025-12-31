package im.rightkinghts.ui.utils.timer;

import android.os.CountDownTimer;

/**
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/7/24 10:38
 * @last-modified-date: 2021/7/24 10:38
 * @description: 带有是否正在运行标志的倒计时器
 */
public class RunningFlagCountDownTimer extends CountDownTimer {
    private boolean isRunning;
    private long currentUntilFinishedMills;

    public RunningFlagCountDownTimer(long millisInFuture, long countDownInterval) {
        super(millisInFuture, countDownInterval);
    }

    public void startInternal() {
        isRunning = true;
        start();
    }

    public void cancelInternal() {
        isRunning = false;
        try {
            cancel();
        } catch (Exception e) {
        }
    }

    @Override
    public void onTick(long millisUntilFinished) {
        isRunning = true;
        currentUntilFinishedMills = millisUntilFinished;
    }

    @Override
    public void onFinish() {
        isRunning = false;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public long getCurrentUntilFinishedMills() {
        return currentUntilFinishedMills;
    }
}
