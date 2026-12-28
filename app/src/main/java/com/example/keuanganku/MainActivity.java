package com.example.keuanganku;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final int FILE_CHOOSER_REQUEST = 1001;

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;

    @SuppressLint("SetJavaScriptEnabled")
    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);

        // Target SDK 35 draws edge-to-edge, so without this the page slides
        // under the status bar/camera at the top and under the system
        // navigation buttons (or gesture bar) at the bottom, clipping both
        // ends. The WebView ignores its own padding for web content, so it
        // sits inside a wrapper and the wrapper is padded by the system-bar
        // insets instead. That shrinks the WebView itself, so the whole page,
        // including its fixed bottom menu, sits between the system bars.
        boolean nightMode = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int background = Color.parseColor(nightMode ? "#0b1120" : "#f8fafc");
        webView.setBackgroundColor(background);

        // Make the white status/navigation bar strips transparent so the
        // app background colour shows through them, and set the bar icons
        // light on dark backgrounds / dark on light ones so they stay
        // readable. Contrast enforcement would otherwise paint a white
        // scrim behind the bars again.
        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable(background));
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(
                        nightMode ? 0 : lightBars, lightBars);
            }
        } else {
            int flags = window.getDecorView().getSystemUiVisibility();
            if (nightMode) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            } else {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            window.getDecorView().setSystemUiVisibility(flags);
        }

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(background);
        root.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left;
            int top;
            int right;
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars()
                                | WindowInsets.Type.displayCutout());
                left = bars.left;
                top = bars.top;
                right = bars.right;
                bottom = bars.bottom;
            } else {
                //noinspection deprecation
                left = insets.getSystemWindowInsetLeft();
                //noinspection deprecation
                top = insets.getSystemWindowInsetTop();
                //noinspection deprecation
                right = insets.getSystemWindowInsetRight();
                //noinspection deprecation
                bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(left, top, right, bottom);
            return insets;
        });

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams fileChooserParams) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;

                Intent intent;
                if (fileChooserParams != null) {
                    intent = fileChooserParams.createIntent();
                } else {
                    intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                }

                try {
                    //noinspection deprecation
                    startActivityForResult(intent, FILE_CHOOSER_REQUEST);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
            }
        });

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        webView.addJavascriptInterface(new DownloadBridge(), "AndroidFiles");
        webView.addJavascriptInterface(new StorageBridge(), "AndroidStorage");
        setContentView(root);
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != FILE_CHOOSER_REQUEST) {
            return;
        }

        Uri[] result = null;
        if (resultCode == RESULT_OK) {
            result = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
        }
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(result);
            filePathCallback = null;
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private class StorageBridge {
        private File stateFile() {
            return new File(getFilesDir(), "keuanganku-state.json");
        }

        @JavascriptInterface
        public void saveState(String json) {
            try (FileOutputStream output = new FileOutputStream(stateFile())) {
                output.write(json.getBytes(StandardCharsets.UTF_8));
            } catch (Exception ignored) {
                // The page keeps working in memory; Ekspor JSON remains as backup.
            }
        }

        @JavascriptInterface
        public String loadState() {
            File file = stateFile();
            if (!file.exists()) {
                return "";
            }
            try (FileInputStream input = new FileInputStream(file)) {
                byte[] bytes = new byte[(int) file.length()];
                int offset = 0;
                int read;
                while (offset < bytes.length
                        && (read = input.read(bytes, offset, bytes.length - offset)) != -1) {
                    offset += read;
                }
                return new String(bytes, 0, offset, StandardCharsets.UTF_8);
            } catch (Exception ignored) {
                return "";
            }
        }
    }

    private class DownloadBridge {
        @JavascriptInterface
        public void saveFile(String filename, String mimeType, String base64Data) {
            runOnUiThread(() -> {
                try {
                    String safeName = filename == null
                            ? ""
                            : filename.replaceAll("[^A-Za-z0-9._-]", "_");
                    if (safeName.isEmpty()) {
                        safeName = "keuanganku-file";
                    }
                    byte[] bytes = Base64.decode(base64Data, Base64.DEFAULT);
                    String type = (mimeType == null || mimeType.isEmpty())
                            ? "application/octet-stream"
                            : mimeType;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ContentValues values = new ContentValues();
                        values.put(MediaStore.Downloads.DISPLAY_NAME, safeName);
                        values.put(MediaStore.Downloads.MIME_TYPE, type);
                        values.put(
                                MediaStore.Downloads.RELATIVE_PATH,
                                Environment.DIRECTORY_DOWNLOADS);
                        values.put(MediaStore.Downloads.IS_PENDING, 1);

                        Uri uri = getContentResolver().insert(
                                MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                        if (uri == null) {
                            throw new IllegalStateException("Download folder unavailable");
                        }

                        try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                            if (output == null) {
                                throw new IllegalStateException("Could not open download file");
                            }
                            output.write(bytes);
                        }

                        values.clear();
                        values.put(MediaStore.Downloads.IS_PENDING, 0);
                        getContentResolver().update(uri, values, null, null);
                    } else {
                        File folder = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                        if (folder == null) {
                            folder = getFilesDir();
                        }
                        if (!folder.exists()) {
                            //noinspection ResultOfMethodCallIgnored
                            folder.mkdirs();
                        }
                        try (FileOutputStream output =
                                     new FileOutputStream(new File(folder, safeName))) {
                            output.write(bytes);
                        }
                    }

                    Toast.makeText(
                            MainActivity.this,
                            "Tersimpan di Download/" + safeName,
                            Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(
                            MainActivity.this,
                            "Gagal menyimpan file",
                            Toast.LENGTH_LONG).show();
                }
            });
        }
    }
}
