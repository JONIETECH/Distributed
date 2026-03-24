import java.io.*;

/**
 * Represents a sequenced message with metadata.
 * Provides marshalling and unmarshalling functionality for multicast transmission.
 */
public class SequencedMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private long sequenceNumber;
    private String senderId;
    private String groupName;
    private long timestamp;
    private byte[] messageData;
    
    public SequencedMessage(long sequenceNumber, String senderId, String groupName, 
                           long timestamp, byte[] messageData) {
        this.sequenceNumber = sequenceNumber;
        this.senderId = senderId;
        this.groupName = groupName;
        this.timestamp = timestamp;
        this.messageData = messageData;
    }
    
    /**
     * Marshal this message to a byte array for transmission.
     */
    public byte[] marshal() throws IOException {
        ByteArrayOutputStream bstream = new ByteArrayOutputStream();
        DataOutputStream dstream = new DataOutputStream(bstream);
        
        dstream.writeLong(sequenceNumber);
        dstream.writeUTF(senderId);
        dstream.writeUTF(groupName);
        dstream.writeLong(timestamp);
        dstream.writeInt(messageData.length);
        dstream.write(messageData);
        dstream.flush();
        
        return bstream.toByteArray();
    }
    
    /**
     * Unmarshal a message from a byte array.
     */
    public static SequencedMessage unmarshal(byte[] data) throws IOException {
        ByteArrayInputStream bstream = new ByteArrayInputStream(data);
        DataInputStream dstream = new DataInputStream(bstream);
        
        long sequenceNumber = dstream.readLong();
        String senderId = dstream.readUTF();
        String groupName = dstream.readUTF();
        long timestamp = dstream.readLong();
        int dataLength = dstream.readInt();
        byte[] messageData = new byte[dataLength];
        dstream.readFully(messageData);
        
        return new SequencedMessage(sequenceNumber, senderId, groupName, timestamp, messageData);
    }
    
    // Getters
    public long getSequenceNumber() {
        return sequenceNumber;
    }
    
    public String getSenderId() {
        return senderId;
    }
    
    public String getGroupName() {
        return groupName;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public byte[] getMessageData() {
        return messageData;
    }
    
    @Override
    public String toString() {
        return String.format("Seq#%d From:%s Group:%s Time:%d DataLen:%d", 
                           sequenceNumber, senderId, groupName, timestamp, messageData.length);
    }
}

