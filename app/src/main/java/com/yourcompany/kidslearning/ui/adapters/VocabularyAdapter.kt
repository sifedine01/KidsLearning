package com.yourcompany.kidslearning.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.model.Vocabulary

class VocabularyAdapter(private val clickListener: (String, String) -> Unit) :
    ListAdapter<Vocabulary, VocabularyAdapter.VocabularyViewHolder>(VocabularyDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VocabularyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_vocabulary, parent, false)
        return VocabularyViewHolder(view)
    }

    override fun onBindViewHolder(holder: VocabularyViewHolder, position: Int) {
        val vocab = getItem(position)
        holder.bind(vocab, clickListener)
    }

    class VocabularyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val wordTextView: TextView = itemView.findViewById(R.id.word_text_view)
        private val imageView: ImageView = itemView.findViewById(R.id.word_image_view)

        fun bind(vocab: Vocabulary, clickListener: (String, String) -> Unit) {
            wordTextView.text = vocab.word

            val context = itemView.context
            val imageResId = context.resources.getIdentifier(
                vocab.imageFileName, "drawable", context.packageName
            )

            if (imageResId != 0) {
                imageView.setImageResource(imageResId)
            } else {
                imageView.setImageResource(R.drawable.ic_launcher_background)
            }

            itemView.setOnClickListener {
                clickListener(vocab.word, vocab.imageFileName)
            }
        }
    }

    class VocabularyDiffCallback : DiffUtil.ItemCallback<Vocabulary>() {
        override fun areItemsTheSame(oldItem: Vocabulary, newItem: Vocabulary): Boolean {
            return oldItem.word == newItem.word
        }

        override fun areContentsTheSame(oldItem: Vocabulary, newItem: Vocabulary): Boolean {
            return oldItem == newItem
        }
    }
}