package hr.tvz.teatech.config;

import hr.tvz.teatech.model.SalonDetailsResponse;

public interface OnServiceClickListener {
    void onServiceClick(SalonDetailsResponse.ServiceDto service);
}
