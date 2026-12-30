package pl.levelon.os.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.levelon.os.model.CreateOrderFromCalculatorRequest;
import pl.levelon.os.model.OrderDto;
import pl.levelon.os.repository.OrderRepository;

import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public List<OrderDto> listOrders() {
        return repository.findAll();
    }

    @Transactional
    public OrderDto createFromCalculator(CreateOrderFromCalculatorRequest req) {
        String suffix = String.format("%04d", ThreadLocalRandom.current().nextInt(0, 10000));
        String orderNumber = "LVL-" + Year.now().getValue() + "-" + suffix;

        String clientName = (req.clientName() == null || req.clientName().isBlank())
                ? "Klient (do uzupełnienia)"
                : req.clientName().trim();
        String city = req.city() == null ? "" : req.city().trim();
        String address = req.address() == null ? "" : req.address().trim();

        return repository.insertDraftOrder(
                orderNumber,
                req.userId(),
                clientName,
                city,
                address,
                req.structureType(),
                req.quoteAmountNet(),
                req.scopeSummary()
        );
    }

    @Transactional
    public void deleteOrder(UUID orderId) {
        OrderDto existing = repository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono zamówienia"));

        String stage = existing.currentStage();
        if (!"wycena".equals(stage) && !"oczekuje_na_akceptacje".equals(stage)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Zamówienie można usunąć tylko na etapie wycena lub oczekuje_na_akceptacje"
            );
        }

        int deleted = repository.deleteIfDraftStage(orderId);
        if (deleted == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nie udało się usunąć zamówienia");
        }
    }
}
