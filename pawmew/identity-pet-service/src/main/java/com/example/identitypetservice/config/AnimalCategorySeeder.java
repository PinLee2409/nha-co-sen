package com.example.identitypetservice.config;

import com.example.identitypetservice.model.user_and_pet.AnimalCategory;
import com.example.identitypetservice.repository.AnimalCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// Nạp sẵn hai loài chó, mèo để người dùng thêm được bé ngay
@Component
@RequiredArgsConstructor
public class AnimalCategorySeeder implements ApplicationRunner {

    private final AnimalCategoryRepository repository;

    @Override
    public void run(ApplicationArguments args) {
        seed("cho", "Chó", 1);
        seed("meo", "Mèo", 2);
    }

    private void seed(String slug, String name, int order) {
        if (repository.existsBySlug(slug)) {
            return;
        }
        AnimalCategory category = new AnimalCategory();
        category.setSlug(slug);
        category.setName(name);
        category.setDisplayOrder(order);
        repository.save(category);
    }
}
