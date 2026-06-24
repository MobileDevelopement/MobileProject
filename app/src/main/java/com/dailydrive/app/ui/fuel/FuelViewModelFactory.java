package com.dailydrive.app.ui.fuel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.dailydrive.app.data.repository.FuelRepository;

public class FuelViewModelFactory implements ViewModelProvider.Factory {

        private FuelRepository fuelRepository;
        public FuelViewModelFactory(FuelRepository fuelRepository) {
              this.fuelRepository = fuelRepository;
        }

    @NonNull
    @SuppressWarnings("unchecked")
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new FuelViewModel(fuelRepository);
    }
}
