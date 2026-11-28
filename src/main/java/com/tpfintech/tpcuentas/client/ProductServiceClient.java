
package com.tpfintech.tpcuentas.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.tpfintech.tpcuentas.dto.ProductContractResponse;

@FeignClient(name = "product-service")
public interface ProductServiceClient {

    @GetMapping("/contracts/customer/{customerId}")
    List<ProductContractResponse> getContractsByCustomerId(
            @PathVariable("customerId") Long customerId);
}
