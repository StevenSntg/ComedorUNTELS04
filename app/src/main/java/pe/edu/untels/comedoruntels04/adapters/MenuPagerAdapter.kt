package pe.edu.untels.comedoruntels04.adapters

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import pe.edu.untels.comedoruntels04.fragments.MenuTodayFragment
import pe.edu.untels.comedoruntels04.fragments.MenuWeekFragment

class MenuPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> MenuTodayFragment()
            1 -> MenuWeekFragment()
            else -> MenuTodayFragment()
        }
    }
}
