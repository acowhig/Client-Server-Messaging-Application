package cs250.hw3;

import java.net.Socket;

import java.io.DataInputStream;
import java.io.DataOutputStream;

import java.util.Random;

public class TCPClient {
    private long senderSum = 0;
    private int numSentMessages = 0;
    private long receiverSum = 0;
    private int numOfReceivedMessages = 0;

    private void connect(String hostName, int portNumber) {
        try {
            Socket socket = new Socket(hostName, portNumber);

            DataInputStream din = new DataInputStream(socket.getInputStream());
            DataOutputStream dout = new DataOutputStream(socket.getOutputStream());

            int numberOfMessages = din.readInt();
            int seed = din.readInt();
            
            System.out.println("Received config");
            System.out.println("number of messages = " + numberOfMessages);
            System.out.println("seed = " + seed);

            Random random = new Random(seed);

            Thread.sleep(10000);

            System.out.println("Starting to send messages to server...");

            for (int i = 0; i < numberOfMessages; i++) {
                int message = random.nextInt();

                dout.writeInt(message);
                dout.flush();

                senderSum += message;
                numSentMessages++;
            }

            System.out.println("Finished sending messages to server." + 
                                "\nTotal messages sent: " + numSentMessages + 
                                "\nSum of messages sent: " + senderSum);

            System.out.println("Starting to listen for messages from server...");
            
            for (int i = 0; i < numberOfMessages; i++) {
                int received = din.readInt();

                receiverSum += received;
                numOfReceivedMessages++;
            }
            
            System.out.println("Finished listening for messages from server." +
                                "\nTotal messages received: " + numOfReceivedMessages +
                                "\nSum of messages received: " + receiverSum);

            din.close();
            dout.close();
            socket.close();

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    public static void main(String[] args) {
        String hostName = args[0];
        int portNumber = Integer.parseInt(args[1]);

        TCPClient client = new TCPClient();
        
        client.connect(hostName, portNumber);
    }
}
