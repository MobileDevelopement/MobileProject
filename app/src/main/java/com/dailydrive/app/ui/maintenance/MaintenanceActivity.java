package com.dailydrive.app.ui.maintenance;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.MaintenanceReminder;
import com.dailydrive.app.data.local.entity.ReminderType;
import com.dailydrive.app.util.InsetsUtil;
import com.dailydrive.app.util.MaintenanceAlarmScheduler;
import com.dailydrive.app.util.MaintenancePeriodicScheduler;
import com.dailydrive.app.util.MaintenanceWorkHelper;
import com.dailydrive.app.util.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MaintenanceActivity extends AppCompatActivity {

    private EditText etTitle, etValue, etCurrentKm;
    private Spinner spType;
    private Button btnSave, btnUpdateKm;
    private RecyclerView recyclerView;
    private MaintenanceAdapter adapter;
    private AppDatabase database;
    private long selectedDateMillis = 0;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maintenance);

        InsetsUtil.applyTopInset(findViewById(R.id.headerBar));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        NotificationHelper.createChannels(this);
        MaintenancePeriodicScheduler.start(this);
        requestNotificationPermissionIfNeeded();
        database = AppDatabase.getInstance(this);

        etTitle = findViewById(R.id.etTitle);
        etValue = findViewById(R.id.etValue);
        etCurrentKm = findViewById(R.id.etCurrentKm);
        spType = findViewById(R.id.spType);
        btnSave = findViewById(R.id.btnSave);
        btnUpdateKm = findViewById(R.id.btnUpdateKm);
        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MaintenanceAdapter();
        recyclerView.setAdapter(adapter);

        String[] items = {"DATE_BASED", "KM_BASED"};
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items);
        spType.setAdapter(arrayAdapter);
        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                etValue.setText("");
                if (position == 0) {
                    etValue.setHint("Select date");
                    etValue.setFocusable(false);
                    etValue.setFocusableInTouchMode(false);
                    etValue.setClickable(true);
                } else {
                    etValue.setHint("Enter kilometers");
                    etValue.setFocusable(true);
                    etValue.setFocusableInTouchMode(true);
                    etValue.setClickable(true);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        loadData();
        seedOdometerFromFuel();
        btnSave.setOnClickListener(v -> saveReminder());
        btnUpdateKm.setOnClickListener(v -> updateOdometer());
        etValue.setOnClickListener(v -> showDatePickerIfNeeded());
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void seedOdometerFromFuel() {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                final Float latest = database.getFuelDao().getLatestOdometerKm();
                if (latest != null && latest > 0) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (etCurrentKm.getText().toString().isEmpty()) {
                                etCurrentKm.setText(String.valueOf(latest));
                            }
                        }
                    });
                }
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }

    private void showDatePickerIfNeeded() {
        if (!"DATE_BASED".equals(spType.getSelectedItem().toString())) {
            return;
        }

        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth, 9, 0, 0);
                    selectedDateMillis = selected.getTimeInMillis();
                    SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    etValue.setText(format.format(selected.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void saveReminder() {
        final String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a reminder title.", Toast.LENGTH_SHORT).show();
            return;
        }

        Runnable task = new Runnable() {
            @Override
            public void run() {
                ReminderType type;
                Long date = null;
                Float km = null;
                String value = etValue.getText().toString();

                if ("DATE_BASED".equals(spType.getSelectedItem().toString())) {
                    type = ReminderType.DATE_BASED;
                    date = selectedDateMillis;
                } else {
                    type = ReminderType.KM_BASED;
                    if (!value.isEmpty()) {
                        try {
                            km = Float.parseFloat(value);
                        } catch (NumberFormatException ignored) { }
                    }
                }

                MaintenanceReminder reminder = new MaintenanceReminder(title, type, date, km, 0);
                long id = database.maintenanceDao().insert(reminder);
                reminder.setId((int) id);

                final ReminderType finalType = type;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (finalType == ReminderType.DATE_BASED) {
                            boolean exact = MaintenanceAlarmScheduler.scheduleAlarm(MaintenanceActivity.this, reminder);
                            if (exact) {
                                Toast.makeText(MaintenanceActivity.this, "Reminder saved.", Toast.LENGTH_SHORT).show();
                            } else {
                                showExactAlarmPermissionDialog();
                            }
                        } else {
                            Toast.makeText(MaintenanceActivity.this, "Reminder saved.", Toast.LENGTH_SHORT).show();
                        }

                        MaintenanceWorkHelper.enqueueSync(MaintenanceActivity.this);
                        etTitle.setText("");
                        etValue.setText("");
                        loadData();
                    }
                });
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }

    private void showExactAlarmPermissionDialog() {
        Toast.makeText(this,
                "Reminder saved, but exact alarm permission is required for exact notifications.",
                Toast.LENGTH_LONG).show();

        new AlertDialog.Builder(this)
                .setTitle("Allow exact alarms?")
                .setMessage("DailyDrive saved your reminder and will still notify you, but for the "
                        + "exact time you need to allow \"Alarms & reminders\" in system settings.")
                .setPositiveButton("Open settings",
                        (d, w) -> MaintenanceAlarmScheduler.requestExactAlarmPermission(this))
                .setNegativeButton("Not now", null)
                .show();
    }

    private void updateOdometer() {
        String text = etCurrentKm.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Enter the current kilometer reading.", Toast.LENGTH_SHORT).show();
            return;
        }

        final float km;
        try {
            km = Float.parseFloat(text);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number.", Toast.LENGTH_SHORT).show();
            return;
        }

        Runnable task = new Runnable() {
            @Override
            public void run() {
                database.maintenanceDao().updateCurrentOdometer(km);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MaintenanceActivity.this,
                                "Odometer updated. Kilometer reminders now use " + km + " km.",
                                Toast.LENGTH_SHORT).show();
                        loadData();
                    }
                });
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }

    private void loadData() {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                List<MaintenanceReminder> list = database.maintenanceDao().getAllReminders();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        adapter.setList(list);
                    }
                });
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }
}
