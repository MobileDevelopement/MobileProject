package com.example.finalproject;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import android.app.DatePickerDialog;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.adapter.MaintenanceAdapter;
import com.example.finalproject.database.AppDatabase;
import com.example.finalproject.entity.MaintenanceReminder;
import com.example.finalproject.entity.ReminderType;
import com.example.finalproject.utils.MaintenanceAlarmScheduler;
import com.example.finalproject.utils.MaintenancePeriodicScheduler;
import com.example.finalproject.utils.MaintenanceWorkHelper;
import com.example.finalproject.utils.NotificationHelper;

import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    EditText etTitle, etValue;
    Spinner spType;

    Button btnSave;

    RecyclerView recyclerView;

    MaintenanceAdapter adapter;

    AppDatabase database;
    private long selectedDateMillis = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.createChannels(this);

        MaintenancePeriodicScheduler.start(this);

        database=AppDatabase.getInstance(this);

        etTitle = findViewById(R.id.etTitle);
        etValue = findViewById(R.id.etValue);

        spType=findViewById(R.id.spType);

        btnSave=findViewById(R.id.btnSave);

        recyclerView=findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter=new MaintenanceAdapter();

        recyclerView.setAdapter(adapter);

        String[] items={"DATE_BASED","KM_BASED"};

        ArrayAdapter<String> arrayAdapter=
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_dropdown_item,
                        items);

        spType.setAdapter(arrayAdapter);
        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                etValue.setText("");

                if (position == 0) {

                    etValue.setText("");
                    etValue.setHint("Select Date");

                    etValue.setFocusable(false);
                    etValue.setFocusableInTouchMode(false);
                    etValue.setClickable(true);

                } else {

                    etValue.setText("");
                    etValue.setHint("Enter Kilometers");

                    etValue.setFocusable(true);
                    etValue.setFocusableInTouchMode(true);
                    etValue.setClickable(true);

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }

        });
        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent,
                                       View view,
                                       int position,
                                       long id) {

                if(position == 0){

                    etValue.setHint("Enter date (milliseconds)");

                }else{

                    etValue.setHint("Enter kilometers");

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        loadData();

        btnSave.setOnClickListener(v -> saveReminder());

        etValue.setOnClickListener(v -> {

            if (spType.getSelectedItem().toString().equals("DATE_BASED")) {

                if (spType.getSelectedItem().toString().equals("DATE_BASED")) {

                    Calendar calendar = Calendar.getInstance();

                    DatePickerDialog dialog = new DatePickerDialog(
                            MainActivity.this,
                            (view, year, month, dayOfMonth) -> {

                                Calendar selected = Calendar.getInstance();

                                TimePickerDialog timePickerDialog =
                                        new TimePickerDialog(
                                                MainActivity.this,
                                                (timeView, hourOfDay, minute) -> {

                                                    selected.set(
                                                            year,
                                                            month,
                                                            dayOfMonth,
                                                            hourOfDay,
                                                            minute,
                                                            0
                                                    );

                                                    selectedDateMillis =
                                                            selected.getTimeInMillis();

                                                    SimpleDateFormat format =
                                                            new SimpleDateFormat(
                                                                    "dd/MM/yyyy HH:mm",
                                                                    Locale.getDefault());

                                                    etValue.setText(
                                                            format.format(selected.getTime())
                                                    );

                                                },
                                                calendar.get(Calendar.HOUR_OF_DAY),
                                                calendar.get(Calendar.MINUTE),
                                                true
                                        );

                                timePickerDialog.show();

                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                    );

                    dialog.show();

                }

            }});

    }

    private void saveReminder(){

        Executors.newSingleThreadExecutor().execute(() -> {

            String title=etTitle.getText().toString();

            ReminderType type;

            Long date=null;

            Float km=null;

            String value = etValue.getText().toString();

            if (spType.getSelectedItem().toString().equals("DATE_BASED")) {

                type = ReminderType.DATE_BASED;

                date = selectedDateMillis;

            }else{

                type = ReminderType.KM_BASED;

                if(!value.isEmpty()){

                    km = Float.parseFloat(value);

                }

            }

            MaintenanceReminder reminder=
                    new MaintenanceReminder(
                            title,
                            type,
                            date,
                            km,
                            0
                    );

            long id = database.maintenanceDao().insert(reminder);

            reminder.setId((int) id);

            if(type == ReminderType.DATE_BASED){

                runOnUiThread(() ->
                        MaintenanceAlarmScheduler.scheduleAlarm(
                                MainActivity.this,
                                reminder));

            }

// مباشرة بعد الحفظ اعمل OneTimeWorkRequest
            runOnUiThread(() -> {

                MaintenanceWorkHelper.enqueueSync(MainActivity.this);

                loadData();

            });

        });

    }

    private void loadData(){

        Executors.newSingleThreadExecutor().execute(() -> {

            List<MaintenanceReminder> list=
                    database.maintenanceDao().getAllReminders();

            runOnUiThread(() -> adapter.setList(list));

        });

    }

}