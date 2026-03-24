import java.io.Serializable;

/**
 * Data transfer object containing information returned when a member joins a multicast group.
 * This information is needed by the Group class to set up multicast communication.
 */
public class SequencerJoinInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String multicastAddress;
    private int multicastPort;
    private String memberId;
    
    public SequencerJoinInfo(String multicastAddress, int multicastPort, String memberId) {
        this.multicastAddress = multicastAddress;
        this.multicastPort = multicastPort;
        this.memberId = memberId;
    }
    
    public String getMulticastAddress() {
        return multicastAddress;
    }
    
    public int getMulticastPort() {
        return multicastPort;
    }
    
    public String getMemberId() {
        return memberId;
    }
}

