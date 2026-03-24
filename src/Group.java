import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;

/**
 * Manages group communication for multicast message delivery.
 * Handles both sending messages to the sequencer and receiving multicast messages.
 * Provides recovery from message loss through history queries.
 */
@SuppressWarnings("deprecation")
public class Group {
    private String groupName;
    private String memberId;
    private Sequencer sequencer;
    private MulticastSocket multicastSocket;
    private String multicastAddress;
    private int multicastPort;
    private ReceiverThread receiverThread;
    private HeartbeatThread heartbeatThread;
    
    // Message ordering
    private long lastReceivedSequence = 0;
    private List<SequencedMessage> messageBuffer = Collections.synchronizedList(new ArrayList<>());
    private Set<Long> recoveredSequences = Collections.synchronizedSet(new HashSet<>());
    
    // Callbacks
    private MessageCallback messageCallback;
    
    // Recovery parameters
    private static final long RECOVERY_DELAY = 1000;  // ms
    private static final int MAX_RECOVERY_ATTEMPTS = 3;
    
    /**
     * Interface for callback when a new message is received.
     */
    public interface MessageCallback {
        void onMessageReceived(SequencedMessage message);
    }
    
    /**
     * Constructor initializes the group with a sequencer reference.
     * @param groupName name of the multicast group
     * @param sequencerHost host where sequencer RMI registry is running
     * @param sequencerPort port where sequencer RMI registry is listening
     * @param messageCallback callback for received messages
     */
    public Group(String groupName, String sequencerHost, int sequencerPort, 
                 MessageCallback messageCallback) throws Exception {
        this.groupName = groupName;
        this.messageCallback = messageCallback;
        
        // Look up sequencer via RMI registry
        Registry registry = LocateRegistry.getRegistry(sequencerHost, sequencerPort);
        this.sequencer = (Sequencer) registry.lookup("Sequencer");
        
        // Join the group through sequencer
        SequencerJoinInfo joinInfo = sequencer.joinGroup(groupName);
        this.memberId = joinInfo.getMemberId();
        this.multicastAddress = joinInfo.getMulticastAddress();
        this.multicastPort = joinInfo.getMulticastPort();
        
        System.out.println("Group member " + memberId + " joined group " + groupName);
        System.out.println("  Multicast: " + multicastAddress + ":" + multicastPort);
        
        // Initialize multicast socket
        initializeMulticastSocket();
        
        // Start receiver thread
        receiverThread = new ReceiverThread();
        Thread receiverT = new Thread(receiverThread);
        receiverT.setDaemon(true);
        receiverT.setName("Group-Receiver-" + groupName);
        receiverT.start();
        
        // Start heartbeat thread
        heartbeatThread = new HeartbeatThread();
        Thread heartbeatT = new Thread(heartbeatThread);
        heartbeatT.setDaemon(true);
        heartbeatT.setName("Group-Heartbeat-" + groupName);
        heartbeatT.start();
    }
    
    /**
     * Initialize the multicast socket for receiving messages.
     */
    private void initializeMulticastSocket() throws IOException {
        multicastSocket = new MulticastSocket(multicastPort);
        multicastSocket.setTimeToLive(1);  // Don't send beyond local router
        
        InetAddress group = InetAddress.getByName(multicastAddress);
        multicastSocket.joinGroup(group);
    }
    
    /**
     * Send a message to the group (via sequencer).
     */
    public long sendMessage(String messageText) throws RemoteException, SequencerException {
        // Marshal message data
        byte[] data = messageText.getBytes();
        
        // Send to sequencer
        long seqNum = sequencer.multicast(groupName, memberId, data);
        
        System.out.println("[" + memberId.substring(0, 8) + "] Sent message, assigned seq# " + seqNum);
        return seqNum;
    }
    
