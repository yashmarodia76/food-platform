package com.foodplatform.restaurant_service.controller;

import com.foodplatform.restaurant_service.dto.MenuItemRequest;
import com.foodplatform.restaurant_service.dto.MenuItemUpdateRequest;
import com.foodplatform.restaurant_service.dto.MenuSearchResult;
import com.foodplatform.restaurant_service.entity.MenuItem;
import com.foodplatform.restaurant_service.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuService menuService;

    @PostMapping("/restaurants/{restaurantId}/menu-items")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem addMenuItem(@PathVariable Long restaurantId,
                                @Valid @RequestBody MenuItemRequest request) {
        return menuService.addItem(restaurantId, request);
    }

    @GetMapping("/restaurants/{restaurantId}/menu-items")
    public List<MenuItem> getMenu(@PathVariable Long restaurantId) {
        return menuService.getMenu(restaurantId);
    }

    @GetMapping("/menu-items/{id}")
    public MenuItem getMenuItem(@PathVariable Long id) {
        return menuService.getItem(id);
    }

    @PutMapping("/menu-items/{id}")
    public MenuItem updateMenuItem(@PathVariable Long id,
                                   @Valid @RequestBody MenuItemUpdateRequest request) {
        return menuService.updateItem(id, request);
    }

    @GetMapping("/menu-items/search")
    public List<MenuSearchResult> search(@RequestParam(required = false) Boolean veg,
                                         @RequestParam(required = false) BigDecimal maxPrice,
                                         @RequestParam(required = false) String spiceLevel,
                                         @RequestParam(required = false) String cuisine,
                                         @RequestParam(required = false) String city,
                                         @RequestParam(required = false) String keyword) {
        return menuService.search(veg, maxPrice, spiceLevel, cuisine, city, keyword);
    }
}