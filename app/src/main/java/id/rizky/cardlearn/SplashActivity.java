package id.rizky.cardlearn;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // 1. STATUS BAR DINAMIS
        aturStatusBar();

        // 2. Handler jeda 2 detik (menggunakan Looper.getMainLooper() untuk stabilitas)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }, 2000);
    }

    private void aturStatusBar() {
        int modeGelapSistem = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (modeGelapSistem == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                getWindow().setStatusBarColor(Color.BLACK);
                getWindow().getDecorView().setSystemUiVisibility(0);
            } else {
                getWindow().setStatusBarColor(Color.WHITE);
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(modeGelapSistem == android.content.res.Configuration.UI_MODE_NIGHT_YES
                    ? Color.BLACK
                    : Color.parseColor("#E2E8F0"));
        }
    }
}