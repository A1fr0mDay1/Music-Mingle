package com.coms3090.musicmingle.discussion;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ForumDataInitializer implements CommandLineRunner {

    @Autowired
    private ForumCategoryRepository categoryRepo;

    @Override
    public void run(String... args) throws Exception {
        // Only add if no categories exist
        if (categoryRepo.count() == 0) {
            ForumCategory general = new ForumCategory();
            general.setName("General Discussion");
            general.setDescription("Talk about anything music-related");
            categoryRepo.save(general);

            ForumCategory genres = new ForumCategory();
            genres.setName("Music Genres");
            genres.setDescription("Discuss different music genres");
            categoryRepo.save(genres);

            System.out.println("Created initial forum categories");
        }
    }
}