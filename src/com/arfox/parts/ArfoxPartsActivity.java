/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.parts;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

/** Single host for all Arfox Parts screens (modern SettingsLib UI). */
public final class ArfoxPartsActivity extends CollapsingToolbarBaseActivity {

    public static final String ACTION_BOOT_ANIMATION = "com.arfox.parts.BOOT_ANIMATION";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.arfox_parts_activity);

        final FragmentManager fm = getSupportFragmentManager();
        if (fm.findFragmentById(R.id.fragment_container) == null) {
            fm.beginTransaction()
                    .add(R.id.fragment_container, new BootAnimationFragment())
                    .commit();
        }
    }
}
