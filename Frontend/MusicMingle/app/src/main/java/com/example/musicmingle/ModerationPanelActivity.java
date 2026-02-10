package com.example.musicmingle;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class ModerationPanelActivity extends AppCompatActivity {

    private LinearLayout reportsContainer;
    private String modUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moderation_panel);

        reportsContainer = findViewById(R.id.reports_container);
        modUsername = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE)
                .getString("loggedInUser", null);

        fetchReports();

        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    private void fetchReports() {
        reportsContainer.removeAllViews();

        String url = "http://coms-3090-021.class.las.iastate.edu:8080/moderation/reports/pending";

        try {
            JSONObject body = new JSONObject();
            body.put("modUsername", modUsername); // required by backend

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                    response -> {
                        if ("success".equalsIgnoreCase(response.optString("status"))) {
                            JSONArray reports = response.optJSONArray("reports");
                            if (reports != null) {
                                for (int i = 0; i < reports.length(); i++) {
                                    JSONObject report = reports.optJSONObject(i);
                                    if (report != null) addReportView(report);
                                }
                            } else {
                                Toast.makeText(this, "No pending reports found.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Server returned failure status.", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Toast.makeText(this, "Failed to load reports", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            String errorBody = new String(error.networkResponse.data);
                            Log.e("MOD_PANEL", "Error response: " + errorBody);
                        } else {
                            Log.e("MOD_PANEL", "No network response received");
                        }
                    });

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void addReportView(JSONObject report) {
        View reportView = getLayoutInflater().inflate(R.layout.item_report_entry, reportsContainer, false);

        TextView reportText = reportView.findViewById(R.id.report_text);
        Button approveBtn = reportView.findViewById(R.id.approve_button);
        Button dismissBtn = reportView.findViewById(R.id.dismiss_button);

        String reportId = report.optString("id", "unknown");
        String reporter = report.optString("reporterUsername", "unknown");
        String reported = report.optString("reportedUsername", "unknown");
        String reason = report.optString("reason", "(no reason provided)");

        String displayText = reporter + " reported " + reported + "\nReason: " + reason;
        reportText.setText(displayText);

        approveBtn.setOnClickListener(v -> resolveReport(reportId, "APPROVED", reportView));
        dismissBtn.setOnClickListener(v -> resolveReport(reportId, "DISMISSED", reportView));

        reportsContainer.addView(reportView);
    }

    private void resolveReport(String reportId, String resolution, View viewToRemove) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/moderation/reports/" + reportId + "/resolve";

        try {
            JSONObject body = new JSONObject();
            body.put("modUsername", modUsername);
            body.put("resolution", resolution);
            body.put("notes", "Resolved via app");

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, body,
                    response -> {
                        Toast.makeText(this, "Report " + resolution.toLowerCase(), Toast.LENGTH_SHORT).show();
                        reportsContainer.removeView(viewToRemove);
                    },
                    error -> {
                        Toast.makeText(this, "Failed to resolve report", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    });

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
