import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * RMI interface for the sequencer in a sequencer-based multicast protocol.
 * Provides methods for joining multicast groups, submitting messages for sequencing,
 * retrieving history, and heartbeat operations.
 */
public interface Sequencer extends Remote {
    
    /**
     * Called by a group member to join a multicast group.
     * Returns information needed for group communication including the multicast address and port.
     * 
     * @param groupName identifier for the multicast group
     * @return SequencerJoinInfo containing multicast address and port information
     * @throws RemoteException if remote communication fails
     * @throws SequencerException if the join operation fails
     */
    SequencerJoinInfo joinGroup(String groupName) throws RemoteException, SequencerException;
    
    /**
     * Called by a group member to leave a multicast group.
     * 
     * @param groupName identifier for the multicast group
     * @param memberId unique identifier for the group member
     * @throws RemoteException if remote communication fails
     * @throws SequencerException if the leave operation fails
     */
    void leaveGroup(String groupName, String memberId) throws RemoteException, SequencerException;
    
    /**
     * Called by a group member to submit a message for sequencing and multicast.
     * The sequencer assigns a sequence number and multicasts the message to all group members.
     * 
     * @param groupName identifier for the multicast group
     * @param memberId unique identifier for the sender
     * @param messageData the actual message content (marshalled as bytes)
     * @return the sequence number assigned to this message
     * @throws RemoteException if remote communication fails
     * @throws SequencerException if the operation fails
     */
    long multicast(String groupName, String memberId, byte[] messageData) throws RemoteException, SequencerException;
    
    /**
     * Called by a group member to retrieve historical messages.
     * Used for recovery when datagrams are lost.
     * 
     * @param groupName identifier for the multicast group
     * @param fromSequenceNumber retrieve messages starting from this sequence number
     * @return array of historical messages (each marshalled as bytes)
     * @throws RemoteException if remote communication fails
     * @throws SequencerException if the operation fails
     */
    byte[][] getHistory(String groupName, long fromSequenceNumber) throws RemoteException, SequencerException;
    
    /**
     * Called periodically for heartbeat/keepalive.
     * Also used to detect member availability.
     * 
     * @param groupName identifier for the multicast group
     * @param memberId unique identifier for the member
     * @throws RemoteException if remote communication fails
     */
    void heartbeat(String groupName, String memberId) throws RemoteException;
}

