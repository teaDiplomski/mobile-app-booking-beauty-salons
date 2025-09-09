package hr.tvz.teatech.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Collections;
import java.util.List;

import hr.tvz.teatech.model.ReservationDto;

public class ReservationsViewModel extends ViewModel {
    private final MutableLiveData<List<ReservationDto>> all = new MutableLiveData<>(Collections.emptyList());
    public LiveData<List<ReservationDto>> getAll() { return all; }
    public void setAll(List<ReservationDto> list) { all.setValue(list); }
}