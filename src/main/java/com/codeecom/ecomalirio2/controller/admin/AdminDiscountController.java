package com.codeecom.ecomalirio2.controller.admin;

import com.codeecom.ecomalirio2.dto.DiscountDto;
import com.codeecom.ecomalirio2.exceptions.ValidationException;
import com.codeecom.ecomalirio2.services.discount.DiscountServices;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/discount")
@RequiredArgsConstructor
public class AdminDiscountController {

    private final DiscountServices discountService;

    @PostMapping
    public ResponseEntity<?> addDiscount(@RequestBody DiscountDto discountDto) {
        try {
            DiscountDto createdDiscount = discountService.addDiscount(discountDto);
            return new ResponseEntity<>(createdDiscount, HttpStatus.CREATED);
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<DiscountDto>> getDiscountsByProductId(@PathVariable Long productId) {
        List<DiscountDto> discounts = discountService.getDiscountsByProductId(productId);
        return new ResponseEntity<>(discounts, HttpStatus.OK);
    }

    @DeleteMapping("/{discountId}")
    public ResponseEntity<?> deleteDiscount(@PathVariable Long discountId) {
        try {
            discountService.deleteDiscount(discountId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (ValidationException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }
}
