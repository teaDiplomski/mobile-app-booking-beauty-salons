package hr.tvz.teatech.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import hr.tvz.teatech.ui.MyResTabsFragment;
import hr.tvz.teatech.ui.ProfileFragment;

public class ProfilePagerAdapter extends FragmentStateAdapter {
    public ProfilePagerAdapter(@NonNull FragmentActivity fa) { super(fa); }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return position == 0 ? new ProfileFragment() : new MyResTabsFragment();
    }

    @Override
    public int getItemCount() { return 2; }
}
