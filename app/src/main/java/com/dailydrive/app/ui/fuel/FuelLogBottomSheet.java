package com.dailydrive.app.ui.fuel;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.dao.FuelDao;
import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.repository.FuelRepository;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

public class FuelLogBottomSheet extends BottomSheetDialogFragment {

    private EditText etLiters, etCost, etOdometerKm;
    private MaterialButton btnSaveFuelLog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        return inflater.inflate(R.layout.bottom_sheet_fuel_log, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getDialog() != null && getDialog().getWindow() != null) {  //safety check
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent); //for UI purposes, so white background doesn't show
        }

        //set up views by ID
        etLiters = view.findViewById(R.id.etLiters);
        etCost = view.findViewById(R.id.etCost);
        etOdometerKm = view.findViewById(R.id.etOdometerKm);
        btnSaveFuelLog = view.findViewById(R.id.btnSaveFuelLog);

        //
        AppDatabase db = AppDatabase.getInstance(getContext());
        FuelDao fuelDao = db.getFuelDao();
        FuelRepository fuelRepository = new FuelRepository(fuelDao, null);
        FuelViewModelFactory factory = new FuelViewModelFactory(fuelRepository);
        FuelViewModel fuelViewModel = new ViewModelProvider(requireParentFragment(),
                factory).get(FuelViewModel.class);

        //when entry is logged

        btnSaveFuelLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (etLiters.getText().toString().isEmpty() ||
                        etCost.getText().toString().isEmpty() ||
                        etOdometerKm.getText().toString().isEmpty()) {
                    return;
                }
                float liters = Float.parseFloat(etLiters.getText().toString());
                float cost = Float.parseFloat(etCost.getText().toString());
                float odometerKm = Float.parseFloat(etOdometerKm.getText().toString());
                fuelViewModel.logFillUp(liters, cost, odometerKm);
                dismiss();
            }
        });
    }
}

