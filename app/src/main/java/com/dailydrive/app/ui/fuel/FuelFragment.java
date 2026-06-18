package com.dailydrive.app.ui.fuel;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.dao.FuelDao;
import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.repository.FuelRepository;
import com.dailydrive.app.util.DesignSystem;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class FuelFragment extends Fragment {

   private Button btnLogFuel;
   private TextView tvAverageValue, tvPriceValue, tvLogValue;

   private BarChart barChart;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        return inflater.inflate(R.layout.fragment_fuel, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AppDatabase db = AppDatabase.getInstance(getContext());
        FuelDao fuelDao = db.getFuelDao();
        FuelRepository fuelRepository = new FuelRepository(fuelDao, null);
        FuelViewModelFactory factory = new FuelViewModelFactory(fuelRepository);
        FuelViewModel fuelViewModel = new ViewModelProvider(this, factory).get(FuelViewModel.class);


        //set up views by ID

        btnLogFuel = view.findViewById(R.id.btnLogFuel);
        tvAverageValue = view.findViewById(R.id.tvAverageValue);
        tvPriceValue = view.findViewById(R.id.tvPriceValue);
        tvLogValue = view.findViewById(R.id.tvLogValue);
        barChart = view.findViewById(R.id.barChartFuel);

        //fix bar chart appearance

        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBorders(false);
        barChart.getLegend().setEnabled(false);
        barChart.setScaleEnabled(false);
        barChart.setBackgroundColor(Color.TRANSPARENT);
        barChart.getAxisRight().setEnabled(false);
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setDrawGridLines(false);
        barChart.getXAxis().setTextColor(Color.parseColor(DesignSystem.Color.TEXT_SECONDARY));
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisLeft().setTextColor(Color.parseColor(DesignSystem.Color.TEXT_SECONDARY));
        barChart.getAxisLeft().setAxisMinimum(0f);

        //monthly cost

        fuelViewModel.getMonthlyCost().observe(getViewLifecycleOwner(), cost ->
        {
            tvPriceValue.setText(String.format("₪%.0f",cost));
        });

        //average consumption

        fuelViewModel.getAverageConsumption().observe(getViewLifecycleOwner(), avg ->
        {
            tvAverageValue.setText(String.format("%.1fL", avg));
        });

        fuelViewModel.getMonthlyEntryCount().observe(getViewLifecycleOwner(), count ->
        {
            tvLogValue.setText(count + " logs");
        });

        fuelViewModel.getSixMonthBarData().observe(getViewLifecycleOwner(), data ->
        {
            ArrayList<BarEntry> bars = new ArrayList<>();
            for (int i = 0; i < data.size(); i++) {
                bars.add(new BarEntry(i, data.get(i)));
            }
            barChart.getXAxis().setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                   return getMonth((int)value);
                }
            });
            BarDataSet dataSet = new BarDataSet(bars, "");
            dataSet.setColor(Color.parseColor(DesignSystem.Color.PRIMARY));
            dataSet.setDrawValues(false);
            barChart.setData(new BarData(dataSet));
            barChart.invalidate();
        });

        //button to fuel log bottom sheet
        btnLogFuel.setOnClickListener(new View.OnClickListener() {
            @Override
             public void onClick(View v) {
                new FuelLogBottomSheet().show(getChildFragmentManager(), "FuelLogBottomSheet");
             }
         }
        );

    }

    private String getMonth(int i) {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May",
                "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -(5-i));
        return months[calendar.get(Calendar.MONTH)];
    }
}

