import java.util.*;

/**
 * Manages the history of sequenced messages in the sequencer.
 * Automatically removes obsolete entries when size exceeds the threshold.
 * Thread-safe implementation for concurrent access.
 */
public class History {
    private static final int THRESHOLD = 1024;
    private static final int PURGE_COUNT = 256;  // Remove this many old entries when threshold exceeded
    
    private TreeMap<Long, SequencedMessage> messages; // Sequence number -> Message
    private long nextSequenceNumber = 1;
    private final Object lock = new Object();
    
    public History() {
        this.messages = new TreeMap<>();
    }
    
    /**
     * Add a message to the history.
     * Returns the sequence number assigned.
     */
    public long addMessage(SequencedMessage message) {
        synchronized (lock) {
            long seqNum = nextSequenceNumber++;
            SequencedMessage seqMessage = new SequencedMessage(
                seqNum,
                message.getSenderId(),
                message.getGroupName(),
                System.currentTimeMillis(),
                message.getMessageData()
            );
            messages.put(seqNum, seqMessage);
            
            // Check if we need to purge old entries
            if (messages.size() > THRESHOLD) {
                purgeOldEntries();
            }
            
            return seqNum;
        }
    }
    
    /**
     * Get a message by sequence number.
     */
    public SequencedMessage getMessage(long sequenceNumber) {
        synchronized (lock) {
            return messages.get(sequenceNumber);
        }
    }
    
    /**
     * Get all messages from a starting sequence number onwards.
     */
    public List<SequencedMessage> getMessagesFrom(long fromSequenceNumber) {
        synchronized (lock) {
            List<SequencedMessage> result = new ArrayList<>();
            SortedMap<Long, SequencedMessage> subset = messages.tailMap(fromSequenceNumber);
            result.addAll(subset.values());
            return result;
        }
    }
    
    /**
     * Get the lowest sequence number currently in history.
     */
    public long getLowestSequenceNumber() {
        synchronized (lock) {
            if (messages.isEmpty()) {
                return 0;
            }
            return messages.firstKey();
        }
    }
    
    /**
     * Get the highest sequence number currently in history.
     */
    public long getHighestSequenceNumber() {
        synchronized (lock) {
            if (messages.isEmpty()) {
                return 0;
            }
            return messages.lastKey();
        }
    }
    
    /**
     * Get the number of messages in history.
     */
    public int getSize() {
        synchronized (lock) {
            return messages.size();
        }
    }
    
    /**
     * Remove old entries when history grows beyond threshold.
     * Called internally when size > THRESHOLD.
     */
    private void purgeOldEntries() {
        int toRemove = PURGE_COUNT;
        Iterator<Long> iter = messages.keySet().iterator();
        
        while (iter.hasNext() && toRemove > 0) {
            iter.next();
            iter.remove();
            toRemove--;
        }
    }
    
    /**
     * Clear all history (usually for testing or group dissolution).
     */
    public void clear() {
        synchronized (lock) {
            messages.clear();
            nextSequenceNumber = 1;
        }
    }
    
    @Override
    public String toString() {
        synchronized (lock) {
            return String.format("History[size=%d, lowestSeq=%d, highestSeq=%d, nextSeq=%d]",
                               messages.size(),
                               messages.isEmpty() ? 0 : messages.firstKey(),
                               messages.isEmpty() ? 0 : messages.lastKey(),
                               nextSequenceNumber);
        }
    }
}

