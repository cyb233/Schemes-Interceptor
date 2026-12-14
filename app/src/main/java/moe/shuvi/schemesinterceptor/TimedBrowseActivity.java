package moe.shuvi.schemesinterceptor;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.TimeUnit;

/** A visible Scheme handler with a stopwatch that tracks foreground time. */
public final class TimedBrowseActivity extends AppCompatActivity {
    private static final long TICK_MILLIS = 50L;
    private static final String STATE_ELAPSED_MILLIS = "elapsed_millis";
    private static final String STATE_AUTO_RETURN_MILLIS = "auto_return_millis";
    private static final int[] AUTO_RETURN_SECONDS = {15, 30, 46, 60};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long elapsedMillis;
    private long resumedAtMillis;
    private long autoReturnMillis;
    private TextView elapsedTime;
    private Button[] autoReturnButtons;
    private ColorStateList[] defaultButtonTextColors;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            long currentElapsed = elapsedMillis + SystemClock.elapsedRealtime() - resumedAtMillis;
            if (autoReturnMillis > 0L && currentElapsed >= autoReturnMillis) {
                finish();
                return;
            }
            long totalSeconds = TimeUnit.MILLISECONDS.toSeconds(currentElapsed);
            long hours = totalSeconds / 3600L;
            int minutes = (int) ((totalSeconds % 3600L) / 60L);
            int seconds = (int) (totalSeconds % 60L);
            int milliseconds = (int) (currentElapsed % 1000L);
            elapsedTime.setText(getString(
                    R.string.timed_browse_elapsed, hours, minutes, seconds, milliseconds));
            handler.postDelayed(this, TICK_MILLIS);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timed_browse);
        elapsedTime = findViewById(R.id.timed_browse_elapsed);
        if (savedInstanceState != null) {
            elapsedMillis = savedInstanceState.getLong(STATE_ELAPSED_MILLIS, 0L);
            autoReturnMillis = savedInstanceState.getLong(STATE_AUTO_RETURN_MILLIS, 0L);
        }
        autoReturnButtons = new Button[]{
                findViewById(R.id.timed_browse_return_15),
                findViewById(R.id.timed_browse_return_30),
                findViewById(R.id.timed_browse_return_46),
                findViewById(R.id.timed_browse_return_60)
        };
        defaultButtonTextColors = new ColorStateList[autoReturnButtons.length];
        for (int i = 0; i < autoReturnButtons.length; i++) {
            final int seconds = AUTO_RETURN_SECONDS[i];
            Button button = autoReturnButtons[i];
            defaultButtonTextColors[i] = button.getTextColors();
            button.setOnClickListener(view -> toggleAutoReturn(seconds));
        }
        updateAutoReturnButtons();
        findViewById(R.id.timed_browse_return).setOnClickListener(view -> finish());
    }

    private void toggleAutoReturn(int seconds) {
        long selectedMillis = TimeUnit.SECONDS.toMillis(seconds);
        autoReturnMillis = autoReturnMillis == selectedMillis ? 0L : selectedMillis;
        updateAutoReturnButtons();
        if (autoReturnMillis > 0L && currentElapsedMillis() >= autoReturnMillis) {
            finish();
        }
    }

    private void updateAutoReturnButtons() {
        int selectedColor = getColor(R.color.primary);
        for (int i = 0; i < autoReturnButtons.length; i++) {
            boolean selected = autoReturnMillis == TimeUnit.SECONDS.toMillis(AUTO_RETURN_SECONDS[i]);
            Button button = autoReturnButtons[i];
            button.setSelected(selected);
            button.setBackgroundTintList(selected ? ColorStateList.valueOf(selectedColor) : null);
            button.setTextColor(selected
                    ? ColorStateList.valueOf(Color.WHITE)
                    : defaultButtonTextColors[i]);
        }
    }

    private long currentElapsedMillis() {
        if (resumedAtMillis == 0L) {
            return elapsedMillis;
        }
        return elapsedMillis + SystemClock.elapsedRealtime() - resumedAtMillis;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putLong(STATE_ELAPSED_MILLIS, currentElapsedMillis());
        outState.putLong(STATE_AUTO_RETURN_MILLIS, autoReturnMillis);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumedAtMillis = SystemClock.elapsedRealtime();
        if (autoReturnMillis > 0L && elapsedMillis >= autoReturnMillis) {
            finish();
            return;
        }
        handler.post(ticker);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(ticker);
        if (resumedAtMillis != 0L) {
            elapsedMillis += SystemClock.elapsedRealtime() - resumedAtMillis;
            resumedAtMillis = 0L;
        }
        super.onPause();
    }
}
