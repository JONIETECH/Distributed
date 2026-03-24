import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.net.ServerSocket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Minimal end-to-end smoke test for sequencer + multicast delivery.
 */
public class QuickSmokeTest {
    public static void main(String[] args) throws Exception {
        final int testRegistryPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            testRegistryPort = socket.getLocalPort();
        }
        Group alice = null;
        Group bob = null;

        try {
            Registry registry = LocateRegistry.createRegistry(testRegistryPort);
            SequencerImpl sequencer = new SequencerImpl();
            registry.rebind("Sequencer", sequencer);

            CountDownLatch bobReceived = new CountDownLatch(1);
            AtomicReference<String> bobMessage = new AtomicReference<>("");

            bob = new Group("SmokeGroup", "localhost", testRegistryPort, message -> {
                bobMessage.set(new String(message.getMessageData()));
                bobReceived.countDown();
            });

            alice = new Group("SmokeGroup", "localhost", testRegistryPort, message -> {
                // No-op callback for Alice in this smoke test.
            });

            alice.sendMessage("HELLO_SMOKE_TEST");
            boolean delivered = bobReceived.await(5, TimeUnit.SECONDS);

            if (!delivered) {
                throw new RuntimeException("Smoke test failed: Bob did not receive Alice's message.");
            }
            if (!"HELLO_SMOKE_TEST".equals(bobMessage.get())) {
                throw new RuntimeException("Smoke test failed: unexpected payload='" + bobMessage.get() + "'");
            }

            System.out.println("SMOKE TEST PASSED: Bob received Alice's multicast message.");
            System.exit(0);
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        } finally {
            try {
                if (alice != null) {
                    alice.leave();
                }
            } catch (Exception ignored) {
            }
            try {
                if (bob != null) {
                    bob.leave();
                }
            } catch (Exception ignored) {
            }
        }
    }
}



