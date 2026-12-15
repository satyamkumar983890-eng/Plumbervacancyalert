package com.example.plumberalert;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.work.*;

import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    private static final String CHANNEL = "plumber_vacancies";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        createChannel();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 48, 32, 24);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("ITI Plumber Vacancy Alert");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView info = new TextView(this);
        info.setText("\nयह ऐप Google News RSS पर नई खबरें खोजेगा।\n\nखोज: UP ITI Plumber, Gorakhpur Plumber Apprentice, Railway Plumber Apprentice और Private Plumber Jobs.\n\nजाँच लगभग हर 6 घंटे में होगी। नई खबर मिलने पर आवाज़ के साथ नोटिफिकेशन आएगा।");
        info.setTextSize(16);
        layout.addView(info);

        Button enable = new Button(this);
        enable.setText("Vacancy Alert चालू करें");
        layout.addView(enable);
        enable.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 77);
            }
            startChecks();
            Toast.makeText(this, "Vacancy alert चालू करने का अनुरोध भेज दिया गया।", Toast.LENGTH_LONG).show();
        });

        TextView note = new TextView(this);
        note.setText("\nध्यान दें: यह खबरों की खोज है, सरकारी भर्ती की आधिकारिक पुष्टि नहीं। आवेदन करने से पहले संबंधित विभाग/कंपनी की वेबसाइट पर जाँचें। Android बैटरी सेविंग के कारण नोटिफिकेशन में देरी हो सकती है।");
        note.setTextSize(13);
        layout.addView(note);
        setContentView(layout);
        startChecks();
    }

    private void startChecks() {
        Constraints c = new Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED).build();
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
            VacancyWorker.class, 6, TimeUnit.HOURS)
            .setConstraints(c).build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "plumber_vacancy_search", ExistingPeriodicWorkPolicy.UPDATE, request);
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL,
                "Plumber vacancy alerts", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("New ITI Plumber vacancy news");
            ch.enableVibration(true);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE))
                .createNotificationChannel(ch);
        }
    }
}
