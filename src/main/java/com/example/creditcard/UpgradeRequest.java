package com.example.creditcard;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class UpgradeRequest {
    @NotBlank
    private String customerId;

    @NotBlank
    @Pattern(regexp = "GOLD|PLATINUM|TITANIUM", message = "tier must be GOLD|PLATINUM|TITANIUM")
    private String targetTier;

    public UpgradeRequest() {}
    public UpgradeRequest(String customerId, String targetTier) {
        this.customerId = customerId;
        this.targetTier = targetTier;
    }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getTargetTier() { return targetTier; }
    public void setTargetTier(String targetTier) { this.targetTier = targetTier; }
}
