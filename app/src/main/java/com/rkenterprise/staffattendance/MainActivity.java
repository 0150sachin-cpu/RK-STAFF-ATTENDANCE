
package com.rkenterprise.staffattendance;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.GeolocationPermissions;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.net.Uri;
import android.content.Intent;
import android.os.Build;
import android.provider.MediaStore;
import android.content.ContentValues;
import android.os.Environment;

public class MainActivity extends Activity {

    WebView webView;

    private ValueCallback<Uri[]> fileCallback;
    private Uri cameraImageUri;

    private static final int CAMERA_REQUEST = 101;
    private static final int PERMISSION_REQUEST = 102;

    private static final String APP_URL =
    "https://script.google.com/macros/s/AKfycby00tBjbAzxu9Qcxw9htfH6UIVSrvi2v3DMKd3NCmUi4Qx6QunG0phdsmlDRh5m5iLKxA/exec";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setGeolocationEnabled(true);

        webView.setWebViewClient(new WebViewClient());

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onGeolocationPermissionsShowPrompt(
                    String origin,
                    GeolocationPermissions.Callback callback) {

                boolean allowed =
                    checkSelfPermission(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED ||
                    checkSelfPermission(
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED;

                callback.invoke(origin, allowed, false);
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {

                runOnUiThread(() -> {

                    if (checkSelfPermission(
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED) {

                        request.grant(request.getResources());

                    } else {
                        request.deny();
                    }
                });
            }

            @Override
            public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams params) {

                if (fileCallback != null) {
                    fileCallback.onReceiveValue(null);
                }

                fileCallback = callback;

                openCamera();

                return true;
            }
        });

        requestAppPermissions();
    }

    private void requestAppPermissions() {

        if (Build.VERSION.SDK_INT >= 23) {

            String[] permissions = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.CAMERA
            };

            boolean allGranted = true;

            for (String permission : permissions) {

                if (checkSelfPermission(permission)
                        != PackageManager.PERMISSION_GRANTED) {

                    allGranted = false;
                    break;
                }
            }

            if (!allGranted) {

                requestPermissions(
                    permissions,
                    PERMISSION_REQUEST
                );

                return;
            }
        }

        loadWebsite();
    }

    private void openCamera() {

        try {

            ContentValues values = new ContentValues();

            values.put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "Attendance_" + System.currentTimeMillis() + ".jpg"
            );

            values.put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/jpeg"
            );

            if (Build.VERSION.SDK_INT >= 29) {
                values.put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/RKAttendance"
                );
            }

            cameraImageUri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            );

            if (cameraImageUri == null) {
                finishCamera(null);
                return;
            }

            Intent intent = new Intent(
                MediaStore.ACTION_IMAGE_CAPTURE
            );

            intent.putExtra(
                MediaStore.EXTRA_OUTPUT,
                cameraImageUri
            );

            intent.addFlags(
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION |
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            );

            startActivityForResult(
                intent,
                CAMERA_REQUEST
            );

        } catch (Exception e) {

            finishCamera(null);
        }
    }

    private void finishCamera(Uri[] result) {

        if (fileCallback != null) {

            fileCallback.onReceiveValue(result);
            fileCallback = null;
        }

        if (result == null && cameraImageUri != null) {

            getContentResolver().delete(
                cameraImageUri,
                null,
                null
            );
        }

        cameraImageUri = null;
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        );

        if (requestCode == CAMERA_REQUEST) {

            if (resultCode == RESULT_OK &&
                    cameraImageUri != null) {

                finishCamera(
                    new Uri[]{cameraImageUri}
                );

            } else {

                finishCamera(null);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        );

        if (requestCode == PERMISSION_REQUEST) {

            loadWebsite();
        }
    }

    private void loadWebsite() {
        webView.loadUrl(APP_URL);
    }

    @Override
    public void onBackPressed() {

        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
