package com.example.android_lab_class;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText mTxtFullName;
    private EditText mTxtPhoneNum;
    private EditText mTxtRecordId;
    private TextView mTvStatusMessage;
    private ListView mLvSavedContacts;

    private Button mBtnSaveRecord;
    private Button mBtnUpdateRecord;
    private Button mBtnDeleteRecord;
    private Button mBtnFetchRecords;

    private DatabaseHandler mDbRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        mDbRepository = new DatabaseHandler(this);

        bindViewElements();
        registerEventHandlers();
    }

    private void bindViewElements() {
        mTxtFullName = findViewById(R.id.et_contact_fullname);
        mTxtPhoneNum = findViewById(R.id.et_contact_phone_number);
        mTxtRecordId = findViewById(R.id.et_contact_record_id);

        mTvStatusMessage = findViewById(R.id.lbl_status_output);
        mLvSavedContacts = findViewById(R.id.list_contact_records);

        mBtnSaveRecord = findViewById(R.id.btn_create_contact);
        mBtnUpdateRecord = findViewById(R.id.btn_edit_contact);
        mBtnDeleteRecord = findViewById(R.id.btn_remove_contact);
        mBtnFetchRecords = findViewById(R.id.btn_fetch_contacts);

        if (mTxtFullName != null) {
            mTxtFullName.requestFocus();
        }
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
    }

    private void registerEventHandlers() {
        mBtnSaveRecord.setOnClickListener(v -> executeSaveAction());
        mBtnFetchRecords.setOnClickListener(v -> executeFetchAction());
        mBtnUpdateRecord.setOnClickListener(v -> executeUpdateAction());
        mBtnDeleteRecord.setOnClickListener(v -> executeDeleteAction());
    }

    private void executeSaveAction() {
        String nameVal = extractCleanText(mTxtFullName);
        String phoneVal = extractCleanText(mTxtPhoneNum);

        if (!TextUtils.isEmpty(nameVal) && !TextUtils.isEmpty(phoneVal)) {
            Contact record = new Contact(nameVal, phoneVal);
            mDbRepository.addContact(record);
            updateFeedbackText("Insert successful");
        } else {
            updateFeedbackText("Please fill empty fields!");
        }
    }

    private void executeFetchAction() {
        List<Contact> recordsList = mDbRepository.getAllContacts();
        List<String> displayStrings = new ArrayList<>();

        for (Contact c : recordsList) {
            displayStrings.add("Id: " + c.getID() + " ,Name: " + c.getName() + " ,Phone: " + c.getPhoneNumber());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getApplicationContext(),
                android.R.layout.simple_list_item_1,
                displayStrings
        );
        mLvSavedContacts.setAdapter(adapter);
    }

    private void executeUpdateAction() {
        boolean hasName = hasValidInput(mTxtFullName);
        boolean hasPhone = hasValidInput(mTxtPhoneNum);
        boolean hasId = hasValidInput(mTxtRecordId);

        if (hasName || hasPhone || hasId) {
            String nameVal = extractCleanText(mTxtFullName);
            String phoneVal = extractCleanText(mTxtPhoneNum);
            String idVal = extractCleanText(mTxtRecordId);

            mDbRepository.addContact(new Contact(nameVal, phoneVal));
            mDbRepository.updatedata(idVal, nameVal, phoneVal);
            updateFeedbackText("Update successful");
        } else {
            updateFeedbackText("Please fill empty fields!");
        }
    }

    private void executeDeleteAction() {
        String idVal = extractCleanText(mTxtRecordId);
        if (!TextUtils.isEmpty(idVal)) {
            mDbRepository.deletedata(idVal);
            updateFeedbackText("Delete successful");
        } else {
            updateFeedbackText("Please fill ID field!");
        }
    }

    private void updateFeedbackText(String infoText) {
        Toast.makeText(getApplicationContext(), infoText, Toast.LENGTH_LONG).show();
        if (mTvStatusMessage != null) {
            mTvStatusMessage.setText(infoText);
        }
    }

    private String extractCleanText(EditText et) {
        return et != null ? et.getText().toString().trim() : "";
    }

    private boolean hasValidInput(EditText field) {
        return !TextUtils.isEmpty(extractCleanText(field));
    }

    boolean validate(EditText text) {
        return hasValidInput(text);
    }
}
