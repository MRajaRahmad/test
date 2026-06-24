package com.polinema.productcatalog.config;

import com.polinema.productcatalog.model.entity.Category;
import com.polinema.productcatalog.model.entity.Product;
import com.polinema.productcatalog.model.entity.ProductStatus;
import com.polinema.productcatalog.repository.CategoryRepository;
import com.polinema.productcatalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            log.info("Seeding initial categories and products...");

            Category elektronik = Category.builder()
                    .name("Elektronik")
                    .description("Barang-barang elektronik")
                    .imageUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e")
                    .active(true)
                    .build();

            Category fashion = Category.builder()
                    .name("Fashion")
                    .description("Pakaian dan aksesoris")
                    .imageUrl("https://images.unsplash.com/photo-1483985988355-763728e1935b")
                    .active(true)
                    .build();

            Category kuliner = Category.builder()
                    .name("Kuliner")
                    .description("Makanan dan minuman")
                    .imageUrl("https://images.unsplash.com/photo-1504674900247-0877df9cc836")
                    .active(true)
                    .build();

            categoryRepository.saveAll(List.of(elektronik, fashion, kuliner));

            Product asus = Product.builder()
                    .name("ASUS VivoBook")
                    .sku("ASUS-VB15")
                    .description("Laptop ASUS VivoBook dengan performa tinggi")
                    .price(new BigDecimal("8000000.00"))
                    .stock(25)
                    .imageUrl("https://images.unsplash.com/photo-1588872657578-7efd1f1555ed")
                    .status(ProductStatus.ACTIVE)
                    .category(elektronik)
                    .build();

            Product iphone = Product.builder()
                    .name("iPhone 15 Pro")
                    .sku("IPH-15P")
                    .description("Apple iPhone 15 Pro terbaru")
                    .price(new BigDecimal("20000000.00"))
                    .stock(10)
                    .imageUrl("https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5")
                    .status(ProductStatus.ACTIVE)
                    .category(elektronik)
                    .build();

            Product samsung = Product.builder()
                    .name("Samsung Galaxy S24")
                    .sku("SAM-S24")
                    .description("Samsung Galaxy S24 Flagship")
                    .price(new BigDecimal("15000000.00"))
                    .stock(15)
                    .imageUrl("https://images.unsplash.com/photo-1610945265064-0e34e5519bbf")
                    .status(ProductStatus.ACTIVE)
                    .category(elektronik)
                    .build();

            Product kaos = Product.builder()
                    .name("Kaos Cotton")
                    .sku("KOS-COT")
                    .description("Kaos cotton combed nyaman dipakai")
                    .price(new BigDecimal("75000.00"))
                    .stock(100)
                    .imageUrl("https://images.unsplash.com/photo-1521572267360-ee0c2909d518")
                    .status(ProductStatus.ACTIVE)
                    .category(fashion)
                    .build();

            Product celana = Product.builder()
                    .name("Celana Chino")
                    .sku("CLN-CHI")
                    .description("Celana chino premium fit")
                    .price(new BigDecimal("150000.00"))
                    .stock(50)
                    .imageUrl("https://images.unsplash.com/photo-1473968512647-3e447244af8f")
                    .status(ProductStatus.ACTIVE)
                    .category(fashion)
                    .build();

            Product kopi = Product.builder()
                    .name("Kopi Arabika")
                    .sku("KOP-ARA")
                    .description("Biji kopi arabika pilihan")
                    .price(new BigDecimal("35000.00"))
                    .stock(200)
                    .imageUrl("https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd")
                    .status(ProductStatus.ACTIVE)
                    .category(kuliner)
                    .build();

            productRepository.saveAll(List.of(asus, iphone, samsung, kaos, celana, kopi));
            log.info("Successfully seeded 3 categories and 6 products.");
        } else {
            log.info("Database already seeded. Skipping seeder.");
        }
    }
}
