package pl.levelon.os.model;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateOrderFromCalculatorRequest(
        UUID userId,
        String clientName,
        String city,
        String address,
        String structureType,
        BigDecimal quoteAmountNet,
        String scopeSummary
) {}
