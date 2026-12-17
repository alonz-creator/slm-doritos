package com.example.slm_doritos.message

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.example.slm_doritos.R

class MessageAdapter(
    context: Context,
    private val messages: List<MessageModel>
) : ArrayAdapter<MessageModel>(context, 0, messages) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(
            R.layout.item_message, parent, false
        )

        val item = messages[position]

        val imgAvatar = view.findViewById<ImageView>(R.id.avatarImg)
        val tvSender = view.findViewById<TextView>(R.id.textSender)
        val tvMessage = view.findViewById<TextView>(R.id.textMessage)

        tvSender.text = item.senderName
        tvMessage.text = "${item.messageText} • ${item.timestamp}"

        Glide.with(context)
            .load(item.avatarUrl)
            .circleCrop()
            .placeholder(R.drawable.ic_profil)
            .error(R.drawable.ic_profil)
            .into(imgAvatar)

        return view
    }
}
