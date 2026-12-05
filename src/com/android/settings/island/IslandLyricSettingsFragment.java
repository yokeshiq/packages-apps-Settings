package com.android.settings.island;

import android.content.ContentResolver;
import android.os.Bundle;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settingslib.widget.SliderPreference;

public class IslandLyricSettingsFragment extends SettingsPreferenceFragment {

    private static final int MIN_WIDTH_DP = 180;
    private static final int MIN_SIZE_SP = 9;
    private static final int OFFSET_MIN_MS = -1000;
    private static final int OFFSET_STEP_MS = 50;
    private static final int TRANS_OFFSET_MIN_DP = -40;

    private static final CharSequence[] GRAVITY_ENTRIES = {"居左对齐", "居中对齐", "居右对齐"};
    private static final CharSequence[] GRAVITY_VALUES = {"0", "1", "2"};

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.island_lyric_settings);
        final ContentResolver cr = getContext().getContentResolver();

        bindSwitch("island_lyric_on", "aura_island_lyric", 1, cr);
        bindSwitch("island_lyric_trans", "aura_island_lyric_trans", 1, cr);
        bindSwitch("island_lyric_tint", "aura_island_lyric_tint", 1, cr);
        bindSwitch("island_lyric_dynamic_width", "aura_island_lyric_dynamic_width", 1, cr);
        bindSwitch("island_lyric_marquee", "aura_island_lyric_marquee", 0, cr);

        final ListPreference gravityPref = findPreference("island_lyric_trans_gravity");
        if (gravityPref != null) {
            gravityPref.setEntries(GRAVITY_ENTRIES);
            gravityPref.setEntryValues(GRAVITY_VALUES);
            int cur = Settings.Global.getInt(cr, "aura_island_lyric_trans_gravity", 1);
            cur = Math.max(0, Math.min(2, cur));
            gravityPref.setValue(String.valueOf(cur));
            gravityPref.setSummary(GRAVITY_ENTRIES[cur]);
            gravityPref.setOnPreferenceChangeListener((pref, newVal) -> {
                int idx = Integer.parseInt(String.valueOf(newVal));
                idx = Math.max(0, Math.min(2, idx));
                Settings.Global.putInt(cr, "aura_island_lyric_trans_gravity", idx);
                pref.setSummary(GRAVITY_ENTRIES[idx]);
                return true;
            });
        }

        final SliderPreference transOffsetPref = findPreference("island_lyric_trans_offset_x");
        if (transOffsetPref != null) {
            int cur = Settings.Global.getInt(cr, "aura_island_lyric_trans_offset_x", 0);
            cur = Math.max(TRANS_OFFSET_MIN_DP, Math.min(40, cur));
            transOffsetPref.setMin(0);
            transOffsetPref.setMax(80);
            transOffsetPref.setUpdatesContinuously(true);
            transOffsetPref.setValue(cur - TRANS_OFFSET_MIN_DP);
            transOffsetPref.setSummary(formatTransOffset(cur));
            transOffsetPref.setOnPreferenceChangeListener((pref, newVal) -> {
                int dpVal = TRANS_OFFSET_MIN_DP + ((Integer) newVal);
                Settings.Global.putInt(cr, "aura_island_lyric_trans_offset_x", dpVal);
                pref.setSummary(formatTransOffset(dpVal));
                return true;
            });
        }

        final SliderPreference maxWidthPref = findPreference("island_lyric_max_width");
        if (maxWidthPref != null) {
            int cur = Settings.Global.getInt(cr, "aura_island_lyric_max_width", 260);
            cur = Math.max(MIN_WIDTH_DP, Math.min(340, cur));
            maxWidthPref.setMin(0);
            maxWidthPref.setMax(160);
            maxWidthPref.setUpdatesContinuously(true);
            maxWidthPref.setValue(cur - MIN_WIDTH_DP);
            maxWidthPref.setSummary(cur + " dp");
            maxWidthPref.setOnPreferenceChangeListener((pref, newVal) -> {
                int dpVal = MIN_WIDTH_DP + ((Integer) newVal);
                Settings.Global.putInt(cr, "aura_island_lyric_max_width", dpVal);
                pref.setSummary(dpVal + " dp");
                return true;
            });
        }

        final SliderPreference sizePref = findPreference("island_lyric_size");
        if (sizePref != null) {
            int cur = Settings.Global.getInt(cr, "aura_island_lyric_size", 11);
            cur = Math.max(MIN_SIZE_SP, Math.min(14, cur));
            sizePref.setMin(0);
            sizePref.setMax(5);
            sizePref.setUpdatesContinuously(true);
            sizePref.setValue(cur - MIN_SIZE_SP);
            sizePref.setSummary(cur + " sp");
            sizePref.setOnPreferenceChangeListener((pref, newVal) -> {
                int spVal = MIN_SIZE_SP + ((Integer) newVal);
                Settings.Global.putInt(cr, "aura_island_lyric_size", spVal);
                pref.setSummary(spVal + " sp");
                return true;
            });
        }

        final SliderPreference offsetPref = findPreference("island_lyric_offset");
        if (offsetPref != null) {
            int cur = Settings.Global.getInt(cr, "aura_island_lyric_offset", 150);
            cur = Math.max(OFFSET_MIN_MS, Math.min(1000, cur));
            offsetPref.setMin(0);
            offsetPref.setMax(40);
            offsetPref.setUpdatesContinuously(true);
            offsetPref.setValue((cur - OFFSET_MIN_MS) / OFFSET_STEP_MS);
            offsetPref.setSummary(formatOffset(cur));
            offsetPref.setOnPreferenceChangeListener((pref, newVal) -> {
                int ms = OFFSET_MIN_MS + ((Integer) newVal) * OFFSET_STEP_MS;
                Settings.Global.putInt(cr, "aura_island_lyric_offset", ms);
                pref.setSummary(formatOffset(ms));
                return true;
            });
        }
    }

    private void bindSwitch(String prefKey, String settingKey, int defVal, ContentResolver cr) {
        final SwitchPreference sw = findPreference(prefKey);
        if (sw == null) return;
        sw.setChecked(Settings.Global.getInt(cr, settingKey, defVal) != 0);
        sw.setOnPreferenceChangeListener((pref, newVal) -> {
            Settings.Global.putInt(cr, settingKey, Boolean.TRUE.equals(newVal) ? 1 : 0);
            return true;
        });
    }

    private static String formatOffset(int ms) {
        return (ms > 0 ? "+" : "") + ms + " ms（正值提前，负值延后）";
    }

    private static String formatTransOffset(int dp) {
        return (dp > 0 ? "+" : "") + dp + " dp（负值左移，正值右移）";
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.DISPLAY;
    }
}
