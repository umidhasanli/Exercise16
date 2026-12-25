package pl.edu.vistula.firstrestapispring.product.support;

import pl.edu.vistula.firstrestapispring.product.support.exception.ProductNotFoundException;

import java.util.function.Supplier;

public final class ProductExceptionSupplier {
    private ProductExceptionSupplier() {
    }

    public static Supplier<ProductNotFoundException> productNotFound(Long id) {
        return () -> new ProductNotFoundException(id);
    }
}
