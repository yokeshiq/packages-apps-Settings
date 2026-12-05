package com.android.settings.island;

import android.content.ContentResolver;
import android.os.Bundle;
import android.provider.Settings;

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

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.island_lyric_settings);
        final ContentResolver cr = getContext().getContentResolver();

        bindSwitch("island_lyric_on", "aura_island_lyric", 1, cr);
        bindSwitch("island_lyric_trans", "aura_island_lyric_trans", 1, cr);
        bindSwitch("island_lyric_tint", "aura_island_lyric_tint", 1, cr);
        bindSwitch("island_lyric_dynamic_width", "aura_island_lyric_dynamic_width", 1, cr);
        bindSwitch("island_lyric_marquee", "aura_island_lyric_marquee", 0, cr);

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

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.DISPLAY;
    }
}
