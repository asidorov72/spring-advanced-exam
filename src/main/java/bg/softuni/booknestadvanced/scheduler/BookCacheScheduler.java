package bg.softuni.booknestadvanced.scheduler;

import bg.softuni.booknestadvanced.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookCacheScheduler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(BookCacheScheduler.class);

    private static final String[] BOOK_CACHES = {
            "recentBooks",
            "featuredBooks",
            "popularBooks"
    };

    private final CacheManager cacheManager;
    private final BookService bookService;

    public BookCacheScheduler(
            CacheManager cacheManager,
            BookService bookService
    ) {
        this.cacheManager = cacheManager;
        this.bookService = bookService;
    }

//    @Scheduled(cron = "*/10 * * * * *")
    @Scheduled(cron = "0 0 3 * * *")
    public void clearBookCaches() {

        LOGGER.info("Scheduled book cache cleanup started.");

        for (String cacheName : BOOK_CACHES) {
            Cache cache = cacheManager.getCache(cacheName);

            if (cache != null) {
                cache.clear();
            }
        }

        LOGGER.info("Scheduled book cache cleanup completed.");
    }

    @Scheduled(
            initialDelay = 30_000,
            fixedDelay = 300_000
    )
    public void warmUpBookCaches() {

        LOGGER.info("Scheduled book cache warm-up started.");

        bookService.getRecentlyAddedBooks();
        bookService.getFeaturedBooks();
        bookService.getPopularBooks();

        LOGGER.info("Scheduled book cache warm-up completed.");
    }
}