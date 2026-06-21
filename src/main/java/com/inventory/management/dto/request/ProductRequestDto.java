package com.inventory.management.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDto {
    @NotBlank(message = "SKU is mandatory")
    private String sku;

    @NotBlank(message = "Product name is mandatory")
    private String name;

    private String description;

    @NotNull(message = "Price is mandatory")
    @DecimalMin(value = "0.0", message = "Price must be greater than zero")
    private BigDecimal price;

    @NotNull(message = "Initial quantity is mandatory")
    @Min(value = 0, message = "Initial quantity cannot be negative")
    private Integer quantity;

    @NotNull(message = "Category ID is mandatory")
    private Long categoryId;
}