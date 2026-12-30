package pl.levelon.os.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OrderDto(
        UUID id,
        String orderNumber,
        String currentStage,
        String stageStatus,
        String quoteStatus,
        String clientName,
        String city,
        String address,
        String structureType,
        BigDecimal quoteAmountNet,
        String scopeSummary,
        List<String> missingFields
) {
    public boolean isIncomplete() {
        return missingFields != null && !missingFields.isEmpty();
    }
}
