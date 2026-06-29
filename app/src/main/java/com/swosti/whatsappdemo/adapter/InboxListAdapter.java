package com.swosti.whatsappdemo.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.swosti.whatsappdemo.R;
import com.swosti.whatsappdemo.model.ChatUser;

import java.util.ArrayList;

public class InboxListAdapter extends RecyclerView.Adapter<InboxListAdapter.ViewHolder> {

    private static final int[] AVATAR_COLORS = {
            0xFFE53935, // red
            0xFF5E35B1, // deep purple
            0xFF1E88E5, // blue
            0xFF00897B, // teal
            0xFFF4511E, // deep orange
            0xFF43A047, // green
            0xFF039BE5, // light blue
            0xFF8E24AA, // purple
            0xFF00ACC1, // cyan
            0xFFFFB300  // amber
    };

    public interface OnItemClickListener { void onClick(int pos); }

    private final Context context;
    private final ArrayList<ChatUser> chatUsers;
    private final OnItemClickListener listener;

    public InboxListAdapter(Context context,
                            ArrayList<ChatUser> chatUsers,
                            OnItemClickListener listener) {
        this.context   = context;
        this.chatUsers = chatUsers;
        this.listener  = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_inbox, parent, false);
        ViewHolder holder = new ViewHolder(view);
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null)
                listener.onClick(pos);
        });
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        ChatUser u = chatUsers.get(position);

        // Name
        h.tvName.setText(u.getName());

        // Colored circular avatar
        h.tvAvatarInitials.setText(u.getInitials());
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(AVATAR_COLORS[u.getAvatarColorIndex() % AVATAR_COLORS.length]);
        h.tvAvatarInitials.setBackground(circle);

        // Online dot
        h.onlineIndicator.setVisibility(u.isOnline() ? View.VISIBLE : View.GONE);

        // Timestamp
        h.tvTime.setText(u.getTimestamp());

        // Last message
        h.tvLastMessage.setText(u.getLastMessage());

        // Message status ticks
        if (u.getUnreadCount() == 0 && u.getMessageStatus() != ChatUser.MessageStatus.NONE) {
            h.tvMessageStatus.setVisibility(View.VISIBLE);
            switch (u.getMessageStatus()) {
                case SENT:
                    h.tvMessageStatus.setText("✓");
                    h.tvMessageStatus.setTextColor(Color.parseColor("#9E9E9E"));
                    break;
                case DELIVERED:
                    h.tvMessageStatus.setText("✓✓");
                    h.tvMessageStatus.setTextColor(Color.parseColor("#9E9E9E"));
                    break;
                case READ:
                    h.tvMessageStatus.setText("✓✓");
                    h.tvMessageStatus.setTextColor(Color.parseColor("#4FC3F7"));
                    break;
            }
        } else {
            h.tvMessageStatus.setVisibility(View.GONE);
        }

        // Unread badge
        if (u.getUnreadCount() > 0) {
            h.tvUnreadCount.setVisibility(View.VISIBLE);
            h.tvUnreadCount.setText(u.getUnreadCount() > 99
                    ? "99+" : String.valueOf(u.getUnreadCount()));

            GradientDrawable badge = new GradientDrawable();
            badge.setShape(GradientDrawable.OVAL);
            badge.setColor(u.isMuted()
                    ? Color.parseColor("#9E9E9E")
                    : Color.parseColor("#25D366"));
            h.tvUnreadCount.setBackground(badge);

            h.tvLastMessage.setTextColor(Color.parseColor("#212121"));
            h.tvTime.setTextColor(u.isMuted()
                    ? Color.parseColor("#9E9E9E")
                    : Color.parseColor("#25D366"));
        } else {
            h.tvUnreadCount.setVisibility(View.GONE);
            h.tvLastMessage.setTextColor(Color.parseColor("#757575"));
            h.tvTime.setTextColor(Color.parseColor("#9E9E9E"));
        }

        // Mute icon
        h.ivMuted.setVisibility(u.isMuted() ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() { return chatUsers.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView  tvAvatarInitials, tvName, tvTime,
                tvLastMessage, tvMessageStatus, tvUnreadCount;
        View      onlineIndicator;
        ImageView ivMuted;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatarInitials = itemView.findViewById(R.id.tvAvatarInitials);
            tvName           = itemView.findViewById(R.id.tvName);
            tvTime           = itemView.findViewById(R.id.tvTime);
            tvLastMessage    = itemView.findViewById(R.id.tvLastMessage);
            tvMessageStatus  = itemView.findViewById(R.id.tvMessageStatus);
            tvUnreadCount    = itemView.findViewById(R.id.tvUnreadCount);
            onlineIndicator  = itemView.findViewById(R.id.onlineIndicator);
            ivMuted          = itemView.findViewById(R.id.ivMuted);
        }
    }
}