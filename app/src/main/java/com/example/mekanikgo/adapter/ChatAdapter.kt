package com.example.mekanikgo.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mekanikgo.R
import com.example.mekanikgo.model.ChatMessage

class ChatAdapter(
    private val customerId: String
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    private val messages = mutableListOf<ChatMessage>()

    fun setMessages(data: List<ChatMessage>) {
        messages.clear()
        messages.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ChatViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_chat_message,
                parent,
                false
            )

        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ChatViewHolder,
        position: Int
    ) {

        val message = messages[position]

        holder.tvIsiPesan.text = message.isi

        if (message.pengirimId == customerId) {

            // ============================
            // PESAN CUSTOMER → KANAN
            // ============================

            holder.layoutBubble.gravity =
                Gravity.END

            holder.tvIsiPesan.background =
                createBubble(
                    Color.parseColor("#FFC107")
                )

        } else {

            // ============================
            // PESAN MEKANIK → KIRI
            // ============================

            holder.layoutBubble.gravity =
                Gravity.START

            holder.tvIsiPesan.background =
                createBubble(
                    Color.parseColor("#F7F3EA")
                )
        }
    }

    override fun getItemCount(): Int {
        return messages.size
    }

    private fun createBubble(
        color: Int
    ): GradientDrawable {

        return GradientDrawable().apply {

            setColor(color)

            cornerRadius = 22f
        }
    }

    class ChatViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        val layoutBubble: LinearLayout =
            itemView.findViewById(
                R.id.layoutBubble
            )

        val tvIsiPesan: TextView =
            itemView.findViewById(
                R.id.tvIsiPesan
            )
    }
}