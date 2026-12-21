package com.example.android_lab_class;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DemoActivity extends AppCompatActivity {

    private EditText mEtPersonName;
    private TextView mTvHeaderTitle;
    private Button mBtnSubmitName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.demo);

        setupViewReferences();
        setupListeners();
    }

    private void setupViewReferences() {
        mTvHeaderTitle = findViewById(R.id.txt_header_title);
        mEtPersonName = findViewById(R.id.field_input_firstname);
        mBtnSubmitName = findViewById(R.id.btn_save_entry);

        if (mTvHeaderTitle != null) {
            mTvHeaderTitle.setText("Enter Your Name");
        }
    }

    private void setupListeners() {
        mBtnSubmitName.setOnClickListener(v -> processFormSave());
    }

    private void processFormSave() {
        String inputName = mEtPersonName.getText().toString().trim();
        if (!TextUtils.isEmpty(inputName)) {
            Toast.makeText(DemoActivity.this, "Saved: " + inputName, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(DemoActivity.this, "Please enter your name", Toast.LENGTH_SHORT).show();
        }
    }
}
