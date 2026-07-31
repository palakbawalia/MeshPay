
package com.meshPay.controller;

import com.meshPay.mesh.MeshDevice;
import com.meshPay.mesh.MeshSimulatorService;
import com.meshPay.model.Payment;
import com.meshPay.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/mesh")
public class MeshController {

    private final MeshSimulatorService meshSimulatorService;
    private final PaymentService paymentService;

    public MeshController(MeshSimulatorService meshSimulatorService, PaymentService paymentService) {
        this.meshSimulatorService = meshSimulatorService;
        this.paymentService = paymentService;
    }

    // Simulates the FULL journey: a payment is "created" on a sender's device
    // (assigned an id + timestamp right here, right now), relayed across a
    // random mesh path, and finally uploaded by the last ("bridge") device.
    @PostMapping("/simulate-payment")
    public Map<String, Object> simulatePayment(@RequestParam UUID senderAccountId,
                                               @RequestParam UUID receiverAccountId,
                                               @RequestParam BigDecimal amount) throws Exception {

        UUID paymentId = UUID.randomUUID();
        Instant createdAt = Instant.now(); // simulates the moment the sender's device created it

        List<MeshDevice> relayPath = meshSimulatorService.simulateRelayPath(paymentId);

        // the last device in the path is the "bridge" -- it's the one that
        // actually has internet access and uploads to our backend
        Payment result = paymentService.submitPayment(paymentId, senderAccountId, receiverAccountId, amount, createdAt);

        return Map.of(
                "relayPath", relayPath.stream().map(MeshDevice::deviceId).toList(),
                "hopCount", relayPath.size(),
                "uploadedBy", relayPath.get(relayPath.size() - 1).deviceId(),
                "payment", result
        );
    }
}