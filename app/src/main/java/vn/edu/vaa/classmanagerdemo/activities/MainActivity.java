package vn.edu.vaa.classmanagerdemo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import vn.edu.vaa.classmanagerdemo.R;
import vn.edu.vaa.classmanagerdemo.storage.ActionLogger;
import vn.edu.vaa.classmanagerdemo.storage.AppPreferenceManager;
import vn.edu.vaa.classmanagerdemo.utils.ExplanationBuilder;
import vn.edu.vaa.classmanagerdemo.utils.NavigationHelper;

public class MainActivity extends AppCompatActivity {
    private AppPreferenceManager prefs;
    private ActionLogger logger;
    private TextView tvWelcome, txtStatus, txtExplanation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new AppPreferenceManager(this);
        if (!prefs.isLoggedIn()) {
            goLogin();
            return;
        }
        setContentView(R.layout.activity_main);
        logger = new ActionLogger(this);
        initViews();
        initListeners();
        renderUserInfo();
        NavigationHelper.setupBottomNavigation(this, R.id.nav_home);
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        txtStatus = findViewById(R.id.txtMainStatus);
        txtExplanation = findViewById(R.id.txtExplanation);
    }

    private void initListeners() {
        Button btnSettings = findViewById(R.id.btnSettings);
        Button btnStudents = findViewById(R.id.btnStudents);
        Button btnTodos = findViewById(R.id.btnTodos);
        Button btnNoteLog = findViewById(R.id.btnNoteLog);
        Button btnImportExport = findViewById(R.id.btnImportExport);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        btnStudents.setOnClickListener(v -> startActivity(new Intent(this, StudentActivity.class)));
        btnTodos.setOnClickListener(v -> startActivity(new Intent(this, TodoActivity.class)));
        btnNoteLog.setOnClickListener(v -> startActivity(new Intent(this, NoteLogActivity.class)));
        btnImportExport.setOnClickListener(v -> startActivity(new Intent(this, ImportExportActivity.class)));
        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (prefs != null && prefs.isLoggedIn() && tvWelcome != null) {
            renderUserInfo();
            NavigationHelper.setupBottomNavigation(this, R.id.nav_home);
        }
    }

    private void renderUserInfo() {
        String fullName = prefs.getFullName().isEmpty() ? prefs.getUsername() : prefs.getFullName();
        tvWelcome.setText("Xin chào, " + fullName + " • " + (prefs.isRememberLogin() ? "đang giữ đăng nhập" : "không giữ đăng nhập"));
        txtStatus.setText("Đăng nhập bằng tài khoản: " + prefs.getUsername());
        txtExplanation.setText(ExplanationBuilder.build(
                "Mở Dashboard sau đăng nhập",
                "Đọc session hiện tại từ SharedPreferences: loggedIn, rememberLogin, currentUserId, username, fullName.",
                "Nếu loggedIn=false thì chuyển về LoginActivity. Nếu LoginActivity thấy rememberLogin=true thì tự động vào Dashboard.",
                "Hiển thị các chức năng quản lý bình thường: sinh viên, công việc, ghi chú, import/export, tài khoản.",
                "SharedPreferences APP_PREFS lưu session; SQLite lưu dữ liệu người dùng và dữ liệu quản lý.",
                "Người dùng có thể thao tác app như một app quản lý bình thường và đăng xuất khi cần."
        ));
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất tài khoản hiện tại?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    logger.log("Logout: " + prefs.getUsername());
                    prefs.clearLoginSession();
                    // Reset to light mode upon logout
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    goLogin();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void goLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
