# Client-Server-Messaging-Application

A Java TCP application that relays integer messages between two clients. The server waits for two connections, gives each client a different random-number seed, and forwards each client's messages to the other client.

## How It Works

1. `TCPServer` opens a listening socket and waits for two client connections.
2. The server creates two seeds from the supplied server seed using `Random`.
3. It sends each client the message count and its own seed.
4. After receiving its configuration, a client waits 10 seconds and then generates and sends the configured number of random integers.
5. The server interleaves receiving messages from the clients:
   - A message from client A is sent to client B.
   - A message from client B is sent to client A.
6. Each client reports the number and sum of its sent and received messages. The server also reports totals for both clients.

## Requirements

- Java Development Kit (JDK)
- A local network or loopback interface that allows TCP connections
- Both clients must be able to reach the server

## Compile

The source files declare the `cs250.hw3` package:

```sh
javac -d . TCPServer.java TCPClient.java
```

## Run

Start the server first:

```sh
java cs250.hw3.TCPServer <port> <seed> <number-of-messages>
```

Arguments:

- `port`: TCP port for the server. It must be greater than `1024` and at most `65535`.
- `seed`: Integer used to generate the clients' seeds.
- `number-of-messages`: Number of integer messages each client sends and receives.

Example:

```sh
java cs250.hw3.TCPServer 5001 12345 20
```

The server prints its IP address and waits for two clients. In two additional terminals, start the clients:

```sh
java cs250.hw3.TCPClient <host> <port>
java cs250.hw3.TCPClient <host> <port>
```

For clients on the same machine:

```sh
java cs250.hw3.TCPClient localhost 5001
java cs250.hw3.TCPClient localhost 5001
```

Use the server machine's hostname or IP address instead of `localhost` when running clients remotely.

## Protocol

The server sends a two-value configuration to each client using Java data streams:

1. `numberOfMessages` as an integer
2. A unique seed as an integer

Each client uses `Random(seed)` to generate exactly `numberOfMessages` 32-bit integers, then sends them as integers using `DataOutputStream.writeInt`. The server reads and forwards one complete integer at a time with `DataInputStream.readInt` and `DataOutputStream.writeInt`.

## Console Output

The clients print:

- The received message count and seed
- The number and sum of messages sent
- The number and sum of messages received

The server prints:

- Its IP address and listening port
- Connection status
- The two assigned seeds
- The number and sum received from each client

## Important Notes

- The server accepts exactly two clients.
- The client deliberately sleeps for 10 seconds after receiving its configuration.
- Both clients must remain running until all messages have been exchanged.
- The server must run before either client attempts to connect.
- The port must not be in use by another process.
- The application currently uses blocking sockets and does not implement TLS or authentication.