package com.swosti.whatsappdemo.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.swosti.whatsappdemo.R;
import com.swosti.whatsappdemo.model.Message;

import java.util.ArrayList;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final ArrayList<Message> messages;

    public ChatAdapter(ArrayList<Message> messages) {
        this.messages = messages;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case Message.TYPE_SENT:
                return new SentHolder(inf.inflate(R.layout.item_sent, parent, false));
            case Message.TYPE_RECEIVED:
                return new ReceivedHolder(inf.inflate(R.layout.item_received, parent, false));
            default: // TYPE_DATE
                return new DateHolder(inf.inflate(R.layout.item_date_separator, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message msg = messages.get(position);
        if      (holder instanceof SentHolder)     bindSent((SentHolder) holder, msg);
        else if (holder instanceof ReceivedHolder) bindReceived((ReceivedHolder) holder, msg);
        else if (holder instanceof DateHolder)     bindDate((DateHolder) holder, msg);
    }

    private void bindSent(SentHolder h, Message msg) {
        h.tvMessage.setText(msg.getText());
        h.tvTimestamp.setText(msg.getTimestamp());
        if (msg.isSeen()) {
            h.tvTicks.setText("✓✓");
            h.tvTicks.setTextColor(Color.parseColor("#53BDEB")); // blue = seen
        } else if (msg.isDelivered()) {
            h.tvTicks.setText("✓✓");
            h.tvTicks.setTextColor(Color.parseColor("#8696A0")); // grey = delivered
        } else {
            h.tvTicks.setText("✓");
            h.tvTicks.setTextColor(Color.parseColor("#8696A0")); // grey = sent
        }
    }

    private void bindReceived(ReceivedHolder h, Message msg) {
        h.tvMessage.setText(msg.getText());
        h.tvTimestamp.setText(msg.getTimestamp());
    }

    private void bindDate(DateHolder h, Message msg) {
        h.tvDate.setText(msg.getText());
    }

    @Override
    public int getItemCount() { return messages.size(); }

    // ── ViewHolders ───────────────────────────────────────────────────────────

    static class SentHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTimestamp, tvTicks;
        SentHolder(@NonNull View v) {
            super(v);
            tvMessage   = v.findViewById(R.id.tvMessage);
            tvTimestamp = v.findViewById(R.id.tvTimestamp);
            tvTicks     = v.findViewById(R.id.tvTicks);
        }
    }

    static class ReceivedHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTimestamp;
        ReceivedHolder(@NonNull View v) {
            super(v);
            tvMessage   = v.findViewById(R.id.tvMessage);
            tvTimestamp = v.findViewById(R.id.tvTimestamp);
        }
    }

    static class DateHolder extends RecyclerView.ViewHolder {
        TextView tvDate;
        DateHolder(@NonNull View v) {
            super(v);
            tvDate = v.findViewById(R.id.tvDate);
        }
    }
}