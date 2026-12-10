package app.dan.extension;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Process;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Settings screen opened from the launcher shortcut "Cài đặt patch".
 * Built in code because extensions cannot ship layout resources.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class PatchSettingsActivity extends Activity {
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = PatchSettings.prefs(this);
        setTitle("Cài đặt patch");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);

        root.addView(header("Quảng cáo"));
        root.addView(toggle(PatchSettings.KEY_HIDE_ADS, true,
                "Ẩn quảng cáo",
                "Chặn banner, quảng cáo native và toàn màn hình của Google, bỏ ô quảng cáo chèn trong danh sách tin."));
        root.addView(toggle(PatchSettings.KEY_SKIP_ADS_INIT, true,
                "Không khởi tạo SDK quảng cáo",
                "Tiết kiệm RAM và CPU lúc mở app. Chỉ có tác dụng khi đang ẩn quảng cáo."));

        root.addView(toggle(PatchSettings.KEY_HIDE_FLOATING, true,
                "Ẩn nút nổi",
                "Ẩn nút \"Điểm danh nhận quà\" ở trang chủ và nút nổi ở trang Việc làm."));

        root.addView(header("Hiệu năng"));
        root.addView(toggle(PatchSettings.KEY_NO_FEED_AUTOPLAY, true,
                "Tắt tự phát video ở trang chủ",
                "Cuộn mượt hơn trên máy yếu. Video vẫn phát khi mở chi tiết tin."));

        root.addView(header("Tin đã xem (trang chủ \"Dành cho bạn\")"));
        root.addView(toggle(PatchSettings.KEY_HIDE_VIEWED, true,
                "Ẩn tin đã xem",
                "Không gợi ý lại tin bạn đã mở. Nhớ tối đa 5.000 tin trong 30 ngày."));
        root.addView(toggle(PatchSettings.KEY_RECORD_OPENED, true,
                "Ghi nhớ tin đã mở",
                "Lưu tin khi bạn mở trang chi tiết."));
        root.addView(toggle(PatchSettings.KEY_RECORD_SEEN, false,
                "Ghi nhớ cả tin đã lướt qua",
                "Tin hiện trên màn hình \"Dành cho bạn\" cũng tính là đã xem. Mạnh tay hơn, feed thay đổi nhanh hơn."));
        Button clearViewed = new Button(this);
        updateClearLabel(clearViewed);
        clearViewed.setOnClickListener(v -> {
            ViewedAds.clear();
            clearViewed.setText("Đã xoá lịch sử tin đã xem");
        });
        root.addView(clearViewed, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(header("Quyền riêng tư"));
        root.addView(toggle(PatchSettings.KEY_NO_TELEMETRY, true,
                "Chặn telemetry",
                "Không gửi sự kiện phân tích và marketing (Firebase Analytics, ECS/CTS của Chợ Tốt, "
                        + "Airbridge, Facebook, Google Tag Manager). Không ảnh hưởng đăng nhập và chống gian lận."));
        root.addView(toggle(PatchSettings.KEY_CLEAN_SHARE_LINKS, true,
                "Link chia sẻ sạch",
                "Bỏ utm_*, fbclid và các tham số theo dõi khỏi link khi chia sẻ hoặc sao chép. Link tin đăng còn dạng chotot.com/<mã tin>.htm."));
        root.addView(toggle(PatchSettings.KEY_NO_CRASH_REPORTS, true,
                "Không gửi báo cáo crash",
                "Tắt Crashlytics. Báo cáo crash có kèm mã tài khoản và họ tên."));

        root.addView(header("Thanh điều hướng dưới cùng"));
        root.addView(bottomNavSection());

        root.addView(header("Giao diện tối"));
        root.addView(darkModeGroup());

        TextView note = new TextView(this);
        note.setText("Thay đổi có hiệu lực sau khi khởi động lại app.");
        note.setPadding(0, dp(16), 0, dp(8));
        root.addView(note);

        Button restart = new Button(this);
        restart.setText("Khởi động lại Chợ Tốt");
        restart.setOnClickListener(v -> restartApp());
        root.addView(restart, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(header("Ủng hộ tác giả"));
        TextView donate = new TextView(this);
        donate.setText("Bộ patch miễn phí. Nếu thấy hữu ích, bạn có thể ủng hộ qua VietQR (mở trang GitHub).");
        donate.setPadding(0, dp(4), 0, dp(4));
        root.addView(donate);
        Button donateButton = new Button(this);
        donateButton.setText("Ủng hộ tác giả");
        donateButton.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(DONATE_URL)));
            } catch (Throwable ignored) {
                // No browser installed: nothing to do.
            }
        });
        root.addView(donateButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private TextView header(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        view.setPadding(0, dp(16), 0, dp(4));
        return view;
    }

    private LinearLayout toggle(String key, boolean def, String title, String summary) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        Switch sw = new Switch(this);
        sw.setText(title);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sw.setChecked(prefs.getBoolean(key, def));
        sw.setOnCheckedChangeListener((b, checked) -> prefs.edit().putBoolean(key, checked).apply());
        row.addView(sw);

        TextView sub = new TextView(this);
        sub.setText(summary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setAlpha(0.7f);
        row.addView(sub);
        return row;
    }

    private LinearLayout bottomNavSection() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        java.util.Set<String> seen = prefs.getStringSet(BottomNavFilter.KEY_SEEN_TABS, java.util.Collections.emptySet());
        if (seen.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Mở Chợ Tốt một lần để app nhận danh sách tab từ server, rồi quay lại đây.");
            box.addView(empty);
            return box;
        }
        java.util.List<String> sorted = new java.util.ArrayList<>(seen);
        java.util.Collections.sort(sorted);
        for (String entry : sorted) {
            int sep = entry.indexOf('|');
            String key = sep < 0 ? entry : entry.substring(0, sep);
            String label = sep < 0 ? entry : entry.substring(sep + 1);
            Switch sw = new Switch(this);
            sw.setText(label + "  (" + key + ")");
            boolean isHome = "home".equals(key);
            java.util.Set<String> hidden = prefs.getStringSet(BottomNavFilter.KEY_HIDDEN_TABS, java.util.Collections.emptySet());
            sw.setChecked(!hidden.contains(key));
            sw.setEnabled(!isHome); // the app requires the Home tab
            sw.setOnCheckedChangeListener((b, show) -> {
                java.util.Set<String> next = new java.util.HashSet<>(
                        prefs.getStringSet(BottomNavFilter.KEY_HIDDEN_TABS, java.util.Collections.emptySet()));
                if (show) next.remove(key); else next.add(key);
                prefs.edit().putStringSet(BottomNavFilter.KEY_HIDDEN_TABS, next).apply();
            });
            box.addView(sw);
        }
        TextView hint = new TextView(this);
        hint.setText("Tắt để ẩn tab. Trang chủ luôn hiện. Có hiệu lực sau khi khởi động lại.");
        hint.setAlpha(0.7f);
        box.addView(hint);
        return box;
    }

    private RadioGroup darkModeGroup() {
        RadioGroup group = new RadioGroup(this);
        String[] labels = {"Tắt (luôn sáng)", "Theo hệ thống", "Luôn tối"};
        int current = PatchSettings.darkMode();
        for (int i = 0; i < labels.length; i++) {
            RadioButton button = new RadioButton(this);
            button.setId(1000 + i);
            button.setText(labels[i]);
            button.setGravity(Gravity.CENTER_VERTICAL);
            group.addView(button);
            if (i == current) button.setChecked(true);
        }
        group.setOnCheckedChangeListener((g, checkedId) -> {
            prefs.edit().putInt(PatchSettings.KEY_DARK_MODE, checkedId - 1000).apply();
            PatchSettings.applyDarkMode();
        });
        return group;
    }

    private void updateClearLabel(Button button) {
        button.setText("Xoá lịch sử tin đã xem");
        new Thread(() -> {
            int n = ViewedAds.size();
            runOnUiThread(() -> button.setText("Xoá lịch sử tin đã xem (" + n + " tin)"));
        }).start();
    }

    private static final String DONATE_URL =
            "https://github.com/dangleh/chotot-patches/blob/main/.donate/donate.md";

    private void restartApp() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(launch);
        }
        finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }
}
