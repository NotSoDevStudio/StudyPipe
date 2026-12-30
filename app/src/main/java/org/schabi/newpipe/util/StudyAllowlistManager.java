package org.schabi.newpipe.util;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceManager;

import org.schabi.newpipe.R;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Manages the StudyPipe channel allowlist for JEE and NEET aspirants.
 * Videos from channels not on the allowlist have their thumbnails replaced
 * with a black "STUDY NOW" screen and cannot be opened.
 */
public final class StudyAllowlistManager {
    public static final String PREF_ENABLED_KEY = "study_allowlist_enabled_key";
    public static final String PREF_CHANNELS_KEY = "study_allowlist_channels_set";
    private static final String PREF_INITIALIZED_KEY = "study_allowlist_initialized";

    public static final List<String> DEFAULT_CHANNELS = Collections.unmodifiableList(Arrays.asList(
            "Physics Wallah",
            "Physics Wallah - Alakh Pandey",
            "Competition Wallah",
            "JEE Wallah",
            "NEET Wallah",
            "Mohit Tyagi",
            "Unacademy JEE",
            "Unacademy NEET",
            "Vedantu JEE",
            "Vedantu NEET",
            "Vedantu JEE Made Ejee",
            "Khan Academy India",
            "ALLEN JEE",
            "ALLEN NEET",
            "Maths Unplugged",
            "Organic Chemistry Tutor"
    ));

    private static Drawable cachedStudyNowDrawable;

    private StudyAllowlistManager() {
    }

    /**
     * Ensures the allowlist is seeded with default JEE/NEET channels on first launch.
     */
    public static void ensureInitialized(@NonNull final Context context) {
        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        if (!prefs.getBoolean(PREF_INITIALIZED_KEY, false)) {
            final Set<String> defaults = new LinkedHashSet<>(DEFAULT_CHANNELS);
            prefs.edit()
                    .putBoolean(PREF_INITIALIZED_KEY, true)
                    .putBoolean(PREF_ENABLED_KEY, true)
                    .putStringSet(PREF_CHANNELS_KEY, defaults)
                    .apply();
        }
    }

    public static boolean isEnabled(@NonNull final Context context) {
        ensureInitialized(context);
        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean(PREF_ENABLED_KEY, true);
    }

    @NonNull
    public static Set<String> getAllowedChannels(@NonNull final Context context) {
        ensureInitialized(context);
        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        final Set<String> stored = prefs.getStringSet(PREF_CHANNELS_KEY, null);
        if (stored == null) {
            return new HashSet<>(DEFAULT_CHANNELS);
        }
        return new HashSet<>(stored);
    }

    public static void setAllowedChannels(@NonNull final Context context,
                                          @NonNull final Set<String> channels) {
        final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        prefs.edit()
                .putBoolean(PREF_INITIALIZED_KEY, true)
                .putStringSet(PREF_CHANNELS_KEY, new HashSet<>(channels))
                .apply();
    }

    public static void resetToDefaults(@NonNull final Context context) {
        setAllowedChannels(context, new LinkedHashSet<>(DEFAULT_CHANNELS));
    }

    /**
     * Returns true if StudyPipe allowlist mode is disabled OR if the given channel
     * matches an entry in the allowlist.
     */
    public static boolean isChannelAllowed(@NonNull final Context context,
                                           @Nullable final String uploaderName,
                                           @Nullable final String uploaderUrl) {
        if (!isEnabled(context)) {
            return true;
        }
        final Set<String> allowed = getAllowedChannels(context);
        if (allowed.isEmpty()) {
            return false;
        }

        final String normalizedName = uploaderName == null
                ? ""
                : uploaderName.trim().toLowerCase(Locale.ROOT);
        final String normalizedUrl = uploaderUrl == null
                ? ""
                : uploaderUrl.trim().toLowerCase(Locale.ROOT);

        if (normalizedName.isEmpty() && normalizedUrl.isEmpty()) {
            return false;
        }

        for (final String rawEntry : allowed) {
            if (rawEntry == null) {
                continue;
            }
            final String entry = rawEntry.trim().toLowerCase(Locale.ROOT);
            if (entry.isEmpty()) {
                continue;
            }

            // Match against channel URL/ID if present
            if (!normalizedUrl.isEmpty() && normalizedUrl.contains(entry)) {
                return true;
            }

            // Exact match on uploader name
            if (!normalizedName.isEmpty() && normalizedName.equals(entry)) {
                return true;
            }

            // Substring match for sufficiently specific channel names
            if (!normalizedName.isEmpty()
                    && entry.length() >= 5
                    && normalizedName.contains(entry)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Applies a black screen with centered bold white "STUDY NOW" text to the ImageView.
     */
    public static void applyStudyNowThumbnail(@NonNull final ImageView imageView) {
        PicassoHelper.cancelRequest(imageView);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setBackgroundColor(Color.BLACK);
        imageView.setImageDrawable(getStudyNowDrawable(imageView.getContext()));
    }

    @NonNull
    public static synchronized Drawable getStudyNowDrawable(@NonNull final Context context) {
        if (cachedStudyNowDrawable != null) {
            return cachedStudyNowDrawable;
        }

        final int width = 640;
        final int height = 360;
        final Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.BLACK);

        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(64f);

        final Paint.FontMetrics fm = paint.getFontMetrics();
        final float textY = (height / 2f) - ((fm.ascent + fm.descent) / 2f);
        canvas.drawText("STUDY NOW", width / 2f, textY, paint);

        cachedStudyNowDrawable = new BitmapDrawable(context.getResources(), bitmap);
        return cachedStudyNowDrawable;
    }

    public static void showBlockedToast(@NonNull final Context context) {
        Toast.makeText(context, R.string.study_now_blocked_toast, Toast.LENGTH_SHORT).show();
    }

    /**
     * Shows the STUDY NOW notice and returns the user to the previous page.
     */
    public static void handleBlockedVideoClick(@NonNull final Context context) {
        showBlockedToast(context);
        final Activity activity = findActivity(context);
        if (activity instanceof ComponentActivity) {
            ((ComponentActivity) activity).getOnBackPressedDispatcher().onBackPressed();
        } else if (activity != null) {
            activity.onBackPressed();
        }
    }

    @Nullable
    private static Activity findActivity(@Nullable final Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }
}
