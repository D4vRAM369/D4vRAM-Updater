package io.github.d4vram369.updateit;

import android.app.job.JobParameters;
import android.app.job.JobService;

import java.util.concurrent.Future;

public final class SyncJob extends JobService {
    private Future<?> running;
    private JobParameters current;

    @Override public boolean onStartJob(JobParameters params) {
        current = params;
        running = Sync.refresh(this, false, () -> {
            if (params == current) {
                current = null;
                jobFinished(params, false);
            }
        });
        return true;
    }

    @Override public boolean onStopJob(JobParameters params) {
        current = null;
        if (running != null) running.cancel(true);
        return true;
    }
}
