package com.android.settings.island;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;

import androidx.preference.CheckBoxPreference;
import androidx.preference.PreferenceScreen;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.SettingsPreferenceFragment;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IslandLyricAppsFragment extends SettingsPreferenceFragment {

    public static final String G_LYRIC_APPS = "aura_island_lyric_apps";

    private static final Set<String> COMMON_MUSIC_PKGS = new HashSet<>(Arrays.asList(
            "com.netease.cloudmusic",
            "com.tencent.qqmusic",
            "com.kugou.android",
            "cn.kuwo.player",
            "com.luna.music",
            "com.apple.android.music",
            "com.spotify.music",
            "com.miui.player",
            "com.salt.music",
            "org.lineageos.twelve"
    ));

    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        requireActivity().setTitle("选择显示歌词的应用");
        final Context context = getPrefContext();
        final PackageManager pm = context.getPackageManager();
        final PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
        setPreferenceScreen(screen);

        final Set<String> selected = loadSelected(context);
        final List<ApplicationInfo> apps = new ArrayList<>();
        for (ApplicationInfo app : pm.getInstalledApplications(0)) {
            boolean isUserApp = (app.flags & ApplicationInfo.FLAG_SYSTEM) == 0;
            boolean isMusic = COMMON_MUSIC_PKGS.contains(app.packageName);
            if ((isUserApp || isMusic)
                    && !context.getPackageName().equals(app.packageName)
                    && !"com.aura.island".equals(app.packageName)) {
                apps.add(app);
            }
        }

        final Collator collator = Collator.getInstance();
        Collections.sort(apps, (a, b) -> {
            boolean sa = selected.contains(a.packageName);
            boolean sb = selected.contains(b.packageName);
            if (sa != sb) return sa ? -1 : 1;
            boolean ma = COMMON_MUSIC_PKGS.contains(a.packageName);
            boolean mb = COMMON_MUSIC_PKGS.contains(b.packageName);
            if (ma != mb) return ma ? -1 : 1;
            return collator.compare(pm.getApplicationLabel(a).toString(),
                    pm.getApplicationLabel(b).toString());
        });

        for (ApplicationInfo app : apps) {
            final String pkg = app.packageName;
            final CheckBoxPreference pref = new CheckBoxPreference(context);
            pref.setKey(pkg);
            pref.setTitle(pm.getApplicationLabel(app));
            pref.setSummary(pkg);
            pref.setIcon(pm.getApplicationIcon(app));
            pref.setPersistent(false);
            pref.setChecked(selected.contains(pkg));
            pref.setOnPreferenceChangeListener((preference, newValue) -> {
                final Set<String> current = loadSelected(context);
                if (Boolean.TRUE.equals(newValue)) {
                    current.add(pkg);
                } else {
                    current.remove(pkg);
                }
                Settings.Global.putString(context.getContentResolver(),
                        G_LYRIC_APPS, TextUtils.join(",", current));
                return true;
            });
            screen.addPreference(pref);
        }
    }

    public static Set<String> loadSelected(Context context) {
        final Set<String> set = new HashSet<>();
        final String raw = Settings.Global.getString(
                context.getContentResolver(), G_LYRIC_APPS);
        if (!TextUtils.isEmpty(raw)) {
            for (String item : raw.split(",")) {
                final String pkg = item.trim();
                if (!pkg.isEmpty()) set.add(pkg);
            }
        }
        return set;
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.DISPLAY;
    }
}
