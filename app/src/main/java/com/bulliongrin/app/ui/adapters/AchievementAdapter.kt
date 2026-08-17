package com.bulliongrin.app.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bulliongrin.app.R
import com.bulliongrin.app.databinding.ItemAchievementBinding
import com.bulliongrin.app.gamification.Achievement

class AchievementAdapter(
    private val achievements: List<Achievement>,
    private val unlockedIds: Set<String>,
) : RecyclerView.Adapter<AchievementAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAchievementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(achievements[position], unlockedIds.contains(achievements[position].id))
    }

    override fun getItemCount(): Int = achievements.size

    class ViewHolder(private val binding: ItemAchievementBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(achievement: Achievement, unlocked: Boolean) {
            binding.tvBadgeTitle.text = achievement.title
            binding.tvBadgeDesc.text = achievement.description
            binding.ivBadgeIcon.setImageResource(achievement.iconRes)

            if (unlocked) {
                binding.ivBadgeBg.setBackgroundResource(R.drawable.bg_badge_unlocked)
                binding.ivBadgeIcon.alpha = 1f
                binding.ivLock.visibility = android.view.View.GONE
                binding.tvBadgeTitle.alpha = 1f
            } else {
                binding.ivBadgeBg.setBackgroundResource(R.drawable.bg_badge_locked)
                binding.ivBadgeIcon.alpha = 0.25f
                binding.ivLock.visibility = android.view.View.VISIBLE
                binding.tvBadgeTitle.alpha = 0.5f
            }
        }
    }
}
