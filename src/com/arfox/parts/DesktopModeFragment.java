/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.parts;

import android.content.ContentResolver;
import android.database.ContentObserver;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import androidx.preference.Preference;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

/** Controls Desktop Mode and peripheral auto-enable options. */
public final class DesktopModeFragment extends SettingsBasePreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String KEY_DESKTOP_MODE = Settings.Global.ARFOX_DESKTOP_MODE;
    private static final String KEY_ON_KEYBOARD = Settings.Global.ARFOX_DESKTOP_MODE_ON_KEYBOARD;
    private static final String KEY_ON_MOUSE = Settings.Global.ARFOX_DESKTOP_MODE_ON_MOUSE;

    private SwitchPreferenceCompat mDesktopSwitch;
    private SwitchPreferenceCompat mKeyboardSwitch;
    private SwitchPreferenceCompat mMouseSwitch;

    private final ContentObserver mObserver = new ContentObserver(
            new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            syncPreferences();
        }
    };

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.desktop_mode_settings, rootKey);
        requireActivity().setTitle(R.string.desktop_mode_title);

        mDesktopSwitch = findPreference(KEY_DESKTOP_MODE);
        mKeyboardSwitch = findPreference(KEY_ON_KEYBOARD);
        mMouseSwitch = findPreference(KEY_ON_MOUSE);

        mDesktopSwitch.setOnPreferenceChangeListener(this);
        mKeyboardSwitch.setOnPreferenceChangeListener(this);
        mMouseSwitch.setOnPreferenceChangeListener(this);

        if (requireContext().getResources().getConfiguration().smallestScreenWidthDp < 600) {
            mDesktopSwitch.setEnabled(false);
            mDesktopSwitch.setSummary(R.string.desktop_mode_external_only_summary);
            mKeyboardSwitch.setEnabled(false);
            mMouseSwitch.setEnabled(false);
        }

        syncPreferences();
    }

    @Override
    public void onResume() {
        super.onResume();
        syncPreferences();
        final ContentResolver cr = requireContext().getContentResolver();
        cr.registerContentObserver(
                Settings.Global.getUriFor(KEY_DESKTOP_MODE), false, mObserver);
        cr.registerContentObserver(
                Settings.Global.getUriFor(KEY_ON_KEYBOARD), false, mObserver);
        cr.registerContentObserver(
                Settings.Global.getUriFor(KEY_ON_MOUSE), false, mObserver);
    }

    @Override
    public void onPause() {
        super.onPause();
        requireContext().getContentResolver().unregisterContentObserver(mObserver);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final boolean checked = Boolean.TRUE.equals(newValue);
        return Settings.Global.putInt(
                requireContext().getContentResolver(),
                preference.getKey(),
                checked ? 1 : 0);
    }

    private void syncPreferences() {
        final ContentResolver cr = requireContext().getContentResolver();
        if (mDesktopSwitch != null) {
            mDesktopSwitch.setChecked(Settings.Global.getInt(cr, KEY_DESKTOP_MODE, 0) != 0);
        }
        if (mKeyboardSwitch != null) {
            mKeyboardSwitch.setChecked(Settings.Global.getInt(cr, KEY_ON_KEYBOARD, 0) != 0);
        }
        if (mMouseSwitch != null) {
            mMouseSwitch.setChecked(Settings.Global.getInt(cr, KEY_ON_MOUSE, 0) != 0);
        }
    }
}
