package com.dailydrive.app.ui.fuel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.dailydrive.app.data.local.entity.FuelEntry;
import com.dailydrive.app.data.repository.FuelRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class FuelViewModel extends ViewModel {

           private MutableLiveData<Integer> monthlyEntryCount;
           private MutableLiveData<List<Integer>> sixMonthBarData;
           private LiveData<List<FuelEntry>> allEntries;
           private MutableLiveData<Float> averageConsumption;
           private MutableLiveData<Float> monthlyCost;
           private FuelRepository fuelRepository;

           public FuelViewModel(FuelRepository fuelRepository) {
               this.fuelRepository = fuelRepository;
               this.allEntries = fuelRepository.getAllEntries();
               this.averageConsumption = new MutableLiveData<>(0f);
               this.monthlyCost = new MutableLiveData<>(0f);
               this.sixMonthBarData = new MutableLiveData<>();
               this.monthlyEntryCount = new MutableLiveData<>(0);

               new Thread(()->{ //get initial average consumption per 100 km
                   float avg = fuelRepository.getAverageConsumption();
                   this.averageConsumption.postValue(avg);
               }).start();


               allEntries.observeForever(entries -> {
                   if (entries == null) return;
                   // create a list of 6 zeros, one slot per month
                   List<Integer> barData = new ArrayList<>(Arrays.asList(0,0,0,0,0,0));

                   for (int i = 0; i < 6; i++) {

                       // figure out which month this slot represents
                       Calendar calendar = Calendar.getInstance();
                       calendar.add(Calendar.MONTH, -(5 - i));
                       int month = calendar.get(Calendar.MONTH);
                       int year = calendar.get(Calendar.YEAR);

                       // count how many entries belong to this month
                       int count = 0;
                       for (int j = 0; j < entries.size(); j++) {
                           Calendar entryDate = Calendar.getInstance();
                           entryDate.setTimeInMillis(entries.get(j).getLoggedAtMillis());
                           if (entryDate.get(Calendar.MONTH) == month && entryDate.get(Calendar.YEAR)
                           == year) {
                               count++;
                           }
                       }

                       // put the count in the right slot
                       barData.set(i, count);
                   }

                   sixMonthBarData.setValue(barData);

                   //calculating monthly cost
                   float cost = 0;
                   for (int i = 0; i < entries.size(); i++) {
                       Calendar entryDate = Calendar.getInstance();
                       entryDate.setTimeInMillis(entries.get(i).getLoggedAtMillis());
                       Calendar currentDate = Calendar.getInstance();
                       if (entryDate.get(Calendar.MONTH) == currentDate.get(Calendar.MONTH)
                               && entryDate.get(Calendar.YEAR) == currentDate.get(Calendar.YEAR)) {
                           cost += entries.get(i).getCostLocal();
                       }
                   }
                   this.monthlyCost.setValue(cost);

                   int entryCount = 0;
                   for (int i = 0; i < entries.size(); i++) {
                       Calendar entryDate = Calendar.getInstance();
                       entryDate.setTimeInMillis(entries.get(i).getLoggedAtMillis());
                       Calendar currentTime = Calendar.getInstance();
                       if (entryDate.get(Calendar.MONTH) == currentTime.get(Calendar.MONTH) &&
                           entryDate.get(Calendar.YEAR) == currentTime.get(Calendar.YEAR)) {
                           entryCount++;
                       }
                   }
                   this.monthlyEntryCount.setValue(entryCount);

               });
           }


           public void logFillUp(float liters, float cost, float odometerKm) {
               //creates fuelentry
               FuelEntry fuelEntry = new FuelEntry(liters, cost, odometerKm,
                       System.currentTimeMillis(), false);
               this.fuelRepository.saveEntry(fuelEntry);
               new Thread(()->{ //update average consumption per 100 km
                   float avg = fuelRepository.getAverageConsumption();
                   this.averageConsumption.postValue(avg);
               }).start();
           }


           //setters and getters


    public LiveData<List<FuelEntry>> getAllEntries() {
        return allEntries;
    }


    public LiveData<Float> getAverageConsumption() {
        return averageConsumption;
    }
    public LiveData<Float> getMonthlyCost() {
        return monthlyCost;
    }

    public LiveData<Integer> getMonthlyEntryCount() {
        return monthlyEntryCount;
    }

    public LiveData<List<Integer>> getSixMonthBarData() {
        return sixMonthBarData;
    }
}


