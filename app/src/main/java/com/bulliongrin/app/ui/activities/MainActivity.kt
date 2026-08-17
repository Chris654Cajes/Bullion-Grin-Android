package com.bulliongrin.app.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bulliongrin.app.R
import com.bulliongrin.app.databinding.ActivityMainBinding
import com.bulliongrin.app.databinding.ItemQuestBinding
import com.bulliongrin.app.gamification.AchievementCatalog
import com.bulliongrin.app.gamification.LevelUtils
import com.bulliongrin.app.gamification.QuestEngine
import com.bulliongrin.app.ui.dialogs.LevelUpDialog
import com.bulliongrin.app.utils.CurrencyUtils
import com.bulliongrin.app.utils.PrefsUtils
import com.bulliongrin.app.viewmodel.SavingsViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: SavingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (PrefsUtils.isFirstRun(this)) {
            startActivity(Intent(this, IntroActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.totalSaved.observe(this) { total ->
            binding.tvTotalSaved.text = CurrencyUtils.formatAmount(this, total ?: 0.0)
        }

        viewModel.userStats.observe(this) { stats ->
            if (stats != null) {
                binding.tvStreak.text = getString(R.string.streak_format, stats.streak)
                binding.tvXP.text = getString(R.string.xp_format, stats.xp)

                val level = LevelUtils.levelForXp(stats.xp)
                val rank = LevelUtils.rankTitle(level)
                binding.tvLevelLabel.text = getString(R.string.level_format, level)
                binding.tvRankTitle.text = rank
                binding.progressXp.progress = LevelUtils.progressPercent(stats.xp)
                binding.tvXpToNext.text = getString(
                    R.string.xp_to_next_format,
                    LevelUtils.xpIntoCurrentLevel(stats.xp),
                    LevelUtils.xpNeededForNextLevel(),
                )
            }
        }

        viewModel.allRecords.observe(this) { records ->
            renderQuests(records ?: emptyList())
        }

        viewModel.depositEvent.observe(this) { event ->
            val result = event.getIfNotHandled() ?: return@observe
            if (result.leveledUp || result.newlyUnlocked.isNotEmpty()) {
                val level = LevelUtils.levelForXp(result.updatedStats.xp)
                val rank = LevelUtils.rankTitle(level)
                val achievements = result.newlyUnlocked.mapNotNull { AchievementCatalog.byId(it) }
                LevelUpDialog.show(this, level, rank, achievements)
            }
        }
    }

    private fun renderQuests(records: List<com.bulliongrin.app.data.entity.SavingsRecord>) {
        val quests = QuestEngine.buildQuests(records)
        binding.layoutQuests.removeAllViews()
        quests.forEach { quest ->
            val itemBinding = ItemQuestBinding.inflate(LayoutInflater.from(this), binding.layoutQuests, false)
            itemBinding.tvQuestTitle.text = quest.title
            itemBinding.tvQuestDesc.text = quest.description
            itemBinding.tvQuestProgress.text = "${quest.progress}/${quest.target}"
            itemBinding.progressQuest.max = quest.target
            itemBinding.progressQuest.progress = quest.progress
            binding.layoutQuests.addView(itemBinding.root)
        }
    }

    private fun setupListeners() {
        binding.btnAddContribution.setOnClickListener {
            startActivity(Intent(this, AddContributionActivity::class.java))
        }

        binding.btnViewRecords.setOnClickListener {
            startActivity(Intent(this, RecordsActivity::class.java))
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnAchievements.setOnClickListener {
            startActivity(Intent(this, AchievementsActivity::class.java))
        }
    }
}
