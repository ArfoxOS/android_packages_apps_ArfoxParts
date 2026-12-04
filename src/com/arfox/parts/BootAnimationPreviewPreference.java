/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.parts;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.AttributeSet;
import android.view.Surface;
import android.view.TextureView;
import android.view.ViewGroup;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settingslib.widget.GroupSectionDividerMixin;

/** Inline looping video preview preference for boot animations. */
public final class BootAnimationPreviewPreference extends Preference
        implements TextureView.SurfaceTextureListener, GroupSectionDividerMixin {

    private int mVideoRes;
    private TextureView mTextureView;
    private MediaPlayer mPlayer;
    private Surface mSurface;

    public BootAnimationPreviewPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.bootanimation_preview);
        setSelectable(false);
    }

    public void setVideo(int videoRes) {
        if (mVideoRes == videoRes) return;
        mVideoRes = videoRes;
        startPlayback();
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        holder.setDividerAllowedAbove(false);
        holder.setDividerAllowedBelow(false);

        mTextureView = (TextureView) holder.findViewById(R.id.video_texture_view);
        if (mTextureView == null) return;
        mTextureView.setSurfaceTextureListener(this);
        if (mTextureView.isAvailable()) {
            onSurfaceTextureAvailable(
                    mTextureView.getSurfaceTexture(), mTextureView.getWidth(), mTextureView.getHeight());
        }
    }

    @Override
    public void onDetached() {
        releasePlayer();
        super.onDetached();
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture st, int w, int h) {
        if (mSurface != null) mSurface.release();
        mSurface = new Surface(st);
        startPlayback();
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture st) {
        releasePlayer();
        if (mSurface != null) {
            mSurface.release();
            mSurface = null;
        }
        return true;
    }

    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture st, int w, int h) {}
    @Override public void onSurfaceTextureUpdated(SurfaceTexture st) {}

    private void startPlayback() {
        releasePlayer();
        if (mVideoRes == 0 || mSurface == null) return;
        try {
            mPlayer = new MediaPlayer();
            mPlayer.setDataSource(getContext(),
                    Uri.parse("android.resource://" + getContext().getPackageName() + "/" + mVideoRes));
            mPlayer.setSurface(mSurface);
            mPlayer.setLooping(true);
            mPlayer.setVolume(0f, 0f);
            mPlayer.setOnVideoSizeChangedListener((mp, w, h) -> {
                if (mTextureView == null || w <= 0 || h <= 0) return;
                final ViewGroup.LayoutParams lp = mTextureView.getLayoutParams();
                lp.height = Math.round(getContext().getResources().getDisplayMetrics().density * 240);
                lp.width = Math.round((float) lp.height * w / h);
                mTextureView.setLayoutParams(lp);
            });
            mPlayer.setOnPreparedListener(MediaPlayer::start);
            mPlayer.prepareAsync();
        } catch (Exception ignored) {
            releasePlayer();
        }
    }

    private void releasePlayer() {
        if (mPlayer == null) return;
        try { mPlayer.stop(); } catch (Exception ignored) {}
        mPlayer.release();
        mPlayer = null;
    }
}
