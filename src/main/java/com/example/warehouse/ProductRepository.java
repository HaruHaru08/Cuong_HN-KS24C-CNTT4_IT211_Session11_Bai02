package com.example.warehouse;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(String id);
    Product save(Product product);
}
