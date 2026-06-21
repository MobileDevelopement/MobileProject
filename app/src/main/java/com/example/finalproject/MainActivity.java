package com.example.finalproject;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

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

    Button btnSave,btnSync;

    RecyclerView recyclerView;

    MaintenanceAdapter adapter;

    AppDatabase database;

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
        btnSync=findViewById(R.id.btnSync);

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

        btnSync.setOnClickListener(v ->

                MaintenanceWorkHelper.enqueueSync(MainActivity.this)

        );

    }

    private void saveReminder(){

        Executors.newSingleThreadExecutor().execute(() -> {

            String title=etTitle.getText().toString();

            ReminderType type;

            Long date=null;

            Float km=null;

            String value = etValue.getText().toString();

            if(spType.getSelectedItem().toString().equals("DATE_BASED")){

                type = ReminderType.DATE_BASED;

                if(!value.isEmpty()){

                    date = Long.parseLong(value);

                }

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

            long id=database.maintenanceDao().insert(reminder);

            reminder.setId((int)id);

            if(type==ReminderType.DATE_BASED){

                runOnUiThread(() ->
                        MaintenanceAlarmScheduler.scheduleAlarm(
                                MainActivity.this,
                                reminder));

            }

            runOnUiThread(() ->

                    MaintenanceWorkHelper.enqueueSync(MainActivity.this)

            );

            runOnUiThread(this::loadData);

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