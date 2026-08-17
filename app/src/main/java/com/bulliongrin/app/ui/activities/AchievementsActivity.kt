package com.bulliongrin.app.ui.activities

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.bulliongrin.app.databinding.ActivityAchievementsBinding
import com.bulliongrin.app.gamification.AchievementCatalog
import com.bulliongrin.app.ui.adapters.AchievementAdapter
import com.bulliongrin.app.viewmodel.SavingsViewModel

class AchievementsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAchievementsBinding
    private val viewModel: SavingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAchievementsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvAchievements.layoutManager = GridLayoutManager(this, 3)
        binding.btnBack.setOnClickListener { finish() }

        viewModel.userStats.observe(this) { stats ->
            val unlocked = stats?.achievements
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                ?: emptySet()
            binding.rvAchievements.adapter = AchievementAdapter(AchievementCatalog.all(), unlocked)
        }
    }
}
