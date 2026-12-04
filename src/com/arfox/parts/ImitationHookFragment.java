/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.parts;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Process;
import android.provider.Settings;
import android.widget.Toast;

import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceScreen;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ImitationHookFragment extends SettingsBasePreferenceFragment
        implements Preference.OnPreferenceClickListener, Preference.OnPreferenceChangeListener {

    public static final String EXTRA_PACKAGE = "com.arfox.parts.extra.PACKAGE_NAME";

    private static final String CONFIG_KEY = "arfox_spoof_config";
    private static final String[] FIELDS = {"model", "brand", "manufacturer", "device", "fingerprint"};
    private static final int[] FIELD_TITLES = {
            R.string.imitation_model, R.string.imitation_brand, R.string.imitation_manufacturer,
            R.string.imitation_device, R.string.imitation_fingerprint
    };
    private static final String[] PRESET_IDS = {
            "none", "s26u", "oppo_x9u", "xiaomi_17u", "pixel11proxl",
            "oneplus15", "vivo_x300pro", "pixelxl", "custom"
    };
    private static final String[][] PRESETS = {
            {},
            {"SM-S948B", "samsung", "samsung", "m3q",
                    "samsung/m3qxeea/m3q:16/BP4A.251205.006/S948BXXS4AZG5_OXM4AZG5:user/release-keys"},
            {"CPH2841", "OPPO", "OPPO", "OP627CL1",
                    "OPPO/CPH2841EEA/OP627CL1:16/BP2A.250605.015/B.R4T2.3320b7a-f089fd-f0cf3e:user/release-keys"},
            {"25128PNA1C", "Xiaomi", "Xiaomi", "nezha",
                    "Xiaomi/nezha/nezha:17/CP2A.260605.016/OS4.0.4.0.XPACNXM:user/release-keys"},
            {"Pixel 11 Pro XL", "google", "Google", "kodiak",
                    "google/kodiak/kodiak:17/CP4A.261105.040.D1/16731845:user/release-keys"},
            {"CPH2747", "OnePlus", "OnePlus", "OP611FL1",
                    "OnePlus/CPH2747/OP611FL1:16/BP2A.250605.015/B.R4T3.1abf132_aeee51_aea830:user/release-keys"},
            {"V2502A", "vivo", "vivo", "PD2502",
                    "vivo/PD2502/PD2502:16/BP1A.250512.013/compiler06051639:user/release-keys"},
            {"Pixel XL", "google", "Google", "marlin",
                    "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys"}
    };

    private boolean mFromAppInfo;
    private String mPackage;
    private String mLabel;
    private JSONObject mConfig;
    private ListPreference mPreset;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        mConfig = loadConfig();
        if (savedInstanceState != null) {
            mPackage = savedInstanceState.getString("pkg");
            mLabel = savedInstanceState.getString("label");
        }
        final Bundle args = getArguments();
        if (mPackage == null && args != null) {
            mPackage = args.getString(EXTRA_PACKAGE);
        }
        mFromAppInfo = mPackage != null;

        setPreferencesFromResource(R.xml.imitationhook_settings, rootKey);
        requireActivity().setTitle(mPackage == null
                ? getString(R.string.imitationhook_title) : detailTitle());
        rebuild();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("pkg", mPackage);
        outState.putString("label", mLabel);
    }

    public boolean onBackPressed() {
        if (mFromAppInfo || mPackage == null) {
            return false;
        }
        mPackage = null;
        mLabel = null;
        requireActivity().setTitle(R.string.imitationhook_title);
        rebuild();
        return true;
    }

    private String detailTitle() {
        if (mPackage == null) {
            return getString(R.string.imitationhook_title);
        }
        if (mLabel == null) {
            try {
                final PackageManager pm = requireActivity().getPackageManager();
                mLabel = pm.getApplicationInfo(mPackage, 0).loadLabel(pm).toString();
            } catch (Exception ignored) {
            }
        }
        return mLabel == null ? mPackage : mLabel;
    }

    private void rebuild() {
        final PreferenceScreen screen = getPreferenceScreen();
        screen.removeAll();
        if (mPackage == null) {
            buildAppList(screen);
        } else {
            buildEditor(screen);
        }
    }

    private void buildAppList(PreferenceScreen screen) {
        final PackageManager pm = requireActivity().getPackageManager();
        final List<ApplicationInfo> apps = new ArrayList<>();
        for (ApplicationInfo info : pm.getInstalledApplications(0)) {
            if ((info.flags & ApplicationInfo.FLAG_SYSTEM) != 0 || info.isPrivilegedApp()) {
                continue;
            }
            if (info.uid < Process.FIRST_APPLICATION_UID || info.packageName.equals("com.android.settings")) {
                continue;
            }
            apps.add(info);
        }
        Collections.sort(apps, (a, b) -> a.loadLabel(pm).toString()
                .compareToIgnoreCase(b.loadLabel(pm).toString()));

        final PreferenceCategory category = new PreferenceCategory(getPreferenceManager().getContext());
        category.setTitle(R.string.imitation_apps);
        screen.addPreference(category);

        for (ApplicationInfo info : apps) {
            final Preference pref = new Preference(getPreferenceManager().getContext());
            pref.setKey(info.packageName);
            pref.setTitle(info.loadLabel(pm));
            pref.setIcon(info.loadIcon(pm));
            pref.setSummary(summaryFor(info.packageName));
            pref.setOnPreferenceClickListener(this);
            category.addPreference(pref);
        }
    }

    private void buildEditor(PreferenceScreen screen) {
        final PackageManager pm = requireActivity().getPackageManager();
        final Preference header = new Preference(getPreferenceManager().getContext());
        header.setKey("header");
        header.setTitle(detailTitle());
        header.setSummary(mPackage);
        header.setOnPreferenceClickListener(this);
        try {
            header.setIcon(pm.getApplicationInfo(mPackage, 0).loadIcon(pm));
        } catch (Exception ignored) {
        }
        screen.addPreference(header);

        mPreset = new ListPreference(getPreferenceManager().getContext());
        mPreset.setKey("preset");
        mPreset.setTitle(R.string.imitation_preset);
        mPreset.setEntries(R.array.imitation_preset_names);
        mPreset.setEntryValues(R.array.imitation_preset_values);
        mPreset.setOnPreferenceChangeListener(this);
        screen.addPreference(mPreset);

        final Preference forceStop = new Preference(getPreferenceManager().getContext());
        forceStop.setKey("force_stop");
        forceStop.setTitle(R.string.imitation_force_stop);
        forceStop.setOnPreferenceClickListener(this);
        screen.addPreference(forceStop);

        final PreferenceCategory category = new PreferenceCategory(getPreferenceManager().getContext());
        category.setTitle(R.string.imitation_fields);
        screen.addPreference(category);

        final JSONObject profile = mConfig.optJSONObject(mPackage);
        for (int i = 0; i < FIELDS.length; i++) {
            final EditTextPreference pref = new EditTextPreference(getPreferenceManager().getContext());
            pref.setKey(FIELDS[i]);
            pref.setTitle(FIELD_TITLES[i]);
            final String value = profile == null ? null : profile.optString(FIELDS[i], null);
            pref.setText(value);
            pref.setSummary(value);
            pref.setOnPreferenceChangeListener(this);
            category.addPreference(pref);
        }
        mPreset.setValue(presetFor(profile));
        mPreset.setSummary(mPreset.getEntry());
    }

    private void refresh() {
        requireActivity().runOnUiThread(this::rebuild);
    }

    @Override
    public boolean onPreferenceClick(Preference preference) {
        if ("header".equals(preference.getKey())) {
            final Intent intent = requireActivity().getPackageManager().getLaunchIntentForPackage(mPackage);
            if (intent != null) {
                requireActivity().startActivity(intent);
            } else {
                Toast.makeText(requireContext(), R.string.imitation_no_launch, Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        if ("force_stop".equals(preference.getKey())) {
            final ActivityManager am = (ActivityManager) requireActivity()
                    .getSystemService(Context.ACTIVITY_SERVICE);
            am.forceStopPackage(mPackage);
            Toast.makeText(requireContext(), R.string.imitation_force_stopped, Toast.LENGTH_SHORT).show();
            return true;
        }
        mPackage = preference.getKey();
        mLabel = preference.getTitle().toString();
        requireActivity().setTitle(detailTitle());
        rebuild();
        return true;
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final String key = preference.getKey();
        try {
            JSONObject profile = mConfig.optJSONObject(mPackage);
            if (profile == null) {
                profile = new JSONObject();
            }
            if ("preset".equals(key)) {
                final String id = newValue.toString();
                if ("none".equals(id)) {
                    mConfig.remove(mPackage);
                    saveConfig();
                    refresh();
                    return true;
                }
                if (!"custom".equals(id)) {
                    final int index = indexOf(PRESET_IDS, id);
                    if (index > 0 && index < PRESETS.length) {
                        final String[] values = PRESETS[index];
                        for (int i = 0; i < FIELDS.length; i++) {
                            profile.put(FIELDS[i], values[i]);
                        }
                    }
                }
            } else {
                profile.put(key, newValue.toString());
            }
            mConfig.put(mPackage, profile);
            saveConfig();
            refresh();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static int indexOf(String[] array, String value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(value)) return i;
        }
        return -1;
    }

    private String presetFor(JSONObject profile) {
        if (profile == null) return "none";
        for (int i = 1; i < PRESET_IDS.length - 1; i++) {
            boolean match = true;
            final String[] values = PRESETS[i];
            for (int j = 0; j < FIELDS.length; j++) {
                if (!values[j].equals(profile.optString(FIELDS[j], null))) {
                    match = false;
                    break;
                }
            }
            if (match) return PRESET_IDS[i];
        }
        return "custom";
    }

    private String summaryFor(String pkg) {
        final JSONObject profile = mConfig.optJSONObject(pkg);
        if (profile == null) return getString(R.string.imitation_none);
        final String preset = presetFor(profile);
        if ("custom".equals(preset)) return getString(R.string.imitation_custom);
        final int index = indexOf(PRESET_IDS, preset);
        return index > 0 ? getResources().getStringArray(R.array.imitation_preset_names)[index]
                : getString(R.string.imitation_custom);
    }

    private JSONObject loadConfig() {
        try {
            final String json = Settings.Secure.getString(
                    requireActivity().getContentResolver(), CONFIG_KEY);
            return json == null ? new JSONObject() : new JSONObject(json);
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private void saveConfig() {
        Settings.Secure.putString(requireActivity().getContentResolver(), CONFIG_KEY, mConfig.toString());
    }
}
