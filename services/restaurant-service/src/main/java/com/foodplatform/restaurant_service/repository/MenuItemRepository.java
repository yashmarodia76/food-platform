package com.foodplatform.restaurant_service.repository;

import com.foodplatform.restaurant_service.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import com.foodplatform.restaurant_service.dto.MenuSearchResult;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurantId(Long restaurantId);

    @Query("""
            select new com.foodplatform.restaurant_service.dto.MenuSearchResult(
                m.id, r.id, r.name, r.cuisine, r.city, m.name, m.description,
                m.price, m.veg, m.spiceLevel)
            from MenuItem m, Restaurant r
            where m.restaurantId = r.id
              and m.available = true
              and r.status = 'ACTIVE'
              and (:veg is null or m.veg = :veg)
              and (:maxPrice is null or m.price <= :maxPrice)
              and (:spiceLevel is null or m.spiceLevel = :spiceLevel)
              and (:cuisine is null or lower(r.cuisine) = lower(:cuisine))
              and (:city is null or lower(r.city) = lower(:city))
              and (:keyword is null
                   or lower(m.name) like lower(concat('%', :keyword, '%'))
                   or lower(m.description) like lower(concat('%', :keyword, '%')))
            order by m.price asc
            """)
    List<MenuSearchResult> search(@Param("veg") Boolean veg,
                                  @Param("maxPrice") BigDecimal maxPrice,
                                  @Param("spiceLevel") String spiceLevel,
                                  @Param("cuisine") String cuisine,
                                  @Param("city") String city,
                                  @Param("keyword") String keyword,
                                  Pageable pageable);
}
