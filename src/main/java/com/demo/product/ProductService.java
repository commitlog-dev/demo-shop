package com.demo.product;

import com.demo.common.ApiException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public List<ProductResponse> findProducts() {
        return productMapper.selectAllProducts();
    }

    public ProductResponse findProduct(Long id) {
        ProductResponse product = productMapper.selectProduct(id);
        if (product == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다.");
        }
        return product;
    }
}
