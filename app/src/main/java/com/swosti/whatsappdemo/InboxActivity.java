package com.swosti.whatsappdemo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.swosti.whatsappdemo.adapter.InboxListAdapter;
import com.swosti.whatsappdemo.model.ChatUser;
import com.swosti.whatsappdemo.model.ChatUser.MessageStatus;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class InboxActivity extends AppCompatActivity
        implements InboxListAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private FloatingActionButton fabNewChat;
    private ArrayList<ChatUser> chatList;
    private InboxListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inbox);


        recyclerView = findViewById(R.id.recyclerMessages);
        fabNewChat   = findViewById(R.id.fabNewChat);

        //chatList = buildDummyData();
        chatList = loadFromJson();

        adapter = new InboxListAdapter(this, chatList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        recyclerView.setAdapter(adapter);

        fabNewChat.setOnClickListener(v ->
                Toast.makeText(this, "New Chat", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onClick(int pos) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("name", chatList.get(pos).getName());
        startActivity(intent);
    }



    private ArrayList<ChatUser> loadFromJson() {
        ArrayList<ChatUser> list = new ArrayList<>();
        try {
            // Read res/raw/chat_users.json
            InputStream is = getResources().openRawResource(R.raw.chat_users);
            int size = is.available();
            byte[] buffer = new byte[size];
            //noinspection ResultOfMethodCallIgnored
            is.read(buffer);
            is.close();

            String json = new String(buffer, StandardCharsets.UTF_8);
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                list.add(new ChatUser(
                        obj.getString("name"),
                        obj.getString("lastMessage"),
                        obj.getString("timestamp"),
                        obj.getInt("unreadCount"),
                        obj.getBoolean("isOnline"),
                        obj.getBoolean("isMuted"),
                        MessageStatus.valueOf(obj.getString("messageStatus")),
                        obj.getInt("avatarColorIndex"),
                        obj.getBoolean("isGroup")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }


    private ArrayList<ChatUser> buildDummyData() {
        ArrayList<ChatUser> list = new ArrayList<>();

        list.add(new ChatUser("Rafiqul Islam",
                "Vai kemon acho? Kothay acho ekhon? 😄",
                "12:45 PM", 3, true, false, MessageStatus.NONE, 0, false));

        list.add(new ChatUser("Swosti Dev Team 🚀",
                "New build deployed to staging ✅",
                "12:30 PM", 0, false, false, MessageStatus.READ, 1, true));

        list.add(new ChatUser("Nusrat Jahan",
                "Kal meeting ta ki confirm? Please janao",
                "11:58 AM", 1, true, false, MessageStatus.NONE, 2, false));

        list.add(new ChatUser("Mostak Ahmed",
                "Bhai, Spring Boot er issue ta fix hoise?",
                "11:30 AM", 0, false, false, MessageStatus.DELIVERED, 3, false));

        /*list.add(new ChatUser("Uttara Foundation 📋",
                "Monthly report submission deadline is tomorrow",
                "10:15 AM", 2, false, true, MessageStatus.NONE, 4, true));

        list.add(new ChatUser("Tahmid Hassan",
                "Ok bhai, got it. Thanks a lot! ✅",
                "Yesterday", 0, false, false, MessageStatus.READ, 5, false));

        list.add(new ChatUser("Android Devs BD 🇧🇩",
                "Has anyone tried the new Jetpack Compose BOM?",
                "Yesterday", 5, false, false, MessageStatus.NONE, 6, true));

        list.add(new ChatUser("Mehjabin Akter",
                "Photo gulo pathao please 📸",
                "Yesterday", 0, true, false, MessageStatus.DELIVERED, 7, false));

        list.add(new ChatUser("Arif Hossain",
                "Salary slip lagbe next week er moddhe",
                "Monday", 0, false, false, MessageStatus.READ, 8, false));

        list.add(new ChatUser("Sabrina Sultana",
                "Jazakallahu khayran 🤲",
                "Sunday", 0, false, false, MessageStatus.READ, 9, false));

        list.add(new ChatUser("Fahim Rahman",
                "Office ki kal khola thakbe? Confirm koro",
                "Sunday", 0, false, false, MessageStatus.SENT, 0, false));

        list.add(new ChatUser("Shafiul Alam",
                "Meeting postponed to next Monday 10 AM",
                "Saturday", 0, false, true, MessageStatus.READ, 2, false));
*/
        return list;
    }
}