package com.winnie.personalfinancetracker;

import com.winnie.finance.config.DBConnection;

public class PersonalFinanceTracker {

    public static void main(String[] args) {

        DBConnection.getConnection();

    }
}