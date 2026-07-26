package com.crumbandcream.cakeshop.config;

import com.crumbandcream.cakeshop.model.*;
import com.crumbandcream.cakeshop.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedCatalogue(CategoryRepository categories, ProductRepository products) {
        return args -> {
            if (categories.count() > 0) return;
            Category celebration = categories.save(new Category("Celebration Cakes", "celebration", "Statement cakes for meaningful moments.", "https://images.unsplash.com/photo-1578985545062-69928b1d9587?auto=format&fit=crop&w=700&q=85"));
            Category chocolate = categories.save(new Category("Chocolate Love", "chocolate", "Deep, decadent chocolate in every slice.", "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=700&q=85"));
            Category teaTime = categories.save(new Category("Tea Time", "tea-time", "Little everyday luxuries, freshly baked.", "https://images.unsplash.com/photo-1563729784474-d77dbb933a9e?auto=format&fit=crop&w=700&q=85"));
            Category vegan = categories.save(new Category("Eggless & Vegan", "eggless-vegan", "Plant-forward favourites, full of flavour.", "https://images.unsplash.com/photo-1559622214-f8a9850965bb?auto=format&fit=crop&w=700&q=85"));
            products.save(product("Midnight Truffle", "Velvety dark chocolate sponge layered with a cloud-light ganache and cocoa nib crunch.", 899, 999, 12, chocolate, true, false, "Chocolate truffle", "½ kg", "https://images.unsplash.com/photo-1571115177098-24ec42ed204d?auto=format&fit=crop&w=900&q=85"));
            products.save(product("Strawberry Blush", "Vanilla bean sponge, macerated strawberries, fresh cream and a whisper of rose.", 1099, null, 8, celebration, true, true, "Strawberry vanilla", "½ kg", "https://images.unsplash.com/photo-1565958011703-44f9829ba187?auto=format&fit=crop&w=900&q=85"));
            products.save(product("Salted Caramel Dream", "Caramel-soaked sponge, burnt sugar buttercream and a touch of sea salt.", 949, null, 10, celebration, true, true, "Salted caramel", "½ kg", "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?auto=format&fit=crop&w=900&q=85"));
            products.save(product("Classic Black Forest", "Chocolate sponge, Morello cherries, whipped cream and dark chocolate curls.", 849, 949, 15, chocolate, false, true, "Chocolate cherry", "½ kg", "https://images.unsplash.com/photo-1586985289906-406988974504?auto=format&fit=crop&w=900&q=85"));
            products.save(product("Pistachio Raspberry", "Pistachio dacquoise, tart raspberry compote and silky white chocolate mousse.", 1199, null, 6, celebration, true, false, "Pistachio raspberry", "½ kg", "https://images.unsplash.com/photo-1606890737304-57a1ca8a5b62?auto=format&fit=crop&w=900&q=85"));
            products.save(product("Lemon Olive Oil Loaf", "Bright lemon zest and extra virgin olive oil make this loaf exceptionally tender.", 449, null, 18, teaTime, false, true, "Lemon olive oil", "400 g", "https://images.unsplash.com/photo-1519915028121-7d3463d20b13?auto=format&fit=crop&w=900&q=85"));
            products.save(product("Vegan Cocoa Cloud", "A rich dairy-free chocolate cake finished with a glossy cocoa glaze.", 799, null, 10, vegan, true, true, "Vegan chocolate", "½ kg", "https://images.unsplash.com/photo-1542826438-bd32f43d626f?auto=format&fit=crop&w=900&q=85"));
            products.save(product("Red Velvet Romance", "A signature red velvet with tangy cream cheese frosting and berry dust.", 999, null, 9, celebration, false, true, "Red velvet", "½ kg", "https://images.unsplash.com/photo-1616690710400-a16d146927c5?auto=format&fit=crop&w=900&q=85"));
        };
    }
    private Product product(String name, String description, int price, Integer originalPrice, int stock, Category category, boolean featured, boolean eggless, String flavor, String size, String image) {
        Product p = new Product(); p.setName(name); p.setSlug(name.toLowerCase().replace(" ", "-")); p.setDescription(description); p.setPrice(BigDecimal.valueOf(price));
        p.setOriginalPrice(originalPrice == null ? null : BigDecimal.valueOf(originalPrice)); p.setStock(stock); p.setCategory(category); p.setFeatured(featured); p.setEggless(eggless); p.setAvailable(true);
        p.setFlavor(flavor); p.setSizeLabel(size); p.setImageUrl(image); return p;
    }
}
