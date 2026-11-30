package ecommerce;

import dev.education.springmini.Autowired;
import dev.education.springmini.DeleteMapping;
import dev.education.springmini.GetMapping;
import dev.education.springmini.HttpResponse;
import dev.education.springmini.PatchMapping;
import dev.education.springmini.PathVariable;
import dev.education.springmini.PostMapping;
import dev.education.springmini.PutMapping;
import dev.education.springmini.RequestMapping;
import dev.education.springmini.RequestParam;
import dev.education.springmini.ResponseStatus;
import dev.education.springmini.RestController;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
public final class CatalogController {
    private final CatalogService catalog;

    @Autowired
    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("")
    public HttpResponse products(@RequestParam(value = "q", required = false) String query) {
        return HttpResponse.json(200, Json.products(catalog.products(query)));
    }

    @GetMapping("/{id}")
    public HttpResponse product(@PathVariable("id") long id) {
        return HttpResponse.json(200, Json.product(catalog.product(id)));
    }

    @PostMapping("")
    @ResponseStatus(201)
    public HttpResponse create(@RequestParam("sku") String sku, @RequestParam("name") String name,
            @RequestParam("description") String description, @RequestParam("categoryId") long categoryId,
            @RequestParam("price") BigDecimal price, @RequestParam("stock") int stock) {
        return HttpResponse.json(200, Json.product(catalog.create(sku, name, description, categoryId, price, stock)));
    }

    @PutMapping("/{id}/stock")
    public HttpResponse stock(@PathVariable("id") long id, @RequestParam("adjustment") int adjustment) {
        return HttpResponse.json(200, Json.product(catalog.adjustStock(id, adjustment)));
    }

    @PatchMapping("/{id}/price")
    public HttpResponse price(@PathVariable("id") long id, @RequestParam("price") BigDecimal price) {
        return HttpResponse.json(200, Json.product(catalog.changePrice(id, price)));
    }

    @DeleteMapping("/{id}")
    public HttpResponse deactivate(@PathVariable("id") long id) {
        catalog.deactivate(id);
        return HttpResponse.noContent();
    }
}