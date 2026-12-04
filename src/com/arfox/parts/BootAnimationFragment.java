/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.parts;

import android.os.Bundle;
import android.os.SystemProperties;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

public final class BootAnimationFragment extends SettingsBasePreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String PROP = "persist.sys.arfox.bootanimation";

    private BootAnimationPreviewPreference mPreview;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.bootanimation_settings, rootKey);
        requireActivity().setTitle(R.string.bootanimation_title);

        final ListPreference list = findPreference("bootanimation_preference");
        final String current = SystemProperties.get(PROP, "arfox");
        list.setValue(current);
        list.setSummary(list.getEntry() == null ? current : list.getEntry());
        list.setOnPreferenceChangeListener(this);

        mPreview = findPreference("bootanimation_preview");
        setVideo(current);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final String value = newValue.toString();
        final ListPreference list = (ListPreference) preference;
        final int index = list.findIndexOfValue(value);
        list.setSummary(index >= 0 ? list.getEntries()[index] : value);
        SystemProperties.set(PROP, value);
        setVideo(value);
        return true;
    }

    private void setVideo(String value) {
        switch (value) {
            case "minimalist":
                mPreview.setVideo(R.raw.bootanim_minimalist);
                break;
            case "foxyou":
                mPreview.setVideo(R.raw.bootanim_foxyou);
                break;
            case "fox":
                mPreview.setVideo(R.raw.bootanim_fox);
                break;
            default:
                mPreview.setVideo(R.raw.bootanim_arfox);
                break;
        }
    }
}
