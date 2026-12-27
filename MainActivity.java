package com.vahid.termuxcommander;

import android.app.*;
import android.content.*;
import android.os.*;
import android.speech.RecognizerIntent;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private EditText commandInput;
    private TextView output;
    private static final int SPEECH_REQUEST = 41;
    private static final int COMMAND_RESULT_REQUEST = 5101;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 28, 24, 24);

        TextView title = new TextView(this);
        title.setText("Termux Commander  •  نسخه آزمایشی");
        title.setTextSize(22);
        page.addView(title);

        TextView note = new TextView(this);
        note.setText("دستور را بنویسید یا با میکروفون بگویید. اجرای هر دستور نیازمند تأیید شماست.");
        note.setPadding(0, 12, 0, 12);
        page.addView(note);

        commandInput = new EditText(this);
        commandInput.setHint("مثلاً: pwd");
        commandInput.setMinLines(2);
        page.addView(commandInput);

        Button voice = new Button(this);
        voice.setText("🎤 دریافت فرمان صوتی");
        voice.setOnClickListener(v -> startVoice());
        page.addView(voice);

        Button run = new Button(this);
        run.setText("بررسی و اجرای دستور");
        run.setOnClickListener(v -> confirmAndRun());
        page.addView(run);

        output = new TextView(this);
        output.setText("خروجی در این قسمت نمایش داده می‌شود.");
        output.setTextIsSelectable(true);
        output.setPadding(0, 20, 0, 0);
        page.addView(output);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);
        restoreLastResult();
    }

    @Override protected void onResume() {
        super.onResume();
        restoreLastResult();
    }

    private void restoreLastResult() {
        String last = getSharedPreferences(PluginResultsService.PREFS, MODE_PRIVATE)
            .getString(PluginResultsService.KEY_OUTPUT, null);
        if (last != null && output != null) output.setText(last);
    }

    private void startVoice() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR");
        try { startActivityForResult(i, SPEECH_REQUEST); }
        catch (Exception e) { output.setText("تشخیص گفتار روی این دستگاه در دسترس نیست: " + e.getMessage()); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == SPEECH_REQUEST && result == RESULT_OK && data != null) {
            ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty()) commandInput.setText(matches.get(0));
        }
    }

    private void confirmAndRun() {
        String command = commandInput.getText().toString().trim();
        if (command.isEmpty()) { output.setText("ابتدا دستور را وارد کنید."); return; }

        // MVP allowlist: فقط چند دستور مشاهده‌ای و بی‌خطر.
        String[] allowed = {"pwd", "whoami", "date", "uname -a", "python --version", "git --version", "ls -la"};
        boolean safe = false;
        for (String item : allowed) if (item.equals(command)) safe = true;
        if (!safe) {
            output.setText("این نسخه آزمایشی فقط دستورهای بررسیِ از پیش تعیین‌شده را اجرا می‌کند. دستور واردشده هنوز در فهرست مجاز نیست.");
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("تأیید اجرای دستور")
            .setMessage(command)
            .setNegativeButton("لغو", null)
            .setPositiveButton("اجرا", (d, w) -> runInTermux(command))
            .show();
    }

    private void runInTermux(String command) {
        String termuxBin = "/data/data/com.termux/files/usr/bin/";
        String path = termuxBin + "bash";
        Intent intent = new Intent();
        intent.setClassName("com.termux", "com.termux.app.RunCommandService");
        intent.setAction("com.termux.RUN_COMMAND");
        intent.putExtra("com.termux.RUN_COMMAND_PATH", path);
        intent.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", new String[]{"-lc", command});
        intent.putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home");
        intent.putExtra("com.termux.RUN_COMMAND_BACKGROUND", true);
        intent.putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0");

        try {
            Intent resultIntent = new Intent(this, PluginResultsService.class);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
            PendingIntent resultPendingIntent = PendingIntent.getService(
                this, COMMAND_RESULT_REQUEST, resultIntent, flags);
            intent.putExtra("com.termux.RUN_COMMAND_PENDING_INTENT", resultPendingIntent);

            if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent);
            else startService(intent);
            output.setText("دستور به Termux ارسال شد. پس از پایان اجرا، خروجی همین‌جا نمایش داده می‌شود.");
        } catch (Exception e) {
            output.setText("ارسال ناموفق بود: " + e.getMessage() +
                "\nTermux، گزینه allow-external-apps و مجوز RUN_COMMAND را بررسی کنید.");
        }
    }
}
