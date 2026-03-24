import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

/**
 * RMI implementation of the Sequencer interface.
 * Manages multicast groups and assigns sequence numbers to messages.
 * Follows the Amoeba protocol variant for total message ordering.
 */
public class SequencerImpl extends UnicastRemoteObject implements Sequencer {
    private static final long serialVersionUID = 1L;
    
    private final String multicastAddress;
    private final int multicastPort;
    private final MulticastSocket multicastSender;
    private Map<String, GroupSequencer> groups; // groupName -> GroupSequencer
    private final Object lock = new Object();
    
    // Heartbeat tracking
    private Map<String, Map<String, Long>> lastHeartbeats; // groupName -> (memberId -> timestamp)
    private static final long HEARTBEAT_TIMEOUT = 30000; // 30 seconds
    private HeartbeatMonitor heartbeatMonitor;
    
    /**
     * Constructor initializes the sequencer with a dynamic multicast address.
     * Format: 234.day.month.rand where rand is random 1-254.
     */
    public SequencerImpl() throws RemoteException {
        this(generateRandomMulticastAddress());
    }

    /**
     * Constructor initializes the sequencer with a caller-provided multicast address.
     */
    public SequencerImpl(String multicastAddress) throws RemoteException {
        super();

        validateMulticastAddress(multicastAddress);
        this.multicastAddress = multicastAddress;
        this.multicastPort = 12345;  // Fixed port for all groups
        try {
            this.multicastSender = new MulticastSocket();
            this.multicastSender.setTimeToLive(1);
        } catch (IOException e) {
            throw new RemoteException("Failed to initialize multicast sender", e);
        }
        
        this.groups = new HashMap<>();
        this.lastHeartbeats = new HashMap<>();
        
        // Start heartbeat monitor thread
        this.heartbeatMonitor = new HeartbeatMonitor();
        Thread hbThread = new Thread(heartbeatMonitor);
        hbThread.setDaemon(true);
        hbThread.start();
        
        System.out.println("Sequencer initialized with multicast address: " + multicastAddress);
    }

