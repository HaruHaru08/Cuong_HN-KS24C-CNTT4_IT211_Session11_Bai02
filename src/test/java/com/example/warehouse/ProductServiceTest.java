package com.example.warehouse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldAddValidQuantityToExistingProduct() {
        String productId = "P001";
        Product product = new Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int newStock = productService.updateStock(productId, 5);

        assertThat(newStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(productRepository).save(product);
    }

    @Test
    void shouldSubtractValidQuantityFromExistingProduct() {
        String productId = "P001";
        Product product = new Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int newStock = productService.updateStock(productId, -3);

        assertThat(newStock).isEqualTo(7);
        assertThat(product.getStockQuantity()).isEqualTo(7);
        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowExceptionWhenSubtractingMoreThanAvailableStock() {
        String productId = "P001";
        Product product = new Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock(productId, -15))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");

        assertThat(product.getStockQuantity()).isEqualTo(10);
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        String productId = "NONEXISTENT";
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock(productId, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(productId);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldCallSaveAfterSuccessfulUpdate() {
        String productId = "P001";
        Product product = new Product(productId, 20);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productService.updateStock(productId, 10);

        verify(productRepository).save(product);
        verify(productRepository, times(1)).save(product);
    }
}
