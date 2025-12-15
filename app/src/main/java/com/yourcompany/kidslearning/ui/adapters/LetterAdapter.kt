package com.yourcompany.kidslearning.ui.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yourcompany.kidslearning.R
import com.yourcompany.kidslearning.data.model.Letter

class LetterAdapter(private val clickListener: (Letter) -> Unit) :
    ListAdapter<Letter, LetterAdapter.LetterViewHolder>(LetterDiffCallback()) {

    private var completedIds: Set<Int> = emptySet()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LetterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_letter, parent, false)
        return LetterViewHolder(view)
    }

    override fun onBindViewHolder(holder: LetterViewHolder, position: Int) {
        val letter = getItem(position)
        val isCompleted = completedIds.contains(letter.id)
        holder.bind(letter, isCompleted, clickListener)
    }

    fun updateProgress(completedIds: Set<Int>) {
        this.completedIds = completedIds
        notifyDataSetChanged()
    }

    class LetterViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val letterTextView: TextView = itemView.findViewById(R.id.letter_text)
        private val cardView: CardView = itemView.findViewById(R.id.letter_card_view)

        fun bind(letter: Letter, isCompleted: Boolean, clickListener: (Letter) -> Unit) {
            letterTextView.text = letter.char

            itemView.setOnClickListener {
                itemView.animate()
                    .scaleX(1.05f)
                    .scaleY(1.05f)
                    .setDuration(100)
                    .withEndAction {
                        itemView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                        clickListener(letter)
                    }
                    .start()
            }

            if (isCompleted) {
                cardView.setCardBackgroundColor(Color.parseColor("#C8E6C9"))
            } else {
                cardView.setCardBackgroundColor(Color.WHITE)
            }
        }
    }

    class LetterDiffCallback : DiffUtil.ItemCallback<Letter>() {
        override fun areItemsTheSame(oldItem: Letter, newItem: Letter): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Letter, newItem: Letter): Boolean {
            // Note: We only check if the letter object content has changed, excluding completion status handled by the adapter
            return oldItem.char == newItem.char
        }
    }
}