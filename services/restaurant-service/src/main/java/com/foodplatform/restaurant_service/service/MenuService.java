package com.foodplatform.restaurant_service.service;

import com.foodplatform.restaurant_service.cache.MenuCache;
import com.foodplatform.restaurant_service.dto.MenuItemRequest;
import com.foodplatform.restaurant_service.dto.MenuItemUpdateRequest;
import com.foodplatform.restaurant_service.dto.MenuSearchResult;
import com.foodplatform.restaurant_service.entity.MenuItem;
import com.foodplatform.restaurant_service.repository.MenuItemRepository;
import com.foodplatform.restaurant_service.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuCache cache;

    private static String menuKey(Long restaurantId) {
        return "menu:restaurant:" + restaurantId;
    }

    private static String itemKey(Long id) {
        return "menu-item:" + id;
    }

    public List<MenuItem> getMenu(Long restaurantId) {
        String key = menuKey(restaurantId);
        MenuItem[] cached = cache.get(key, MenuItem[].class);
        if (cached != null) {
            return List.of(cached);
        }
        List<MenuItem> items = menuItemRepository.findByRestaurantId(restaurantId);
        cache.put(key, items);
        return items;
    }

    public MenuItem getItem(Long id) {
        String key = itemKey(id);
        MenuItem cached = cache.get(key, MenuItem.class);
        if (cached != null) {
            return cached;
        }
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));
        cache.put(key, item);
        return item;
    }

    public MenuItem addItem(Long restaurantId, MenuItemRequest request) {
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
        MenuItem saved = menuItemRepository.save(item);
        cache.evict(menuKey(restaurantId));
        return saved;
    }

    public MenuItem updateItem(Long id, MenuItemUpdateRequest request) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));
        if (request.price() != null) {
            item.setPrice(request.price());
        }
        if (request.available() != null) {
            item.setAvailable(request.available());
        }
        MenuItem saved = menuItemRepository.save(item);
        cache.evict(itemKey(id), menuKey(saved.getRestaurantId()));
        return saved;
    }

    public List<MenuSearchResult> search(Boolean veg, BigDecimal maxPrice, String spiceLevel,
                                         String cuisine, String city, String keyword) {
        return menuItemRepository.search(veg, maxPrice, blankToNull(spiceLevel),
                blankToNull(cuisine), blankToNull(city), blankToNull(keyword),
                PageRequest.of(0, 20));
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}