package com.example.finalproject.entity;

/**
 * Distinguishes between reminders triggered by a calendar date
 * (handled via AlarmManager exact alarms) and reminders triggered
 * by accumulated kilometers (handled via a weekly PeriodicWorkRequest).
 */
public enum ReminderType {
    DATE_BASED,
    KM_BASED
}
