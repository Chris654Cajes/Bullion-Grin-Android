package com.bulliongrin.app.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bulliongrin.app.R
import com.bulliongrin.app.databinding.ActivityIntroBinding
import com.bulliongrin.app.databinding.ItemIntroPageBinding
import com.bulliongrin.app.utils.PrefsUtils
import com.google.android.material.tabs.TabLayoutMediator

class IntroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIntroBinding

    private val introPages = listOf(
        IntroPage(
            R.string.intro_title_1,
            R.string.intro_desc_1,
            R.drawable.ic_intro_help
        ),
        IntroPage(
            R.string.intro_title_2,
            R.string.intro_desc_2,
            R.drawable.ic_coin
        ),
        IntroPage(
            R.string.intro_title_3,
            R.string.intro_desc_3,
            R.drawable.ic_target
        ),
        IntroPage(
            R.string.intro_title_4,
            R.string.intro_desc_4,
            R.drawable.ic_flame
        ),
        IntroPage(
            R.string.intro_title_5,
            R.string.intro_desc_5,
            R.drawable.ic_report
        ),
        IntroPage(
            R.string.intro_title_6,
            R.string.intro_desc_6,
            R.drawable.ic_trophy
        ),
        IntroPage(
            R.string.intro_title_7,
            R.string.intro_desc_7,
            R.drawable.ic_bell_game
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupListeners()
    }

    private fun setupViewPager() {
        val adapter = IntroAdapter(introPages)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabIndicator, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == introPages.size - 1) {
                    binding.btnNext.text = getString(R.string.get_started)
                } else {
                    binding.btnNext.text = getString(R.string.next)
                }
            }
        })
    }

    private fun setupListeners() {
        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current < introPages.size - 1) {
                binding.viewPager.currentItem = current + 1
            } else {
                finishIntro()
            }
        }

        binding.btnSkip.setOnClickListener {
            finishIntro()
        }
    }

    private fun finishIntro() {
        PrefsUtils.setFirstRunCompleted(this)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    data class IntroPage(val titleRes: Int, val descRes: Int, val imageRes: Int)

    inner class IntroAdapter(private val pages: List<IntroPage>) :
        RecyclerView.Adapter<IntroAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemIntroPageBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemIntroPageBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val page = pages[position]
            holder.binding.tvIntroTitle.setText(page.titleRes)
            holder.binding.tvIntroDesc.setText(page.descRes)
            holder.binding.ivIntroImage.setImageResource(page.imageRes)
        }

        override fun getItemCount(): Int = pages.size
    }
}