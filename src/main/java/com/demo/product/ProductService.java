package com.demo.product;

import com.demo.common.ApiException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /** 주문에 담긴 상품을 한 번에 가져온다. */
    public Map<Long, ProductResponse> findProductsByIds(List<Long> ids) {
        List<ProductResponse> found = productMapper.selectProductsByIds(ids);
        Map<Long, ProductResponse> products = new HashMap<>();
        for (ProductResponse product : found) {
            products.put(product.getId(), product);
        }
        return products;
    }

    /** 여러 상품의 재고를 UPDATE 한 번으로 바꾼다. */
    @Transactional
    public void changeStocks(List<StockChange> changes) {
        if (changes.isEmpty()) {
            return;
        }
        productMapper.updateStocks(changes);
    }
}
