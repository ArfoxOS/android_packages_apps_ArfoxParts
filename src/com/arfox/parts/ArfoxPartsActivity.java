/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.parts;

import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

/** Single host for all Arfox Parts screens (modern SettingsLib UI). */
public final class ArfoxPartsActivity extends CollapsingToolbarBaseActivity {

    public static final String ACTION_BOOT_ANIMATION = "com.arfox.parts.BOOT_ANIMATION";
    public static final String ACTION_CREDITS = "com.arfox.parts.CREDITS";
    public static final String ACTION_DESKTOP_MODE = "com.arfox.parts.DESKTOP_MODE";
    public static final String ACTION_IMITATION_HOOK = "com.arfox.parts.IMITATION_HOOK";
    public static final String EXTRA_PACKAGE = "com.arfox.parts.extra.PACKAGE_NAME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.arfox_parts_activity);

        final String component = getIntent().getComponent() == null
                ? "" : getIntent().getComponent().getClassName();
        final String action = getIntent().getAction();
        final boolean imitation = component.endsWith("ImitationHookTile")
                || ACTION_IMITATION_HOOK.equals(action);
        final boolean credits = component.endsWith("CreditsTile")
                || ACTION_CREDITS.equals(action);
        final boolean desktopMode = component.endsWith("DesktopModeTile")
                || ACTION_DESKTOP_MODE.equals(action);

        final FragmentManager fm = getSupportFragmentManager();
        Fragment fragment = fm.findFragmentById(R.id.fragment_container);
        if (fragment == null) {
            if (imitation) {
                fragment = new ImitationHookFragment();
                final Bundle args = new Bundle();
                args.putString(EXTRA_PACKAGE, getIntent().getStringExtra(EXTRA_PACKAGE));
                fragment.setArguments(args);
            } else if (credits) {
                fragment = new CreditsFragment();
            } else if (desktopMode) {
                fragment = new DesktopModeFragment();
            } else {
                fragment = new BootAnimationFragment();
            }
            fm.beginTransaction()
                    .add(R.id.fragment_container, fragment)
                    .commit();
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                final Fragment current = fm.findFragmentById(R.id.fragment_container);
                if (current instanceof ImitationHookFragment
                        && ((ImitationHookFragment) current).onBackPressed()) {
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });
    }
}
