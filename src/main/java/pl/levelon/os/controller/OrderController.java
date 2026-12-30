package pl.levelon.os.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.levelon.os.model.CreateOrderFromCalculatorRequest;
import pl.levelon.os.model.OrderDto;
import pl.levelon.os.service.OrderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrderDto> list() {
        return service.listOrders();
    }

    @PostMapping("/from-calculator")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto createFromCalculator(@RequestBody CreateOrderFromCalculatorRequest req) {
        return service.createFromCalculator(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.deleteOrder(id);
    }
}
