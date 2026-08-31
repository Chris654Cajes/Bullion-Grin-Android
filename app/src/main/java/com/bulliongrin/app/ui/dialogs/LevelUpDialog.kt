package com.bulliongrin.app.ui.dialogs

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.Window
import android.widget.TextView
import com.bulliongrin.app.R
import com.bulliongrin.app.gamification.Achievement
import com.bulliongrin.app.utils.InsetsUtils

object LevelUpDialog {

    fun show(activity: Activity, newLevel: Int, rankTitle: String, unlockedAchievements: List<Achievement>) {
        if (activity.isFinishing) return

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_level_up, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        InsetsUtils.applySystemBarInsetsToDialog(dialog)

        view.findViewById<TextView>(R.id.tvNewLevel).text = activity.getString(R.string.level_number_format, newLevel)
        view.findViewById<TextView>(R.id.tvRankTitle).text = rankTitle

        val achievementsView = view.findViewById<TextView>(R.id.tvUnlockedAchievements)
        if (unlockedAchievements.isNotEmpty()) {
            achievementsView.visibility = android.view.View.VISIBLE
            achievementsView.text = activity.getString(
                R.string.badges_unlocked_format,
                unlockedAchievements.joinToString(", ") { it.title },
            )
        }

        view.findViewById<android.widget.Button>(R.id.btnDismiss).setOnClickListener { dialog.dismiss() }

        dialog.setCancelable(true)
        dialog.show()

        val badge = view.findViewById<android.widget.ImageView>(R.id.ivBadge)
        val scaleX = ObjectAnimator.ofFloat(badge, "scaleX", 0f, 1.15f, 1f)
        val scaleY = ObjectAnimator.ofFloat(badge, "scaleY", 0f, 1.15f, 1f)
        val rotate = ObjectAnimator.ofFloat(badge, "rotation", -30f, 0f)
        AnimatorSet().apply {
            playTogether(scaleX, scaleY, rotate)
            duration = 450
            start()
        }
    }
}
