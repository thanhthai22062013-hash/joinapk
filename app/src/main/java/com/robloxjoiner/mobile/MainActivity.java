package com.robloxjoiner.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String QT_PACKAGE = "com.roblox.client";
    private static final String VNG_PACKAGE = "com.roblox.client.vnggames";

    private RadioGroup versionGroup;
    private EditText linkInput;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(getColor(R.color.app_bg));
        getWindow().setNavigationBarColor(getColor(R.color.app_bg));
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        setContentView(createContent());
    }

    private View createContent() {
        int pad = dp(22);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.TOP);
        root.setPadding(pad, dp(34), pad, pad);
        root.setBackgroundColor(getColor(R.color.app_bg));

        TextView title = new TextView(this);
        title.setText("RobloxJoiner");
        title.setTextColor(getColor(R.color.ink));
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("Chọn Roblox, dán link server và tham gia.");
        subtitle.setTextColor(getColor(R.color.muted));
        subtitle.setTextSize(14);
        LinearLayout.LayoutParams subParams = matchWrap();
        subParams.topMargin = dp(5);
        root.addView(subtitle, subParams);

        TextView versionLabel = label("CHỌN LOẠI ROBLOX");
        LinearLayout.LayoutParams labelParams = matchWrap();
        labelParams.topMargin = dp(28);
        root.addView(versionLabel, labelParams);

        versionGroup = new RadioGroup(this);
        versionGroup.setOrientation(RadioGroup.VERTICAL);
        RadioButton qt = new RadioButton(this);
        qt.setId(View.generateViewId());
        qt.setText("Roblox QT (Quốc tế)");
        qt.setTextSize(16);
        qt.setTextColor(getColor(R.color.ink));
        qt.setButtonTintList(android.content.res.ColorStateList.valueOf(getColor(R.color.accent)));
        RadioButton vng = new RadioButton(this);
        vng.setId(View.generateViewId());
        vng.setText("Roblox VNG");
        vng.setTextSize(16);
        vng.setTextColor(getColor(R.color.ink));
        vng.setButtonTintList(android.content.res.ColorStateList.valueOf(getColor(R.color.accent)));
        versionGroup.addView(qt, new RadioGroup.LayoutParams(-1, dp(48)));
        versionGroup.addView(vng, new RadioGroup.LayoutParams(-1, dp(48)));
        versionGroup.check(qt.getId());
        root.addView(versionGroup, matchWrap());

        TextView linkLabel = label("LINK SERVER");
        LinearLayout.LayoutParams linkLabelParams = matchWrap();
        linkLabelParams.topMargin = dp(18);
        root.addView(linkLabel, linkLabelParams);

        linkInput = new EditText(this);
        linkInput.setTextSize(15);
        linkInput.setTextColor(getColor(R.color.ink));
        linkInput.setHintTextColor(getColor(R.color.muted));
        linkInput.setHint("Dán link Private Server vào đây...");
        linkInput.setSingleLine(false);
        linkInput.setMinLines(2);
        linkInput.setMaxLines(4);
        linkInput.setGravity(Gravity.TOP | Gravity.START);
        linkInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI |
                InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        linkInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        linkInput.setBackground(getDrawable(R.drawable.input_bg));
        linkInput.setPadding(dp(13), dp(12), dp(13), dp(12));
        LinearLayout.LayoutParams inputParams = matchWrap();
        inputParams.topMargin = dp(9);
        root.addView(linkInput, inputParams);

        Button joinButton = new Button(this);
        joinButton.setText("VÀO SERVER");
        joinButton.setAllCaps(false);
        joinButton.setTextColor(getColor(android.R.color.white));
        joinButton.setTextSize(16);
        joinButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        joinButton.setBackground(getDrawable(R.drawable.button_bg));
        joinButton.setPadding(dp(16), dp(7), dp(16), dp(7));
        LinearLayout.LayoutParams buttonParams = matchWrap();
        buttonParams.topMargin = dp(18);
        root.addView(joinButton, buttonParams);
        joinButton.setOnClickListener(v -> joinServer());

        statusText = new TextView(this);
        statusText.setText("Ứng dụng không cần đăng nhập và không lưu link.");
        statusText.setTextColor(getColor(R.color.muted));
        statusText.setTextSize(12);
        statusText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.topMargin = dp(15);
        root.addView(statusText, statusParams);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(getColor(R.color.app_bg));
        scrollView.addView(root);
        return scrollView;
    }

    private void joinServer() {
        final String deepLink;
        try {
            deepLink = ServerLinkParser.toDeepLink(linkInput.getText().toString());
        } catch (ServerLinkParser.LinkException e) {
            showError(e.getMessage());
            return;
        }

        boolean isVng = versionGroup.getCheckedRadioButtonId() ==
                ((RadioButton) versionGroup.getChildAt(1)).getId();
        String packageName = isVng ? VNG_PACKAGE : QT_PACKAGE;
        String versionName = isVng ? "Roblox VNG" : "Roblox QT";

        if (!isInstalled(packageName)) {
            showError(versionName + " chưa được cài trên điện thoại này. Hãy cài đúng phiên bản rồi thử lại.");
            return;
        }

        statusText.setTextColor(getColor(R.color.muted));
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(deepLink));
        intent.setPackage(packageName);
        try {
            startActivity(intent);
            statusText.setText("Đã gửi link đến " + versionName + ". Nếu không vào được, hãy kiểm tra link và quyền Private Server.");
        } catch (ActivityNotFoundException | SecurityException e) {
            showError(versionName + " đã cài nhưng không nhận được link này. Hãy cập nhật Roblox rồi thử lại.");
        }
    }

    private boolean isInstalled(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void showError(String message) {
        statusText.setText(message);
        statusText.setTextColor(getColor(R.color.error));
        new AlertDialog.Builder(this)
                .setTitle("Không thể tham gia")
                .setMessage(message)
                .setPositiveButton("ĐÃ HIỂU", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(getColor(R.color.ink));
        view.setTextSize(13);
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
