package com.example.plumberalert;

import android.app.*;
import android.content.*;
import android.os.Build;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import android.net.Uri;
import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
import java.io.*;
import java.net.*;
import java.util.*;

public class VacancyWorker extends Worker {
    private static final String CHANNEL = "plumber_vacancies";
    private static final String[] QUERIES = {
        "ITI Plumber vacancy Uttar Pradesh",
        "Plumber apprentice Gorakhpur",
        "Railway plumber apprentice India",
        "ITI plumber jobs private company Uttar Pradesh"
    };

    public VacancyWorker(Context c, WorkerParameters p) { super(c, p); }

    @Override public Result doWork() {
        Context ctx = getApplicationContext();
        for (String q : QUERIES) {
            try {
                String url = "https://news.google.com/rss/search?q=" +
                    URLEncoder.encode(q, "UTF-8") + "&hl=hi&gl=IN&ceid=IN:hi";
                HttpURLConnection con = (HttpURLConnection)new URL(url).openConnection();
                con.setConnectTimeout(12000); con.setReadTimeout(12000);
                con.setRequestProperty("User-Agent", "Mozilla/5.0");
                try (InputStream in = con.getInputStream()) {
                    XmlPullParser parser = Xml.newPullParser();
                    parser.setInput(in, "UTF-8");
                    String title = null, link = null;
                    int event = parser.getEventType();
                    while (event != XmlPullParser.END_DOCUMENT) {
                        if (event == XmlPullParser.START_TAG && "item".equals(parser.getName())) {
                            title = null; link = null;
                        } else if (event == XmlPullParser.START_TAG &&
                                   ("title".equals(parser.getName()) || "link".equals(parser.getName()))) {
                            String tag = parser.getName();
                            String value = parser.nextText();
                            if ("title".equals(tag)) title = value;
                            if ("link".equals(tag)) link = value;
                        } else if (event == XmlPullParser.END_TAG && "item".equals(parser.getName())) {
                            if (title != null && link != null) notifyIfNew(ctx, title, link);
                        }
                        event = parser.next();
                    }
                } finally { con.disconnect(); }
            } catch (Exception ignored) { }
        }
        return Result.success();
    }

    private void notifyIfNew(Context ctx, String title, String link) {
        String id = Integer.toHexString((title + link).hashCode());
        android.content.SharedPreferences prefs =
            ctx.getSharedPreferences("seen_vacancies", Context.MODE_PRIVATE);
        if (prefs.getBoolean(id, false)) return;
        prefs.edit().putBoolean(id, true).apply();

        NotificationManager nm = (NotificationManager)ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
        PendingIntent pi = PendingIntent.getActivity(ctx, id.hashCode(), open,
            PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(ctx, CHANNEL)
            : new Notification.Builder(ctx);
        Notification n = b.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("नई Plumber vacancy खबर")
            .setContentText(title)
            .setStyle(new Notification.BigTextStyle().bigText(title))
            .setContentIntent(pi).setAutoCancel(true).build();
        nm.notify(id.hashCode(), n);
    }
}
