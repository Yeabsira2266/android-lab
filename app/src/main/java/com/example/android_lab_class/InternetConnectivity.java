package com.example.android_lab_class;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class InternetConnectivity extends AppCompatActivity {

    private static final String LOG_TAG = "InternetConnectivity";

    private EditText mInputName;
    private EditText mInputEmail;
    private TextView mTextServerOutput;
    private Button mBtnSendForm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_internet_connectivity);

        initializeViewControls();
        registerClickHandlers();
    }

    private void initializeViewControls() {
        mInputName = findViewById(R.id.field_register_fullname);
        mInputEmail = findViewById(R.id.field_register_email);
        mTextServerOutput = findViewById(R.id.lbl_response_feedback);
        mBtnSendForm = findViewById(R.id.btn_action_register);
    }

    private void registerClickHandlers() {
        mBtnSendForm.setOnClickListener(v -> handleFormSubmission());
    }

    private void handleFormSubmission() {
        String fullNameStr = mInputName.getText().toString().trim();
        String emailStr = mInputEmail.getText().toString().trim();

        if (fullNameStr.isEmpty() || emailStr.isEmpty()) {
            Toast.makeText(this, "Please enter both name and email", Toast.LENGTH_SHORT).show();
            return;
        }

        new NetworkSubmitterTask(this).execute("register", fullNameStr, emailStr);
    }

    private static class NetworkSubmitterTask extends AsyncTask<String, Void, String> {

        private final WeakReference<InternetConnectivity> activityReference;

        NetworkSubmitterTask(InternetConnectivity hostActivity) {
            this.activityReference = new WeakReference<>(hostActivity);
        }

        @Override
        protected String doInBackground(String... params) {
            String command = params[0];
            String nameVal = params[1];
            String emailVal = params[2];

            if (!"register".equals(command)) {
                return null;
            }

            String[] remoteUrls = {
                    "https://abajifartech.com/mad/insert_data.php",
                    "http://abajifartech.com/mad/insert_data.php"
            };

            String errorMsg = "Unable to connect to server.";

            for (String targetUrlStr : remoteUrls) {
                try {
                    URL targetUrl = new URL(targetUrlStr);

                    HttpURLConnection httpConn = (HttpURLConnection) targetUrl.openConnection();
                    httpConn.setRequestMethod("POST");
                    httpConn.setDoOutput(true);
                    httpConn.setDoInput(true);
                    httpConn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                    httpConn.setConnectTimeout(10000);
                    httpConn.setReadTimeout(10000);

                    String payload = "name=" + URLEncoder.encode(nameVal, "UTF-8") +
                            "&email=" + URLEncoder.encode(emailVal, "UTF-8");

                    try (OutputStream outputWriter = httpConn.getOutputStream()) {
                        outputWriter.write(payload.getBytes(StandardCharsets.UTF_8));
                        outputWriter.flush();
                    }

                    StringBuilder serverResponseBuilder = new StringBuilder();
                    try (BufferedReader inputReader = new BufferedReader(new InputStreamReader(httpConn.getInputStream()))) {
                        String currentLineStr;
                        while ((currentLineStr = inputReader.readLine()) != null) {
                            serverResponseBuilder.append(currentLineStr);
                        }
                    }

                    httpConn.disconnect();
                    return serverResponseBuilder.toString();

                } catch (Exception exception) {
                    Log.e(LOG_TAG, "Connection failed for: " + targetUrlStr, exception);
                    errorMsg = "Error: " + exception.getMessage();
                }
            }

            return errorMsg;
        }

        @Override
        protected void onPostExecute(String resultData) {
            InternetConnectivity act = activityReference.get();
            if (act == null || act.isFinishing()) {
                return;
            }
            if (resultData != null) {
                act.mTextServerOutput.setText(resultData);
            } else {
                act.mTextServerOutput.setText("Error posting data");
            }
        }
    }
}
