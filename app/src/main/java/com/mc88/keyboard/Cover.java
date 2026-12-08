package com.mc88.keyboard;

import android.graphics.*;
import android.graphics.drawable.Drawable;

final class Cover extends Drawable {
    private final Bitmap image;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

    Cover(Bitmap image) { this.image = image; }

    @Override public void draw(Canvas canvas) {
        Rect b = getBounds();
        float scale = Math.max(b.width() / (float) image.getWidth(), b.height() / (float) image.getHeight());
        float w = image.getWidth() * scale, h = image.getHeight() * scale;
        canvas.save();
        canvas.clipRect(b);
        canvas.drawBitmap(image, null, new RectF(b.centerX() - w / 2, b.centerY() - h / 2, b.centerX() + w / 2, b.centerY() + h / 2), paint);
        canvas.restore();
    }

    @Override public void setAlpha(int a) { paint.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { paint.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
