package com.example.programmersforce;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

public class WebActivity extends AppCompatActivity {

    WebView webView;
    TextView textView;
    Button retryBtn;
    private ValueCallback<Uri[]> mFilePathCallback;
    ActivityResultLauncher<Intent> openFilePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_site);

        webView = findViewById(R.id.webview);
        textView = findViewById(R.id.textview);
        retryBtn = findViewById(R.id.retrybtn);

        checkConnection();

        retryBtn.setOnClickListener(view -> checkConnection());

        openFilePicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Uri[] res = WebChromeClient.FileChooserParams.parseResult(result.getResultCode(), result.getData());
                    if (mFilePathCallback != null) mFilePathCallback.onReceiveValue(res);
                }
        );
    }

    protected boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = cm.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isConnectedOrConnecting();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void checkConnection() {
        if (isOnline()) {
            webView.loadUrl("https://pf.com.pk/");
            WebSettings webSettings = webView.getSettings();
            webSettings.setJavaScriptEnabled(true);
            webSettings.setAllowFileAccess(true);
            webView.getSettings().setLoadsImagesAutomatically(true);
            webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
            webView.setWebViewClient(new WebViewClient());

            webView.setWebChromeClient(new WebChromeClient() {
                public boolean onShowFileChooser(
                        WebView webView, ValueCallback<Uri[]> filePathCallback,
                        WebChromeClient.FileChooserParams fileChooserParams
                ) {
                    Intent intent = fileChooserParams.createIntent();
                    openFilePicker.launch(intent);
                    mFilePathCallback = filePathCallback;
                    return true;
                }

                private View customview;
                private WebChromeClient.CustomViewCallback customviewcallback;
                private int originalOrientation;
                private int originalSystemVisibility;

                public Bitmap getDefaultVideoPoster() {
                    if (customview == null) {
                        return null;
                    }
                    return BitmapFactory.decodeResource(getApplicationContext().getResources(), 2130837573);
                }

                public void onHideCustomView() {
                    ((FrameLayout) getWindow().getDecorView()).removeView(this.customview);
                    this.customview = null;
                    getWindow().getDecorView().setSystemUiVisibility(this.originalSystemVisibility);
                    setRequestedOrientation(this.originalOrientation);
                    this.customviewcallback.onCustomViewHidden();
                    this.customviewcallback = null;
                }

                public void onShowCustomView(View paramView, WebChromeClient.CustomViewCallback paramCustomViewCallback) {
                    if (this.customview != null) {
                        onHideCustomView();
                        return;
                    }
                    this.customview = paramView;
                    this.originalSystemVisibility = getWindow().getDecorView().getSystemUiVisibility();
                    this.originalOrientation = getRequestedOrientation();
                    this.customviewcallback = paramCustomViewCallback;
                    ((FrameLayout) getWindow().getDecorView()).addView(this.customview, new FrameLayout.LayoutParams(-1, -1));
                    getWindow().getDecorView().setSystemUiVisibility(3846 | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
                }
            });

            webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
                DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                request.setMimeType(mimeType);
                String cookies = CookieManager.getInstance().getCookie(url);
                request.addRequestHeader("cookie", cookies);
                request.addRequestHeader("User-Agent", userAgent);
                request.setDescription("Downloading File...");
                request.setTitle(URLUtil.guessFileName(url, contentDisposition, mimeType));
                request.allowScanningByMediaScanner();
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS,
                        URLUtil.guessFileName(url, contentDisposition, mimeType)
                );
                DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                dm.enqueue(request);

                Toast.makeText(getApplicationContext(), "Downloading File", Toast.LENGTH_LONG).show();
            });


            textView.setVisibility(View.INVISIBLE);
            retryBtn.setEnabled(false);
            retryBtn.setVisibility(View.INVISIBLE);
        } else {
            Toast.makeText(this, "Can't Connect to Internet.", Toast.LENGTH_SHORT).show();
            textView.setText("                      No Connection! \n Please check your internet connection.");
            retryBtn.setEnabled(true);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK) && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}