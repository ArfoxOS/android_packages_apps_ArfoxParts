/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.parts;

import android.os.Bundle;
import com.android.settingslib.widget.SettingsBasePreferenceFragment;

/** Displays ArfoxOS and third-party open-source credits. */
public final class CreditsFragment extends SettingsBasePreferenceFragment {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.credits_settings, rootKey);
        requireActivity().setTitle(R.string.arfox_credits_title);
    }
}
