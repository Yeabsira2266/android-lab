package com.example.android_lab_class;

import androidx.annotation.NonNull;

/**
 * Entity class representing a individual contact entry.
 */
public class Contact {
    private int _idNum;
    private String _contactName;
    private String _telephone;

    public Contact() {
        this._idNum = -1;
        this._contactName = "";
        this._telephone = "";
    }

    public Contact(int idCode, String displayName, String mobileNumber) {
        this._idNum = idCode;
        this._contactName = displayName;
        this._telephone = mobileNumber;
    }

    public Contact(String displayName, String mobileNumber) {
        this._contactName = displayName;
        this._telephone = mobileNumber;
    }

    // Modern Getters & Setters
    public int getIdNum() {
        return _idNum;
    }

    public void setIdNum(int idNum) {
        this._idNum = idNum;
    }

    public String getContactName() {
        return _contactName;
    }

    public void setContactName(String contactName) {
        this._contactName = contactName;
    }

    public String getTelephone() {
        return _telephone;
    }

    public void setTelephone(String telephone) {
        this._telephone = telephone;
    }

    // Compatibility methods for database/activity references
    public int getID() {
        return this._idNum;
    }

    public int getId() {
        return this._idNum;
    }

    public void setID(int id) {
        this._idNum = id;
    }

    public void setId(int id) {
        this._idNum = id;
    }

    public String getName() {
        return this._contactName;
    }

    public void setName(String name) {
        this._contactName = name;
    }

    public String getPhoneNumber() {
        return this._telephone;
    }

    public void setPhoneNumber(String phoneNumber) {
        this._telephone = phoneNumber;
    }

    @NonNull
    @Override
    public String toString() {
        return "Id: " + _idNum + " ,Name: " + _contactName + " ,Phone: " + _telephone;
    }
}
