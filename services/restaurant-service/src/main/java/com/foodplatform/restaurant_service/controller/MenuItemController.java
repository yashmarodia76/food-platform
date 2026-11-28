package com.foodplatform.restaurant_service.controller;


import com.foodplatform.restaurant_service.dto.MenuItemRequest;
import com.foodplatform.restaurant_service.entity.MenuItem;
import com.foodplatform.restaurant_service.repository.MenuItemRepository;
import com.foodplatform.restaurant_service.repository.RestaurantRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    @PostMapping("/restaurants/{restaurantId}/menu-items")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem addMenuItem(@PathVariable Long restaurantId,
                                @Valid @RequestBody MenuItemRequest request) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found");
        }
        MenuItem item = new MenuItem();
        item.setRestaurantId(restaurantId);
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setVeg(request.getVeg());
        item.setSpiceLevel(request.getSpiceLevel());
        return menuItemRepository.save(item);
    }

    @GetMapping("/restaurants/{restaurantId}/menu-items")
    public List<MenuItem> getMenu(@PathVariable Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    @GetMapping("/menu-items/{id}")
    public MenuItem getMenuItem(@PathVariable Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));
    }
}


