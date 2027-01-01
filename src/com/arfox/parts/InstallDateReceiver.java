/*
 * Copyright (C) 2027 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.parts;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

public final class InstallDateReceiver extends BroadcastReceiver {

    static final String KEY_FIRST_BOOT_TS = "arfox_first_boot_ts";
    private static final long MIN_VALID_TIMESTAMP_MS = 1735689600000L; // 2025-01-01T00:00:00Z

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        final long now = System.currentTimeMillis();
        if (now < MIN_VALID_TIMESTAMP_MS) {
            return;
        }
        final ContentResolver cr = context.getContentResolver();
        if (Settings.Global.getLong(cr, KEY_FIRST_BOOT_TS, 0L) <= 0L) {
            Settings.Global.putLong(cr, KEY_FIRST_BOOT_TS, now);
        }
    }
}
