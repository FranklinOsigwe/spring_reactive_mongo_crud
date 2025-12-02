package com.dutchie.spring_reactive_mongo_crud.service;

import com.dutchie.spring_reactive_mongo_crud.dto.ProductDto;
import com.dutchie.spring_reactive_mongo_crud.repository.ProductRepository;
import com.dutchie.spring_reactive_mongo_crud.utils.AppUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Range;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
public class ProductService {

    @Autowired
    private ProductRepository repository;

    public Flux<ProductDto> getProducts() {
        return repository.findAll()
                .map(AppUtils::entityToDto);
    }

    public Mono<ProductDto> getProduct(String id) {
        return repository.findById(id)
                .map(AppUtils::entityToDto);
    }

    public Flux<ProductDto> getProductInRange(double min, double max) {
        return repository.findByPriceBetween(Range.closed(min, max))
                .map(AppUtils::entityToDto);
    }

    public Mono<ProductDto> saveProduct(Mono<ProductDto> productDtoMono) {
        return productDtoMono
                .map(AppUtils::dtoToEntity)           // DTO → Entity
                .flatMap(repository::insert)          // Returns Mono<Product>
                .map(AppUtils::entityToDto);          // Entity → DTO
    }

    public Mono<ProductDto> updateProduct(Mono<ProductDto> productDtoMono, String id) {
        return repository.findById(id)
                .flatMap(existingProduct ->
                        productDtoMono
                                .map(AppUtils::dtoToEntity)   // Convert DTO → Entity
                                .doOnNext(e -> e.setId(id))   // Preserve ID
                                .flatMap(repository::save)    // Save new entity
                                .map(AppUtils::entityToDto)   // Convert to DTO
                );
    }

    public Mono<Void> deleteProduct(String id) {
        return repository.deleteById(id);
    }
}

