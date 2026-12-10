package com.onelinux.s24.ui.expressive

import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import com.onelinux.s24.R

/** Gives every preference the Expressive look: rounded 20dp tiles separated by 4dp gaps, emphasized category headers. */
object ExpressivePrefs {
    fun apply(group: PreferenceGroup) {
        for (i in 0 until group.preferenceCount) {
            val p: Preference = group.getPreference(i)
            if (p is PreferenceGroup) {
                if (p is PreferenceCategory) p.layoutResource = R.layout.pref_category_expressive
                apply(p)
            } else {
                p.layoutResource = R.layout.pref_item_expressive
            }
        }
    }
}
