package com.example.fitpulsearena

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fitpulsearena.databinding.ActivityTrainingTipsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

/**
 * Layar Tips & Catatan Latihan menggunakan Retrofit + Coroutines + RecyclerView + ListView Filter
 * lengkap dengan pembedaan HttpException vs IOException & tombol Coba Lagi (Praktek_8 & Praktek_9).
 */
class TrainingTipsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrainingTipsBinding
    private lateinit var postAdapter: PostAdapter

    private var coaches: List<CoachUser> = emptyList()
    private var selectedCoachId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        SettingsManager.applyAppThemeAndLocale(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTrainingTipsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val baseMargin = resources.getDimensionPixelSize(R.dimen.fp_screen_margin)
        ViewCompat.setOnApplyWindowInsetsListener(binding.tipsRoot) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                bars.left + baseMargin,
                bars.top + baseMargin,
                bars.right + baseMargin,
                bars.bottom + baseMargin
            )
            insets
        }

        binding.btnBackTips.setOnClickListener {
            finish()
        }

        postAdapter = PostAdapter(
            daftar = mutableListOf(),
            onKlik = { post -> showTipDetailDialog(post) },
            onHapus = { posisi -> confirmDeleteTip(posisi) }
        )

        binding.rvTrainingTips.layoutManager = LinearLayoutManager(this)
        binding.rvTrainingTips.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )
        binding.rvTrainingTips.adapter = postAdapter

        binding.btnToggleCoachFilter.setOnClickListener {
            binding.listCoaches.isVisible = !binding.listCoaches.isVisible
            if (binding.listCoaches.isVisible && coaches.isEmpty()) {
                loadCoachesDirectory()
            }
        }

        binding.listCoaches.setOnItemClickListener { _, _, position, _ ->
            selectedCoachId = if (position == 0) {
                null
            } else {
                coaches.getOrNull(position - 1)?.id
            }
            binding.listCoaches.isVisible = false
            loadTipsFeed()
        }

        binding.btnRetryTips.setOnClickListener {
            loadTipsFeed()
        }

        binding.btnSubmitTip.setOnClickListener {
            submitNewTip()
        }

        loadTipsFeed()
    }

    private fun loadCoachesDirectory() {
        lifecycleScope.launch {
            try {
                coaches = RetrofitClient.api.getCoaches()
                val labels = buildList {
                    add(getString(R.string.tips_all_coaches_option))
                    coaches.forEach { add(TipsAndGymSpotHelper.formatCoachDisplayLabel(it)) }
                }
                binding.listCoaches.adapter = ArrayAdapter(
                    this@TrainingTipsActivity,
                    android.R.layout.simple_list_item_1,
                    labels
                )
            } catch (_: HttpException) {
                // Direktori opsional; daftar utama tetap berjalan
            } catch (_: IOException) {
                Toast.makeText(
                    this@TrainingTipsActivity,
                    getString(R.string.tips_error_offline),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun loadTipsFeed() {
        binding.progressTips.isVisible = true
        binding.btnRetryTips.isVisible = false
        binding.tvTipsStatus.text = getString(R.string.tips_status_loading)

        lifecycleScope.launch {
            try {
                val coachId = selectedCoachId
                val items = if (coachId == null) {
                    RetrofitClient.api.getRecentTips(limit = 15)
                } else {
                    RetrofitClient.api.getTipsByCoach(userId = coachId)
                }
                postAdapter.tampilkan(items)
                binding.tvTipsStatus.text = getString(R.string.tips_status_loaded_format, items.size)
            } catch (e: HttpException) {
                binding.tvTipsStatus.text = getString(R.string.tips_error_http_format, e.code())
                binding.btnRetryTips.isVisible = true
            } catch (_: IOException) {
                binding.tvTipsStatus.text = getString(R.string.tips_error_offline)
                binding.btnRetryTips.isVisible = true
            } finally {
                binding.progressTips.isVisible = false
            }
        }
    }

    private fun submitNewTip() {
        val payload = TipsAndGymSpotHelper.validateNewTip(
            title = binding.etNewTipTitle.text?.toString().orEmpty(),
            body = binding.etNewTipBody.text?.toString().orEmpty(),
            userId = selectedCoachId ?: 1
        )
        if (payload == null) {
            binding.etNewTipTitle.error = getString(R.string.tips_error_title_empty)
            binding.etNewTipTitle.requestFocus()
            return
        }
        binding.etNewTipTitle.error = null
        binding.btnSubmitTip.isEnabled = false

        lifecycleScope.launch {
            try {
                val created = RetrofitClient.api.createTip(payload)
                postAdapter.sisipkanDiAtas(created)
                binding.rvTrainingTips.scrollToPosition(0)
                binding.etNewTipTitle.text?.clear()
                binding.etNewTipBody.text?.clear()
                binding.tvTipsStatus.text = getString(R.string.tips_status_saved_format, created.id)
            } catch (e: HttpException) {
                binding.tvTipsStatus.text = getString(R.string.tips_error_http_format, e.code())
            } catch (_: IOException) {
                binding.tvTipsStatus.text = getString(R.string.tips_error_offline)
            } finally {
                binding.btnSubmitTip.isEnabled = true
            }
        }
    }

    private fun showTipDetailDialog(post: TrainingTipPost) {
        MaterialAlertDialogBuilder(this)
            .setTitle(post.title)
            .setMessage(post.body)
            .setPositiveButton(R.string.tips_dialog_close, null)
            .show()
    }

    private fun confirmDeleteTip(posisi: Int) {
        val post = postAdapter.ambil(posisi)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.tips_dialog_delete_title)
            .setMessage(getString(R.string.tips_dialog_delete_msg, post.id))
            .setPositiveButton(R.string.tips_dialog_btn_delete) { _, _ ->
                deleteTipFromApi(post)
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun deleteTipFromApi(post: TrainingTipPost) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.deleteTip(post.id)
                if (response.isSuccessful) {
                    val idx = postAdapter.posisiDari(post)
                    if (idx != -1) {
                        postAdapter.hapusPada(idx)
                    }
                    Toast.makeText(
                        this@TrainingTipsActivity,
                        getString(R.string.tips_toast_deleted_format, post.id),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@TrainingTipsActivity,
                        getString(R.string.tips_error_http_format, response.code()),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (_: IOException) {
                Toast.makeText(
                    this@TrainingTipsActivity,
                    getString(R.string.tips_error_offline),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
