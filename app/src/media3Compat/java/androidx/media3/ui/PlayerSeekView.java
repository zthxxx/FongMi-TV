package androidx.media3.ui;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.Player;
import androidx.media3.common.util.Util;

import java.util.Formatter;
import java.util.Locale;
import java.util.function.LongSupplier;

public class PlayerSeekView extends LinearLayout {

    private static final long MAX_UPDATE_INTERVAL_MS = 1000L;
    private static final long MIN_UPDATE_INTERVAL_MS = 200L;

    private final StringBuilder formatBuilder = new StringBuilder();
    private final Formatter formatter = new Formatter(formatBuilder, Locale.getDefault());
    private final TextView positionView;
    private final TextView durationView;
    private final TimeBar timeBar;
    private final ComponentListener componentListener = new ComponentListener();
    private final Runnable updateProgressAction = this::updateProgress;

    @Nullable private Player player;
    @Nullable private LongSupplier durationSupplier;
    private boolean scrubbing;

    public PlayerSeekView(Context context) {
        this(context, null);
    }

    public PlayerSeekView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PlayerSeekView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);

        TextView inflatedPosition = null;
        TextView inflatedDuration = null;
        TimeBar inflatedTimeBar = null;

        int layoutResId = context.getResources().getIdentifier(
                "exo_player_seek_view", "layout", context.getPackageName());
        if (layoutResId != 0) {
            LayoutInflater.from(context).inflate(layoutResId, this, true);
            inflatedPosition = findViewById(R.id.exo_position);
            inflatedDuration = findViewById(R.id.exo_duration);
            View progressView = findViewById(R.id.exo_progress);
            if (progressView instanceof TimeBar bar) {
                inflatedTimeBar = bar;
            }
        }

        if (inflatedPosition != null && inflatedDuration != null && inflatedTimeBar != null) {
            this.positionView = inflatedPosition;
            this.durationView = inflatedDuration;
            this.timeBar = inflatedTimeBar;
        } else {
            removeAllViews();
            this.positionView = createTimeTextView(context, R.id.exo_position);
            DefaultTimeBar defaultTimeBar = createDefaultTimeBar(context);
            this.durationView = createTimeTextView(context, R.id.exo_duration);

            addView(positionView, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

            int horizontalMarginPx = dpToPx(context, 8);
            LayoutParams barParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            barParams.setMarginStart(horizontalMarginPx);
            barParams.setMarginEnd(horizontalMarginPx);
            addView(defaultTimeBar, barParams);

            addView(durationView, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            this.timeBar = defaultTimeBar;
        }

        this.positionView.setText(formatTime(0));
        this.durationView.setText(formatTime(0));
        this.timeBar.addListener(componentListener);
    }

    public TimeBar getTimeBar() {
        return timeBar;
    }

    public void setDurationSupplier(@Nullable LongSupplier durationSupplier) {
        this.durationSupplier = durationSupplier;
        updateProgress();
    }

    @Nullable
    public Player getPlayer() {
        return player;
    }

    public void setPlayer(@Nullable Player player) {
        if (this.player == player) {
            return;
        }
        if (this.player != null) {
            this.player.removeListener(componentListener);
        }
        removeCallbacks(updateProgressAction);
        this.player = player;
        this.scrubbing = false;
        if (player != null) {
            player.addListener(componentListener);
            updateProgress();
        } else {
            timeBar.setDuration(0);
            timeBar.setPosition(0);
            timeBar.setBufferedPosition(0);
            positionView.setText(formatTime(0));
            durationView.setText(formatTime(0));
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (player != null) {
            updateProgress();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(updateProgressAction);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(@NonNull View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility == VISIBLE && isShown()) {
            if (player != null) {
                updateProgress();
            }
        } else {
            removeCallbacks(updateProgressAction);
        }
    }

    private void updateProgress() {
        removeCallbacks(updateProgressAction);
        Player currentPlayer = this.player;
        if (currentPlayer == null || !isAttachedToWindow()) {
            return;
        }

        long durationMs = resolveDurationMs(currentPlayer);
        long positionMs = Math.max(0L, currentPlayer.getCurrentPosition());
        long bufferedMs = Math.max(positionMs, currentPlayer.getBufferedPosition());
        if (durationMs > 0) {
            if (positionMs > durationMs) positionMs = durationMs;
            if (bufferedMs > durationMs) bufferedMs = durationMs;
        }

        timeBar.setDuration(durationMs);
        timeBar.setBufferedPosition(bufferedMs);
        if (!scrubbing) {
            timeBar.setPosition(positionMs);
            positionView.setText(formatTime(positionMs));
        }
        durationView.setText(formatTime(durationMs));

        boolean seekable = durationMs > 0
                && currentPlayer.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM);
        timeBar.setEnabled(seekable);

        if (!isShown()) {
            return;
        }
        int playbackState = currentPlayer.getPlaybackState();
        if (currentPlayer.isPlaying()) {
            long delayMs = timeBar.getPreferredUpdateDelay();
            long mediaTimeUntilNextSecondMs = 1000L - (positionMs % 1000L);
            delayMs = Math.min(delayMs, mediaTimeUntilNextSecondMs);
            float speed = currentPlayer.getPlaybackParameters().speed;
            if (speed > 0f) {
                delayMs = (long) (delayMs / speed);
            }
            delayMs = Math.max(MIN_UPDATE_INTERVAL_MS, Math.min(MAX_UPDATE_INTERVAL_MS, delayMs));
            postDelayed(updateProgressAction, delayMs);
        } else if (playbackState != Player.STATE_IDLE && playbackState != Player.STATE_ENDED) {
            postDelayed(updateProgressAction, MAX_UPDATE_INTERVAL_MS);
        }
    }

    private long resolveDurationMs(Player currentPlayer) {
        long durationMs = C.TIME_UNSET;
        if (durationSupplier != null) {
            long supplied = durationSupplier.getAsLong();
            if (supplied > 0 && supplied != C.TIME_UNSET) {
                durationMs = supplied;
            }
        }
        if (durationMs == C.TIME_UNSET || durationMs <= 0) {
            durationMs = currentPlayer.getDuration();
        }
        return durationMs == C.TIME_UNSET || durationMs < 0 ? 0L : durationMs;
    }

    private String formatTime(long timeMs) {
        return Util.getStringForTime(formatBuilder, formatter, Math.max(0L, timeMs));
    }

    private static TextView createTimeTextView(Context context, int id) {
        TextView view = new TextView(context);
        view.setId(id);
        view.setTextColor(Color.WHITE);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        view.setSingleLine(true);
        view.setIncludeFontPadding(false);
        view.setFontFeatureSettings("tnum");
        return view;
    }

    private static DefaultTimeBar createDefaultTimeBar(Context context) {
        DefaultTimeBar bar = new DefaultTimeBar(context);
        bar.setId(R.id.exo_progress);
        bar.setFocusable(true);
        bar.setFocusableInTouchMode(true);
        bar.setNextFocusLeftId(R.id.exo_progress);
        bar.setNextFocusRightId(R.id.exo_progress);
        return bar;
    }

    private static int dpToPx(Context context, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
    }

    private final class ComponentListener implements Player.Listener, TimeBar.OnScrubListener {

        @Override
        public void onEvents(@NonNull Player player, @NonNull Player.Events events) {
            if (events.containsAny(
                    Player.EVENT_PLAYBACK_STATE_CHANGED,
                    Player.EVENT_PLAY_WHEN_READY_CHANGED,
                    Player.EVENT_IS_PLAYING_CHANGED,
                    Player.EVENT_TIMELINE_CHANGED,
                    Player.EVENT_POSITION_DISCONTINUITY,
                    Player.EVENT_MEDIA_ITEM_TRANSITION,
                    Player.EVENT_PLAYBACK_PARAMETERS_CHANGED,
                    Player.EVENT_AVAILABLE_COMMANDS_CHANGED)) {
                updateProgress();
            }
        }

        @Override
        public void onScrubStart(@NonNull TimeBar timeBar, long position) {
            scrubbing = true;
            positionView.setText(formatTime(position));
        }

        @Override
        public void onScrubMove(@NonNull TimeBar timeBar, long position) {
            positionView.setText(formatTime(position));
        }

        @Override
        public void onScrubStop(@NonNull TimeBar timeBar, long position, boolean canceled) {
            scrubbing = false;
            Player currentPlayer = PlayerSeekView.this.player;
            if (!canceled
                    && currentPlayer != null
                    && currentPlayer.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)) {
                currentPlayer.seekTo(Math.max(0L, position));
            }
            updateProgress();
        }
    }
}
