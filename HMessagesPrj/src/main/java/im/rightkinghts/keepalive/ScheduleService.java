package im.rightkinghts.keepalive;

import android.annotation.TargetApi;
import android.app.job.JobParameters;
import android.app.job.JobService;
import android.content.Intent;
import android.os.Build;

import im.rightkinghts.messenger.FileLog;

@TargetApi(Build.VERSION_CODES.LOLLIPOP)
public class ScheduleService extends JobService {

    @Override
    public boolean onStartJob(JobParameters params) {
        FileLog.d("ScheduleService ---> onStartJob(): params = [" + params + "]");
        Intent intent = new Intent(getApplicationContext(), DaemonService.class);
        startService(intent);
        jobFinished(params, false);
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        FileLog.d("ScheduleService ---> onStopJob(): params = [" + params + "]");
        return false;
    }
}