    /**
     * Leave the group.
     */
    public void leave() throws RemoteException, SequencerException {
        if (receiverThread != null) {
            receiverThread.stop();
        }
        if (heartbeatThread != null) {
            heartbeatThread.stop();
        }
        if (multicastSocket != null) {
            try {
                multicastSocket.leaveGroup(InetAddress.getByName(multicastAddress));
                multicastSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        sequencer.leaveGroup(groupName, memberId);
        System.out.println("Left group " + groupName);
    }
    
    /**
     * Inner class for receiving multicast messages.
     */
    private class ReceiverThread implements Runnable {
        private volatile boolean running = true;
        
        @Override
        public void run() {
            byte[] buffer = new byte[65536];  // Max UDP packet size
            
            while (running) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    multicastSocket.receive(packet);
                    
                    // Unmarshal message
                    byte[] data = new byte[packet.getLength()];
                    System.arraycopy(packet.getData(), 0, data, 0, packet.getLength());
                    
                    SequencedMessage message = SequencedMessage.unmarshal(data);

                    if (!groupName.equals(message.getGroupName())) {
                        continue;
                    }
                    
                    // Check for gaps in sequence numbers (message loss)
                    if (message.getSequenceNumber() > lastReceivedSequence + 1) {
                        long gap = message.getSequenceNumber() - lastReceivedSequence - 1;
                        System.out.println("[" + memberId.substring(0, 8) + "] Gap detected: " + 
                                         gap + " missing messages");
                        
                        // Attempt recovery
                        attemptRecovery(lastReceivedSequence + 1, message.getSequenceNumber() - 1);
                    }
                    
                    // Add to buffer
                    messageBuffer.add(message);
                    lastReceivedSequence = message.getSequenceNumber();
                    
                    // Deliver message
                    if (messageCallback != null) {
                        messageCallback.onMessageReceived(message);
                    }
                    
                } catch (Exception e) {
                    if (running) {
                        e.printStackTrace();
                    }
                }
            }
        }
        
        public void stop() {
            running = false;
        }
    }
    
    /**
     * Attempt to recover missing messages from sequencer history.
     */
    private void attemptRecovery(long fromSeq, long toSeq) {
        new Thread(() -> {
            for (int attempt = 0; attempt < MAX_RECOVERY_ATTEMPTS; attempt++) {
                try {
                    Thread.sleep(RECOVERY_DELAY * (attempt + 1));  // Exponential backoff
                    
                    System.out.println("[" + memberId.substring(0, 8) + "] Recovery attempt " + 
                                     (attempt + 1) + " for sequences " + fromSeq + "-" + toSeq);
                    
                    byte[][] historyData = sequencer.getHistory(groupName, fromSeq);
                    
                    for (byte[] msgData : historyData) {
                        SequencedMessage msg = SequencedMessage.unmarshal(msgData);

                        if (!groupName.equals(msg.getGroupName())) {
                            continue;
                        }
                        
                        if (!recoveredSequences.contains(msg.getSequenceNumber())) {
                            recoveredSequences.add(msg.getSequenceNumber());
                            messageBuffer.add(msg);
                            
                            if (messageCallback != null) {
                                messageCallback.onMessageReceived(msg);
                            }
                            
                            System.out.println("[" + memberId.substring(0, 8) + "] Recovered seq# " + 
                                             msg.getSequenceNumber());
                        }
                    }
                    
                    break;  // Success
                } catch (Exception e) {
                    if (attempt < MAX_RECOVERY_ATTEMPTS - 1) {
                        System.out.println("[" + memberId.substring(0, 8) + "] Recovery attempt failed: " + 
                                         e.getMessage());
                    }
                }
            }
        }).start();
    }
    
    /**
     * Inner class for sending heartbeat messages.
     */
    private class HeartbeatThread implements Runnable {
        private volatile boolean running = true;
        private static final long HEARTBEAT_INTERVAL = 10000;  // Every 10 seconds
        
        @Override
        public void run() {
            while (running) {
                try {
                    Thread.sleep(HEARTBEAT_INTERVAL);
                    sequencer.heartbeat(groupName, memberId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (RemoteException e) {
                    if (running) {
                        System.err.println("Heartbeat failed: " + e.getMessage());
                    }
                }
            }
        }
        
        public void stop() {
            running = false;
        }
    }
    
    public String getMemberId() {
        return memberId;
    }
    
    public long getLastReceivedSequence() {
        return lastReceivedSequence;
    }
    
    public int getBufferSize() {
        return messageBuffer.size();
    }
}


