package ecommerce;

import dev.education.springmini.GetMapping;
import dev.education.springmini.HttpResponse;
import dev.education.springmini.RequestMapping;
import dev.education.springmini.RestController;

@RestController
@RequestMapping("/api/categories")
public final class CategoryController {
    private final CatalogService catalog;

    public CategoryController(CatalogService catalog) { this.catalog = catalog; }

    @GetMapping("")
    public HttpResponse categories() { return HttpResponse.json(200, Json.categories(catalog.categories())); }
}