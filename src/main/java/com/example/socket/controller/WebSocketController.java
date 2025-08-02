package com.example.socket.controller;

import com.example.socket.entity.MessageSocket;
import com.example.socket.repository.MessageSocketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

/**
 * Controller class for handling WebSocket messages.
 * It receives messages from clients, saves them to the database,
 * and broadcasts a response back to all subscribers.
 */
@Controller
public class WebSocketController {

    @Autowired
    private MessageSocketRepository messageSocketRepository;

    /**
     * Handles incoming messages from clients.
     * The @MessageMapping annotation routes messages sent to the /app/hello destination.
     * The @SendTo annotation sends the return value of the method to all subscribers
     * of the /topic/greetings destination.
     *
     * @param messageContent The string message sent by the client.
     * @return A greeting message to be broadcast back to the clients.
     * @throws Exception if there is a simulated delay error.
     */
    @MessageMapping("/hello")
    @SendTo("/topic/greetings")
    public String greeting(String messageContent) throws Exception {
        // Save the message to the database
        MessageSocket message = new MessageSocket(messageContent);
        messageSocketRepository.save(message);

        // Simulate a delay for demonstration purposes
        Thread.sleep(1000);

        // Return a response to the client
        return "Hello, " + messageContent + "!";
    }
}