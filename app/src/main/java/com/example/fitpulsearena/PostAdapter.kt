package com.example.fitpulsearena

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fitpulsearena.databinding.ItemTrainingTipBinding

/**
 * Custom RecyclerView.Adapter untuk daftar Tips & Catatan Latihan dengan callback
 * klik detail dan tekan lama untuk hapus (Praktek_9 Sec 07).
 */
class PostAdapter(
    private val daftar: MutableList<TrainingTipPost>,
    private val onKlik: (TrainingTipPost) -> Unit,
    private val onHapus: (Int) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(
        val binding: ItemTrainingTipBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemTrainingTipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = daftar[position]
        val ctx = holder.itemView.context

        holder.binding.tvTipTitle.text = post.title
        holder.binding.tvTipBody.text = post.body
        holder.binding.tvTipMeta.text = ctx.getString(
            R.string.tips_item_meta_format,
            post.id,
            post.userId
        )

        holder.itemView.setOnClickListener {
            onKlik(post)
        }
        holder.itemView.setOnLongClickListener {
            val adapterPos = holder.bindingAdapterPosition
            if (adapterPos != RecyclerView.NO_POSITION) {
                onHapus(adapterPos)
            }
            true
        }
    }

    override fun getItemCount(): Int = daftar.size

    fun tampilkan(baru: List<TrainingTipPost>) {
        daftar.clear()
        daftar.addAll(baru)
        notifyDataSetChanged()
    }

    fun sisipkanDiAtas(baru: TrainingTipPost) {
        daftar.add(0, baru)
        notifyItemInserted(0)
    }

    fun ambil(posisi: Int): TrainingTipPost = daftar[posisi]

    fun posisiDari(post: TrainingTipPost): Int = daftar.indexOf(post)

    fun hapusPada(posisi: Int) {
        daftar.removeAt(posisi)
        notifyItemRemoved(posisi)
    }
}
