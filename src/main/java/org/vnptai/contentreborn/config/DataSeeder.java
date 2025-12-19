package org.vnptai.contentreborn.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.vnptai.contentreborn.entity.ContentItem;
import org.vnptai.contentreborn.entity.RiskType;
import org.vnptai.contentreborn.repository.ContentItemRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final ContentItemRepository contentRepository;

    private static final String[] CATEGORIES = {"Business", "Technology", "Health", "Lifestyle", "Science", "Culture"};

    private static final String[][] TEMPLATES = {
            {"The Future of AI in {CAT}", "An in-depth look at how artificial intelligence is reshaping the {CAT} landscape."},
            {"10 Mistakes in {CAT} You Should Avoid", "We analyze the common pitfalls beginners make when approaching {CAT}."},
            {"History of {CAT}: A Retrospective", "Looking back at the pivotal moments that defined modern {CAT}."},
            {"Why {CAT} Matters More Than Ever", "In a changing world, understanding {CAT} is crucial for success."},
            {"The Hidden Truth About {CAT}", "Investigative report on the under-discussed aspects of {CAT}."}
    };

    private static final String[] REASONS_POOL = {
            "High evergreen potential score",
            "Topic is currently trending on search",
            "Strong historical engagement data",
            "Perfect for visual adaptation",
            "Competitor gap identified",
            "Audience retention was high",
            "Seasonal relevance is peaking"
    };

    @Override
    public void run(String... args) {
        if (contentRepository.count() == 0) {
            log.info("Seeding mock content data...");
            List<ContentItem> contents = generateMockContents(25);
            contentRepository.saveAll(contents);
            log.info("Seeded {} content items", contents.size());
        } else {
            log.info("Content data already exists, skipping seeding.");
        }
    }

    private List<ContentItem> generateMockContents(int count) {
        List<ContentItem> contents = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < count; i++) {
            String cat = CATEGORIES[random.nextInt(CATEGORIES.length)];
            String[] tmpl = TEMPLATES[random.nextInt(TEMPLATES.length)];

            int daysAgo = ThreadLocalRandom.current().nextInt(10, 1000);
            LocalDateTime publishedAt = LocalDateTime.now().minusDays(daysAgo);

            // Calculate scores based on Resurface Score formula
            int evergreenScore = ThreadLocalRandom.current().nextInt(30, 100);
            int trendScore = ThreadLocalRandom.current().nextInt(30, 100);
            int resurfaceScore = (int) Math.round((evergreenScore * 0.5) + (trendScore * 0.5));
            resurfaceScore = Math.min(100, Math.max(0, resurfaceScore));

            ContentItem content = ContentItem.builder()
                    .title(tmpl[0].replace("{CAT}", cat) + " #" + (i + 1))
                    .category(cat)
                    .publishedAt(publishedAt)
                    .excerpt(tmpl[1].replace("{CAT}", cat))
                    .url("https://cms.internal/article/" + ThreadLocalRandom.current().nextInt(10000, 99999))
                    .resurfaceScore(resurfaceScore)
                    .evergreenScore(evergreenScore)
                    .trendScore(trendScore)
                    .reasons(randomReasons(random))
                    .risks(randomRisks(random))
                    .views((long) ThreadLocalRandom.current().nextInt(1000, 500000))
                    .avgReadTimeSec(ThreadLocalRandom.current().nextInt(45, 600))
                    .build();

            contents.add(content);
        }

        return contents;
    }

    private List<String> randomReasons(Random random) {
        List<String> shuffled = new ArrayList<>(Arrays.asList(REASONS_POOL));
        Collections.shuffle(shuffled, random);
        return shuffled.subList(0, 3);
    }

    private List<RiskType> randomRisks(Random random) {
        if (random.nextDouble() > 0.7) {
            return Collections.emptyList();
        }
        List<RiskType> allRisks = new ArrayList<>(Arrays.asList(RiskType.values()));
        Collections.shuffle(allRisks, random);
        int count = ThreadLocalRandom.current().nextInt(1, 3);
        return allRisks.subList(0, count);
    }
}

