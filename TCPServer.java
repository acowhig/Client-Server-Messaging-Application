package cs250.hw3;

import java.net.ServerSocket;
import java.net.Socket;

import java.io.DataInputStream;
import java.io.DataOutputStream;

import java.util.Random;

public class TCPServer {
    public void createServer(int portNumber, int seed, int numberOfMessages) {

        if (portNumber <= 1024 || portNumber > 65535) {
                throw new IllegalArgumentException("Port number is out of bounds");
            }
        
        try {
            ServerSocket serverSocket = new ServerSocket(portNumber);

            System.out.println("IP Address: " + java.net.InetAddress.getLocalHost());
            System.out.println("Port Number " + portNumber);
            System.out.println("waiting for client...");

            Socket clientA = serverSocket.accept();
            Socket clientB = serverSocket.accept();

            System.out.println("Clients Connected!");
            System.out.println("Sending config to clients...");

            Random random = new Random(seed);

            int seed1 = random.nextInt();
            int seed2 = random.nextInt();

            System.out.println(clientA.getInetAddress().getHostName() + " " + seed1);
            System.out.println(clientB.getInetAddress().getHostName() + " " + seed2);

            DataOutputStream dout1 = new DataOutputStream(clientA.getOutputStream());
            dout1.writeInt(numberOfMessages);
            dout1.writeInt(seed1);
            dout1.flush();

            DataOutputStream dout2 = new DataOutputStream(clientB.getOutputStream());
            dout2.writeInt(numberOfMessages);
            dout2.writeInt(seed2);
            dout2.flush();

            System.out.println("Finished sending config to clients.");
            System.out.println("Starting to listen for client messages...");

            DataInputStream din1 = new DataInputStream(clientA.getInputStream());
            DataInputStream din2 = new DataInputStream(clientB.getInputStream());

            long clientAMessages = 0;
            long clientASum = 0;

            long clientBMessages = 0;
            long clientBSum = 0;

            for (int i = 0; i < numberOfMessages; i++) {
                int messageFromA = din1.readInt();

                clientASum += messageFromA;
                clientAMessages++;

                dout2.writeInt(messageFromA);
                dout2.flush();

                int messageFromB = din2.readInt();

                clientBSum += messageFromB;
                clientBMessages++;

                dout1.writeInt(messageFromB);
                dout1.flush();
            }

            System.out.println("Finished listening for client messages.");
            System.out.println(clientA.getInetAddress().getHostName() + 
                                "\n\tMessages received: " + clientAMessages + 
                                "\n\tSum received: " + clientASum);
            System.out.println(clientB.getInetAddress().getHostName() + 
                                "\n\tMessages received: " + clientBMessages + 
                                "\n\tSum received: " + clientBSum);

            din1.close();
            din2.close();

            dout1.close();
            dout2.close();
            
            clientA.close();
            clientB.close();

            serverSocket.close();

        } catch (Exception e) {
            System.err.println(e.getMessage());
        } 
    }
    public static void main(String[] args) {
        int portNumber = Integer.parseInt(args[0]);
        int seed = Integer.parseInt(args[1]);
        int numberOfMessages = Integer.parseInt(args[2]);

        TCPServer server = new TCPServer();
        server.createServer(portNumber, seed, numberOfMessages);
    }
}
