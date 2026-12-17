package com.example.loginpage;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Button;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class help extends AppCompatActivity {
    private EditText userInput;
    private ImageButton sendButton;
    private Button backButton;
    private RecyclerView chatRecyclerView;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessages;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        // Initialize views
        userInput = findViewById(R.id.userInput);
        sendButton = findViewById(R.id.sendButton);
        backButton = findViewById(R.id.backButton);
        chatRecyclerView = findViewById(R.id.chatRecyclerView);

        // Initialize chat
        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessages);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatAdapter);

        // Add welcome message
        addBotMessage("Hello! How can I help you today?");

        // Back button functionality
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Send button functionality
        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userMessage = userInput.getText().toString().trim();
                if (!userMessage.isEmpty()) {
                    addUserMessage(userMessage);
                    String botResponse = getBotResponse(userMessage);
                    addBotMessage(botResponse);
                    userInput.setText("");
                }
            }
        });
    }

    private void addUserMessage(String message) {
        ChatMessage chatMessage = new ChatMessage(message, true);
        chatMessages.add(chatMessage);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        chatRecyclerView.scrollToPosition(chatMessages.size() - 1);
    }

    private void addBotMessage(String message) {
        ChatMessage chatMessage = new ChatMessage(message, false);
        chatMessages.add(chatMessage);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        chatRecyclerView.scrollToPosition(chatMessages.size() - 1);
    }

    private String getBotResponse(String message) {
        message = message.toLowerCase();
        switch (message) {
            case "hi":
            case "hello":
                return "Hi there! How can I help you?";
            case "how are you?":
                return "I'm a bot, so I'm always good!";
            case "bye":
                return "Goodbye! Have a great day!";
            default:
                return "I'm not sure how to respond to that.";
        }
    }

    // Simple ChatMessage class
    public static class ChatMessage {
        private String message;
        private boolean isUser;

        public ChatMessage(String message, boolean isUser) {
            this.message = message;
            this.isUser = isUser;
        }

        public String getMessage() {
            return message;
        }

        public boolean isUser() {
            return isUser;
        }
    }

    // Simple ChatAdapter class
    public static class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {
        private List<ChatMessage> messages;

        public ChatAdapter(List<ChatMessage> messages) {
            this.messages = messages;
        }

        @Override
        public ChatViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new ChatViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ChatViewHolder holder, int position) {
            ChatMessage message = messages.get(position);
            String displayText = (message.isUser() ? "You: " : "Bot: ") + message.getMessage();
            holder.textView.setText(displayText);
        }

        @Override
        public int getItemCount() {
            return messages.size();
        }

        public static class ChatViewHolder extends RecyclerView.ViewHolder {
            android.widget.TextView textView;

            public ChatViewHolder(android.view.View itemView) {
                super(itemView);
                textView = (android.widget.TextView) itemView;
            }
        }
    }
}