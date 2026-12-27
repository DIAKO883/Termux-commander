package com.vahid.termuxcommander;

import android.app.IntentService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

/** Receives the result bundle returned by Termux RUN_COMMAND. */
public class PluginResultsService extends IntentService {
    public static final String PREFS = "termux_results";
    public static final String KEY_OUTPUT = "output";
    public static final String KEY_EXIT = "exit_code";
    public static final String KEY_TIME = "received_at";

    public PluginResultsService() {
        super("PluginResultsService");
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        if (intent == null) return;
        Bundle result = intent.getBundleExtra("result");
        if (result == null) {
            result = intent.getExtras();
        }
        if (result == null) return;

        String stdout = result.getString("stdout", "");
        String stderr = result.getString("stderr", "");
        String errorMessage = result.getString("errmsg", "");
        int exitCode = result.getInt("exitCode", -999);
        int internalError = result.getInt("err", 0);

        StringBuilder text = new StringBuilder();
        if (!stdout.isEmpty()) text.append(stdout);
        if (!stderr.isEmpty()) {
            if (text.length() > 0) text.append("\n");
            text.append("[stderr]\n").append(stderr);
        }
        if (!errorMessage.isEmpty()) {
            if (text.length() > 0) text.append("\n");
            text.append("[Termux error]\n").append(errorMessage);
        }
        if (internalError != 0 && internalError != -1) {
            if (text.length() > 0) text.append("\n");
            text.append("[Termux internal error code: ").append(internalError).append("]");
        }
        if (text.length() == 0) text.append("(خروجی خالی است)");
        text.append("\n\nExit code: ").append(exitCode);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit()
            .putString(KEY_OUTPUT, text.toString())
            .putInt(KEY_EXIT, exitCode)
            .putLong(KEY_TIME, System.currentTimeMillis())
            .apply();
    }
}