    private static String generateRandomMulticastAddress() {
        Calendar cal = Calendar.getInstance();
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH) + 1;
        int rand = 1 + new Random().nextInt(254);
        return String.format("234.%d.%d.%d", day, month, rand);
    }

    private static void validateMulticastAddress(String multicastAddress) throws RemoteException {
        try {
            InetAddress addr = InetAddress.getByName(multicastAddress);
            if (!addr.isMulticastAddress()) {
                throw new RemoteException("Provided address is not multicast: " + multicastAddress);
            }
        } catch (IOException e) {
            throw new RemoteException("Invalid multicast address: " + multicastAddress, e);
        }
    }
    
    @Override
    public SequencerJoinInfo joinGroup(String groupName) throws RemoteException, SequencerException {
        synchronized (lock) {
            // Create group if it doesn't exist
            if (!groups.containsKey(groupName)) {
                groups.put(groupName, new GroupSequencer(groupName));
                lastHeartbeats.put(groupName, new HashMap<>());
                System.out.println("Created new group: " + groupName);
            }
            
            // Generate unique member ID
            String memberId = UUID.randomUUID().toString();
            
            // Record heartbeat timestamp
            lastHeartbeats.get(groupName).put(memberId, System.currentTimeMillis());
            
            System.out.println("Member " + memberId + " joined group " + groupName);
            return new SequencerJoinInfo(multicastAddress, multicastPort, memberId);
        }
    }
    
    @Override
    public void leaveGroup(String groupName, String memberId) throws RemoteException, SequencerException {
        synchronized (lock) {
            if (groups.containsKey(groupName)) {
                lastHeartbeats.get(groupName).remove(memberId);
                System.out.println("Member " + memberId + " left group " + groupName);
                
                // If group is empty, remove it
                if (lastHeartbeats.get(groupName).isEmpty()) {
                    groups.remove(groupName);
                    lastHeartbeats.remove(groupName);
                    System.out.println("Group " + groupName + " is now empty and has been removed");
                }
            }
        }
    }
    
    @Override
    public long multicast(String groupName, String memberId, byte[] messageData) 
            throws RemoteException, SequencerException {
        synchronized (lock) {
            GroupSequencer group = groups.get(groupName);
            if (group == null) {
                throw new SequencerException("Group not found: " + groupName);
            }
            
            // Create sequenced message
            SequencedMessage message = new SequencedMessage(
                0,  // Will be assigned by history
                memberId,
                groupName,
                System.currentTimeMillis(),
                messageData
            );
            
            // Add to history and get sequence number
            long seqNum = group.history.addMessage(message);

            // Retrieve the fully sequenced message from history and multicast it.
            SequencedMessage sequenced = group.history.getMessage(seqNum);
            if (sequenced == null) {
                throw new SequencerException("Failed to retrieve sequenced message for seq# " + seqNum);
            }

            try {
                byte[] payload = sequenced.marshal();
                multicastPayload(payload);
            } catch (IOException e) {
                throw new SequencerException("Failed to multicast sequenced message", e);
            }
            
            System.out.println("Message assigned seq# " + seqNum + " in group " + groupName);
            return seqNum;
        }
    }

    private void multicastPayload(byte[] payload) throws IOException {
        InetAddress targetGroup = InetAddress.getByName(multicastAddress);
        DatagramPacket packet = new DatagramPacket(payload, payload.length, targetGroup, multicastPort);
        multicastSender.send(packet);
    }
    
    @Override
    public byte[][] getHistory(String groupName, long fromSequenceNumber) 
            throws RemoteException, SequencerException {
        synchronized (lock) {
            GroupSequencer group = groups.get(groupName);
            if (group == null) {
                throw new SequencerException("Group not found: " + groupName);
            }
            
            List<SequencedMessage> messages = group.history.getMessagesFrom(fromSequenceNumber);
            byte[][] result = new byte[messages.size()][];
            
            for (int i = 0; i < messages.size(); i++) {
                try {
                    result[i] = messages.get(i).marshal();
                } catch (Exception e) {
                    throw new SequencerException("Failed to marshal history message", e);
                }
            }
            
            return result;
        }
    }
    
    @Override
    public void heartbeat(String groupName, String memberId) throws RemoteException {
        synchronized (lock) {
            if (lastHeartbeats.containsKey(groupName)) {
                lastHeartbeats.get(groupName).put(memberId, System.currentTimeMillis());
            }
        }
    }
    
    /**
     * Inner class representing a single multicast group's sequencer state.
     */
    private static class GroupSequencer {
        String groupName;
        History history;
        
        GroupSequencer(String groupName) {
            this.groupName = groupName;
            this.history = new History();
        }
    }
    
    /**
     * Inner class that monitors heartbeats and removes inactive members.
     */
    private class HeartbeatMonitor implements Runnable {
        @Override
        public void run() {
            while (true) {
                try {
                    Thread.sleep(5000);  // Check every 5 seconds
                    
                    synchronized (lock) {
                        long currentTime = System.currentTimeMillis();
                        
                        for (String groupName : new ArrayList<>(lastHeartbeats.keySet())) {
                            Map<String, Long> members = lastHeartbeats.get(groupName);
                            
                            for (String memberId : new ArrayList<>(members.keySet())) {
                                long lastHB = members.get(memberId);
                                if (currentTime - lastHB > HEARTBEAT_TIMEOUT) {
                                    System.out.println("Member " + memberId + " in group " + 
                                                     groupName + " timed out");
                                    members.remove(memberId);
                                }
                            }
                            
                            // Remove empty groups
                            if (members.isEmpty()) {
                                groups.remove(groupName);
                                lastHeartbeats.remove(groupName);
                            }
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
    
    // Utility method for testing
    public void printStatus() {
        synchronized (lock) {
            System.out.println("\n=== Sequencer Status ===");
            System.out.println("Multicast Address: " + multicastAddress);
            System.out.println("Groups: " + groups.size());
            for (String groupName : groups.keySet()) {
                GroupSequencer group = groups.get(groupName);
                System.out.println("  Group: " + groupName + " - " + group.history);
            }
        }
    }
}

