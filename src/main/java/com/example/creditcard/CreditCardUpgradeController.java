package com.example.creditcard;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/credit-cards")
@Validated
public class CreditCardUpgradeController {

    private final MainframeClient client;

    public CreditCardUpgradeController(MainframeClient client) {
        this.client = client;
    }

    @PostMapping("/{cardId}/upgrade")
    public ResponseEntity<UpgradeResponse> upgrade(@PathVariable String cardId,
                                                   @Valid @RequestBody UpgradeRequest request) {
        boolean ok = client.requestUpgrade(cardId, request.getCustomerId(), request.getTargetTier());
        if (ok) {
            return ResponseEntity.ok(new UpgradeResponse("SUCCESS", "Upgrade request accepted"));
        } else {
            return ResponseEntity.status(502).body(new UpgradeResponse("FAILED", "Mainframe rejected the request"));
        }
    }
}
