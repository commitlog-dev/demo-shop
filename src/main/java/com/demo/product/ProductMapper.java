package com.demo.product;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper {

    List<ProductResponse> selectAllProducts();

    ProductResponse selectProduct(Long id);

    List<ProductResponse> selectProductsByIds(List<Long> ids);

    void updateStocks(List<StockChange> changes);
}
