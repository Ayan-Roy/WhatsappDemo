package com.swosti.whatsappdemo;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.swosti.whatsappdemo.adapter.ChatAdapter;
import com.swosti.whatsappdemo.model.Message;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {

    private static final int[] AVATAR_COLORS = {
            0xFFE53935, 0xFF5E35B1, 0xFF1E88E5, 0xFF00897B,
            0xFFF4511E, 0xFF43A047, 0xFF039BE5, 0xFF8E24AA,
            0xFF00ACC1, 0xFFFFB300
    };

    private RecyclerView         recyclerView;
    private ChatAdapter          adapter;
    private ArrayList<Message>   messages;
    private EditText             edtMessage;
    private FloatingActionButton btnSend;
    private ImageButton          btnEmoji, btnAttach, btnCamera, btnBack, btnVideo, btnCall, btnMore;
    private TextView             tvChatName, tvToolbarAvatar;
    private LinearLayoutManager  layoutManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Hooks
        recyclerView     = findViewById(R.id.recyclerView);
        edtMessage       = findViewById(R.id.edtMessage);
        btnSend          = findViewById(R.id.btnSend);
        btnEmoji         = findViewById(R.id.btnEmoji);
        btnAttach        = findViewById(R.id.btnAttach);
        btnCamera        = findViewById(R.id.btnCamera);
        btnBack          = findViewById(R.id.btnBack);
        btnVideo         = findViewById(R.id.btnVideo);
        btnCall          = findViewById(R.id.btnCall);
        btnMore          = findViewById(R.id.btnMore);
        tvChatName       = findViewById(R.id.txtName);
        tvToolbarAvatar  = findViewById(R.id.tvToolbarAvatar);

        // Set contact name + avatar
        String userName = getIntent().getStringExtra("name");
        if (userName == null) userName = "";
        tvChatName.setText(userName);
        setupAvatar(userName);

        setupRecyclerView();
        loadMessagesFromJson();
        setupListeners();
    }

    // ── Avatar ────────────────────────────────────────────────────────────────
    private void setupAvatar(String name) {
        int colorIndex = Math.abs(name.hashCode()) % AVATAR_COLORS.length;
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(AVATAR_COLORS[colorIndex]);
        tvToolbarAvatar.setBackground(circle);
        tvToolbarAvatar.setText(getInitials(name));
    }

    private String getInitials(String name) {
        if (name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2)
            return (String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0)).toUpperCase();
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    // ── RecyclerView ──────────────────────────────────────────────────────────
    private void setupRecyclerView() {
        messages      = new ArrayList<>();
        adapter       = new ChatAdapter(messages);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
    }

    // ── Load from JSON ────────────────────────────────────────────────────────
    private void loadMessagesFromJson() {
        messages.clear();
        try {
            InputStream is   = getResources().openRawResource(R.raw.chat_messages);
            byte[]      buf  = new byte[is.available()];
            //noinspection ResultOfMethodCallIgnored
            is.read(buf);
            is.close();

            JSONArray array = new JSONArray(new String(buf, StandardCharsets.UTF_8));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj  = array.getJSONObject(i);
                String     type = obj.getString("type");
                if ("DATE".equals(type)) {
                    messages.add(new Message(obj.getString("text")));
                } else {
                    int msgType = "SENT".equals(type)
                            ? Message.TYPE_SENT : Message.TYPE_RECEIVED;
                    Message msg = new Message(
                            obj.getString("text"),
                            obj.getString("timestamp"),
                            msgType);
                    msg.setDelivered(obj.optBoolean("isDelivered", false));
                    msg.setSeen(obj.optBoolean("isSeen", false));
                    messages.add(msg);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        adapter.notifyDataSetChanged();
        recyclerView.scrollToPosition(messages.size() - 1);
    }

    // ── Listeners ─────────────────────────────────────────────────────────────
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnVideo.setOnClickListener(v -> toast("Video call"));
        btnCall.setOnClickListener(v  -> toast("Voice call"));
        btnMore.setOnClickListener(v  -> toast("More options"));
        btnEmoji.setOnClickListener(v -> toast("Emoji picker"));
        btnAttach.setOnClickListener(v -> toast("Attachment menu"));

        edtMessage.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable editable) {
                boolean empty = editable.toString().trim().isEmpty();
                btnCamera.setVisibility(empty ? View.VISIBLE : View.GONE);
                btnSend.setImageResource(empty ? R.drawable.ic_mic : R.drawable.ic_send);
            }
        });

        btnSend.setOnClickListener(v -> {
            String text = edtMessage.getText().toString().trim();
            if (text.isEmpty()) { toast("Voice recording"); return; }
            Message msg = new Message(text, getCurrentTime(), Message.TYPE_SENT);
            msg.setSeen(false);
            addMessage(msg);
            edtMessage.setText("");
            fakeReply();
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void addMessage(Message message) {
        messages.add(message);
        adapter.notifyItemInserted(messages.size() - 1);
        recyclerView.post(() ->
                recyclerView.smoothScrollToPosition(messages.size() - 1));
    }

    private void fakeReply() {
        recyclerView.postDelayed(() ->
                        addMessage(new Message("Nice! 👍", getCurrentTime(), Message.TYPE_RECEIVED)),
                1000);
    }

    private String getCurrentTime() {
        return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date());
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}