package com.bulliongrin.app.ui.activities

import android.content.Intent
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.animation.DecelerateInterpolator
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

    override fun onResume() {
        super.onResume()
        val total = viewModel.totalSaved.value
        binding.tvTotalSaved.text = CurrencyUtils.formatAmount(this, total ?: 0.0)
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
                animateXpProgress(LevelUtils.progressPercent(stats.xp))
                binding.tvXpToNext.text = getString(
                    R.string.xp_to_next_format,
                    LevelUtils.xpIntoCurrentLevel(stats.xp),
                    LevelUtils.xpNeededForNextLevel(level),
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

    /** Slides the Wealth XP progress bar from its current value to [target], with a smooth ease-out. */
    private fun animateXpProgress(target: Int) {
        val targetProgress = target.coerceIn(0, binding.progressXp.max)
        val animator = ObjectAnimator.ofInt(binding.progressXp, "progress", targetProgress)
        animator.duration = 700L
        animator.interpolator = DecelerateInterpolator()
        animator.start()
    }

    private fun renderQuests(records: List<com.bulliongrin.app.data.entity.SavingsRecord>) {
        val quests = QuestEngine.buildQuests(records)
        binding.layoutQuests.removeAllViews()
        quests.forEachIndexed { index, quest ->
            val itemBinding = ItemQuestBinding.inflate(LayoutInflater.from(this), binding.layoutQuests, false)
            itemBinding.tvQuestTitle.text = quest.title
            itemBinding.tvQuestDesc.text = quest.description
            itemBinding.tvQuestProgress.text = "${quest.progress}/${quest.target}"
            itemBinding.progressQuest.max = quest.target
            binding.layoutQuests.addView(itemBinding.root)
            animateQuestProgress(itemBinding.progressQuest, quest.progress, index)
        }
    }

    /** Slides each quest card in and animates its progress bar up to the current value. */
    private fun animateQuestProgress(progressBar: android.widget.ProgressBar, target: Int, index: Int) {
        progressBar.alpha = 0f
        progressBar.translationY = progressBar.resources.displayMetrics.density * 40f

        val slideIn = progressBar.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(300)
            .setStartDelay((index * 120).toLong())

        slideIn.withEndAction {
            progressBar.alpha = 1f
            progressBar.translationY = 0f
            val targetProgress = target.coerceIn(0, progressBar.max)
            val barAnimator = ObjectAnimator.ofInt(progressBar, "progress", targetProgress)
            barAnimator.duration = 600L
            barAnimator.interpolator = DecelerateInterpolator()
            barAnimator.start()
        }
        slideIn.start()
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
