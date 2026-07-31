
package com.meshPay.mesh;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

// Simulates a payment physically hopping between offline devices before
// reaching a device with internet access (the "bridge") that finally
// uploads it to our backend. Devices here only ever handle opaque,
// already-encrypted bytes -- they never see plaintext payment data.
@Service
public class MeshSimulatorService {

    private static final Logger log = LoggerFactory.getLogger(MeshSimulatorService.class);

    private final Random random = new Random();

    // Returns the ordered list of devices the payment "passed through",
    // ending with the bridge device that will actually call our API.
    public List<MeshDevice> simulateRelayPath(UUID paymentId) {
        int hopCount = 2 + random.nextInt(4); // between 2 and 5 hops
        List<MeshDevice> path = new ArrayList<>();

        log.info("Payment {} entering mesh relay simulation ({} hops)", paymentId, hopCount);

        for (int i = 1; i <= hopCount; i++) {
            MeshDevice device = new MeshDevice("device-" + UUID.randomUUID().toString().substring(0, 8));
            path.add(device);

            boolean isBridge = (i == hopCount);
            log.info("  Hop {}/{}: relayed through {}{}",
                    i, hopCount, device.deviceId(), isBridge ? " (BRIDGE -- has internet access)" : "");

            simulateTransitDelay();
        }

        return path;
    }

    // A tiny simulated delay per hop -- represents the real-world time it'd
    // take for a device to physically come into range of the next one.
    // Kept very short here since this is a demo, not a real network simulation.
    private void simulateTransitDelay() {
        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}