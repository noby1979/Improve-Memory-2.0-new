package com.sopm.improvememory;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;

import java.io.IOException;
import java.io.InputStream;

/** Loads and caches the pictures stored in the assets folder. */
public class PictureLoader {

    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(96);

    public static Bitmap load(Context context, String path, int reqSize) {
        String key = path + "@" + reqSize;
        Bitmap cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Bitmap bitmap = decode(context, path, reqSize);
        if (bitmap != null) {
            CACHE.put(key, bitmap);
        }
        return bitmap;
    }

    private static Bitmap decode(Context context, String path, int reqSize) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = context.getAssets().open(path)) {
            BitmapFactory.decodeStream(in, null, bounds);
        } catch (IOException e) {
            return null;
        }
        int sample = 1;
        int largest = Math.max(bounds.outWidth, bounds.outHeight);
        while (largest / (sample * 2) >= reqSize) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        try (InputStream in = context.getAssets().open(path)) {
            return BitmapFactory.decodeStream(in, null, opts);
        } catch (IOException e) {
            return null;
        }
    }
}
