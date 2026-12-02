package com.qiyam.ustad.dev;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Menampilkan seluruh halaman bacaan secara menyambung, dan mengarahkan scroll ke bagian pilihan menu. */
public class ReaderActivity extends AppCompatActivity {

    static final String EXTRA_SECTION = "section";
    private static final String TAG = "ReaderActivity";

    private ExecutorService decodeExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader);

        ReadingSection targetSection = parseSection(getIntent().getStringExtra(EXTRA_SECTION));
        setTitle(getString(targetSection.titleRes));

        ScrollView scrollView = findViewById(R.id.readerScroll);
        LinearLayout container = findViewById(R.id.pagesLayout);

        int pageCount = ReadingSection.PAGES.length;
        int[] sourceWidths = new int[pageCount];
        int[] sourceHeights = new int[pageCount];
        ImageView[] pageViews = new ImageView[pageCount];

        for (int i = 0; i < pageCount; i++) {
            String assetFile = ReadingSection.PAGES[i];
            int[] bounds = readBounds(assetFile);
            if (bounds == null) {
                container.addView(createErrorView());
            } else {
                sourceWidths[i] = bounds[0];
                sourceHeights[i] = bounds[1];
                ImageView view = createPageView(assetFile);
                pageViews[i] = view;
                container.addView(view);
            }
        }

        sizePagesAndScroll(scrollView, container, targetSection, sourceWidths, sourceHeights, savedInstanceState == null);
        decodePagesAsync(container, pageViews, targetSection.pageIndex);
    }

    @Override
    protected void onDestroy() {
        if (decodeExecutor != null) {
            decodeExecutor.shutdownNow();
        }
        super.onDestroy();
    }

    private ReadingSection parseSection(@Nullable String sectionName) {
        if (sectionName == null) {
            return ReadingSection.DIBA;
        }
        try {
            return ReadingSection.valueOf(sectionName);
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "Section tidak dikenal: " + sectionName, e);
            return ReadingSection.DIBA;
        }
    }

    private void sizePagesAndScroll(
            ScrollView scrollView,
            LinearLayout container,
            ReadingSection section,
            int[] sourceWidths,
            int[] sourceHeights,
            boolean shouldScrollToSection) {
        container.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                int width = container.getWidth();
                if (width <= 0) {
                    return;
                }
                container.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                int scrollY = 0;
                for (int i = 0; i < container.getChildCount(); i++) {
                    View child = container.getChildAt(i);
                    int sw = sourceWidths[i];
                    int sh = sourceHeights[i];
                    if (sw > 0 && sh > 0) {
                        int scaledHeight = Math.round(width * (sh / (float) sw));
                        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) child.getLayoutParams();
                        lp.height = scaledHeight;
                        child.setLayoutParams(lp);
                        if (i < section.pageIndex) {
                            scrollY += scaledHeight;
                        } else if (i == section.pageIndex && section.offsetY > 0) {
                            scrollY += Math.round(scaledHeight * (section.offsetY / (float) sh));
                        }
                    }
                }

                if (shouldScrollToSection) {
                    int targetY = scrollY;
                    scrollView.post(() -> scrollView.scrollTo(0, targetY));
                }
            }
        });
    }

    private void decodePagesAsync(LinearLayout container, ImageView[] pageViews, int priorityIndex) {
        decodeExecutor = Executors.newSingleThreadExecutor();
        List<Integer> order = buildDecodeOrder(pageViews.length, priorityIndex);
        decodeExecutor.execute(() -> {
            for (int index : order) {
                if (Thread.currentThread().isInterrupted() || isDestroyed() || isFinishing()) {
                    return;
                }
                ImageView targetView = pageViews[index];
                if (targetView == null) {
                    continue;
                }
                Bitmap bitmap = loadPage(ReadingSection.PAGES[index]);
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) {
                        return;
                    }
                    if (bitmap != null) {
                        targetView.setImageBitmap(bitmap);
                    } else {
                        int childIndex = container.indexOfChild(targetView);
                        if (childIndex >= 0) {
                            container.removeViewAt(childIndex);
                            container.addView(createErrorView(), childIndex);
                        }
                    }
                });
            }
        });
    }

    private List<Integer> buildDecodeOrder(int count, int priorityIndex) {
        List<Integer> order = new ArrayList<>(count);
        if (priorityIndex >= 0 && priorityIndex < count) {
            order.add(priorityIndex);
            if (priorityIndex + 1 < count) {
                order.add(priorityIndex + 1);
            }
        }
        for (int i = 0; i < count; i++) {
            if (!order.contains(i)) {
                order.add(i);
            }
        }
        return order;
    }

    @Nullable
    private int[] readBounds(String assetFile) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream stream = getAssets().open(assetFile)) {
            BitmapFactory.decodeStream(stream, null, options);
            if (options.outWidth <= 0 || options.outHeight <= 0) {
                Log.e(TAG, "Gagal membaca ukuran " + assetFile);
                return null;
            }
            return new int[] {options.outWidth, options.outHeight};
        } catch (IOException e) {
            Log.e(TAG, "Gagal membuka " + assetFile, e);
            return null;
        }
    }

    /** Mengembalikan null jika gambar gagal dibaca dari assets. */
    @Nullable
    private Bitmap loadPage(String assetFile) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        try (InputStream stream = getAssets().open(assetFile)) {
            Bitmap bitmap = BitmapFactory.decodeStream(stream, null, options);
            if (bitmap == null) {
                Log.e(TAG, "Gagal decode " + assetFile);
            }
            return bitmap;
        } catch (IOException e) {
            Log.e(TAG, "Gagal membuka " + assetFile, e);
            return null;
        }
    }

    private ImageView createPageView(String description) {
        ImageView imageView = new ImageView(this);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        imageView.setScaleType(ImageView.ScaleType.FIT_XY);
        imageView.setContentDescription(description);
        return imageView;
    }

    private TextView createErrorView() {
        TextView textView = new TextView(this);
        textView.setText(R.string.page_load_error);
        textView.setGravity(Gravity.CENTER);
        int padding = getResources().getDimensionPixelSize(R.dimen.page_error_padding);
        textView.setPadding(padding, padding, padding, padding);
        return textView;
    }
}
