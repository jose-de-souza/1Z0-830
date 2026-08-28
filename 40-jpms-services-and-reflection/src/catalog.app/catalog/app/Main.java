package catalog.app;

import catalog.api.CatalogSource;
import catalog.api.model.Product;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.ServiceLoader;

public final class Main {
    private Main() {
    }

    public static void main(String[] arguments) {
    CatalogSource source = ServiceLoader.load(CatalogSource.class)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("No catalog source"));
    Module applicationModule = Main.class.getModule();
    Module providerModule = source.getClass().getModule();
    Module modelModule = Product.class.getModule();

    System.out.println("Modules: provider=" + providerModule.getName()
        + " exported=" + providerModule.isExported(
            source.getClass().getPackageName(), applicationModule)
        + " modelOpen=" + modelModule.isOpen(
            Product.class.getPackageName(), applicationModule));
    System.out.println("Service: " + source.name() + " rows=" + source.rows().size());

    var mapper = new ReflectiveRowMapper<>(Product.class);
    var target = new DefaultCatalogRepository(source, mapper);
    var calls = new ArrayList<String>();
    CatalogRepository repository = TracingProxy.create(
        CatalogRepository.class, target, calls);

    System.out.println("Plan: " + mapper.describePlan());
    System.out.println("Products: " + repository.findAll());
    var derivedReader = new DerivedValueReader();
    System.out.println("Derived: " + repository.findAll().stream()
        .flatMap(product -> derivedReader.read(product).stream())
        .toList());
    System.out.println("Proxy: class=" + ProxyInspector.kind(repository)
        + " count=" + repository.count()
        + " found=" + repository.findBySku("KB-21").sku());
    try {
        repository.findBySku("MISSING");
    } catch (NoSuchElementException exception) {
        System.out.println("Failure: " + exception.getMessage());
    }
    System.out.println("Calls: " + calls);
    }
}