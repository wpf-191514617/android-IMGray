package im.rightkinghts.ui.hui.visualcall;

import android.widget.TextView;

import java.util.Timer;
import java.util.TimerTask;


public class DynamicPoint {
    private int iCount = 0;
    private Timer timer = new Timer();
    private TimerTask timerTask;

    public void animForWaitting(String strText, TextView textView) {
        iCount = 0;
        if(timerTask != null)
            timerTask.cancel();

        timerTask = new TimerTask() {
            @Override
            public void run() {
                ThreadUtils.runOnUiThread(() -> {
                    if (iCount % 4 == 0)
                        textView.setText(strText);
                    else if (iCount % 4 == 1)
                        textView.setText(strText + ".");
                    else if (iCount % 4 == 2)
                        textView.setText(strText + "..");
                    else if (iCount % 4 == 3)
                        textView.setText(strText + "...");
                    iCount++;
                });
            }
        };
        timer.schedule(timerTask, 0, 1000);

    }

    public void release(){
        timer.cancel();
        timer.purge();
    }

    public void cancel(){
        if(timerTask != null)
            timerTask.cancel();
    }
}
