package androidx.media3.exoplayer.text;

import androidx.media3.common.text.CueGroup;

import java.util.concurrent.CopyOnWriteArraySet;

public final class SecondaryTextOutput implements TextOutput {

    private final CopyOnWriteArraySet<TextOutput> listeners = new CopyOnWriteArraySet<>();
    private volatile CueGroup currentCues = CueGroup.EMPTY_TIME_ZERO;

    public SecondaryTextOutput() {}

    @Override
    public void onCues(CueGroup cueGroup) {
        CueGroup next = cueGroup == null ? CueGroup.EMPTY_TIME_ZERO : cueGroup;
        currentCues = next;
        for (TextOutput listener : listeners) {
            listener.onCues(next);
        }
    }

    public CueGroup getCurrentCues() {
        return currentCues;
    }

    public void addListener(TextOutput listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(TextOutput listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public void clearListeners() {
        listeners.clear();
    }
}
