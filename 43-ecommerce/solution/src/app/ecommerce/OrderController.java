package ecommerce;

import dev.education.springmini.GetMapping;
import dev.education.springmini.HttpResponse;
import dev.education.springmini.PathVariable;
import dev.education.springmini.PostMapping;
import dev.education.springmini.RequestMapping;
import dev.education.springmini.RequestParam;
import dev.education.springmini.ResponseStatus;
import dev.education.springmini.RestController;

@RestController
@RequestMapping("/api/orders")
public final class OrderController {
    private final CheckoutOperations checkout;

    public OrderController(CheckoutOperations checkout) {
        this.checkout = checkout;
    }

    @GetMapping("")
    public HttpResponse orders() {
        return HttpResponse.json(200, Json.orders(checkout.orders()));
    }

    @PostMapping("/{id}/cancel")
    public HttpResponse cancel(@PathVariable("id") long id) {
        return HttpResponse.json(200, Json.order(checkout.cancel(id)));
    }

    @PostMapping("")
    @ResponseStatus(201)
    public HttpResponse checkout(@RequestParam("customerId") long customerId,
            @RequestParam("productId") long productId, @RequestParam("quantity") int quantity,
            @RequestParam("shippingMethod") String shippingMethod) {
        return HttpResponse.json(200, Json.order(checkout.checkout(customerId, productId, quantity, shippingMethod)));
    }
}