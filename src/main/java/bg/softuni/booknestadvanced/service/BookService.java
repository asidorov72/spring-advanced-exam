package bg.softuni.booknestadvanced.service;

import bg.softuni.booknestadvanced.exception.BookNotFoundException;
import bg.softuni.booknestadvanced.mapper.BookMapper;
import bg.softuni.booknestadvanced.model.dto.BookDto;
import bg.softuni.booknestadvanced.model.dto.BookEditRequest;
import bg.softuni.booknestadvanced.model.entity.Book;
import bg.softuni.booknestadvanced.model.enums.BookStatus;
import bg.softuni.booknestadvanced.repository.BookRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class BookService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookService(
            BookRepository bookRepository,
            BookMapper bookMapper
    ) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    public List<BookDto> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(bookMapper::toDto)
                .toList();
    }

    public BookDto getBookById(UUID id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> {

                    LOGGER.warn(
                            "Book with id {} was not found.",
                            id
                    );

                    return new BookNotFoundException(
                            "Book with id '%s' was not found."
                                    .formatted(id)
                    );
                });

        return bookMapper.toDto(book);
    }

    @CacheEvict(
            value = {
                    "recentBooks",
                    "featuredBooks",
                    "popularBooks"
            },
            allEntries = true
    )
    public void updateBook(UUID id, BookEditRequest request) {

        LOGGER.info(
                "Updating book with id {}.",
                id
        );

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> {

                    LOGGER.warn(
                            "Book with id {} was not found during update.",
                            id
                    );

                    return new BookNotFoundException(
                            "Book with id '%s' was not found."
                                    .formatted(id)
                    );
                });

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setDescription(request.getDescription());
        book.setGenre(request.getGenre());
        book.setStatus(request.getStatus());
        book.setBookImage(request.getBookImage());
        book.setReleaseYear(request.getReleaseYear());
        book.setRentalPrice(request.getRentalPrice());
        book.setFeatured(request.isFeatured());

        bookRepository.save(book);

        LOGGER.info(
                "Book with id {} successfully updated.",
                id
        );
    }

    @CacheEvict(
            value = {
                    "recentBooks",
                    "featuredBooks",
                    "popularBooks"
            },
            allEntries = true
    )
    public void createBook(BookEditRequest request) {

        LOGGER.info(
                "Creating book with title '{}'.",
                request.getTitle()
        );

        Book book = new Book()
                .setTitle(request.getTitle())
                .setAuthor(request.getAuthor())
                .setDescription(request.getDescription())
                .setGenre(request.getGenre())
                .setStatus(request.getStatus())
                .setFeatured(request.isFeatured())
                .setBookImage(request.getBookImage())
                .setReleaseYear(request.getReleaseYear())
                .setRentalPrice(request.getRentalPrice());

        Book savedBook = bookRepository.save(book);

        LOGGER.info(
                "Book with id {} successfully created.",
                savedBook.getId()
        );
    }

    @CacheEvict(
            value = {
                    "recentBooks",
                    "featuredBooks",
                    "popularBooks"
            },
            allEntries = true
    )
    public void deleteBook(UUID id) {

        LOGGER.info(
                "Deleting book with id {}.",
                id
        );

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> {

                    LOGGER.warn(
                            "Book with id {} was not found during deletion.",
                            id
                    );

                    return new BookNotFoundException(
                            "Book with id '%s' was not found."
                                    .formatted(id)
                    );
                });

        bookRepository.delete(book);

        LOGGER.info(
                "Book with id {} successfully deleted.",
                id
        );
    }

    @Cacheable("recentBooks")
    public List<BookDto> getRecentlyAddedBooks() {
        return bookRepository
                .findTop8ByStatusOrderByCreatedOnDesc(BookStatus.ACTIVE)
                .stream()
                .map(bookMapper::toDto)
                .toList();
    }

    @Cacheable("featuredBooks")
    public List<BookDto> getFeaturedBooks() {
        return bookRepository
                .findTop4ByFeaturedTrueAndStatusOrderByCreatedOnDesc(BookStatus.ACTIVE)
                .stream()
                .map(bookMapper::toDto)
                .toList();
    }

    // Popular Books = ACTIVE книги, отсортированные по rentalPrice DESC, максимум 8
    @Cacheable("popularBooks")
    public List<BookDto> getPopularBooks() {
        return bookRepository
                .findAllByStatusOrderByRentalPriceDesc(BookStatus.ACTIVE)
                .stream()
                .limit(8)
                .map(bookMapper::toDto)
                .toList();
    }

    public BookDto getReadersChoiceBook() {
        List<Book> activeBooks =
                bookRepository.findAllByStatus(BookStatus.ACTIVE);

        if (activeBooks.isEmpty()) {
            return null;
        }

        Book randomBook =
                activeBooks.get(new Random().nextInt(activeBooks.size()));

        return bookMapper.toDto(randomBook);
    }

    public long getBooksCount() {
        return bookRepository.count();
    }

    public List<BookDto> searchActiveBooks(String query) {
        if (query == null || query.isBlank()) {
            return bookRepository.findAllByStatus(BookStatus.ACTIVE)
                    .stream()
                    .map(bookMapper::toDto)
                    .toList();
        }

        return bookRepository
                .searchByTitleAuthorOrGenre(
                        BookStatus.ACTIVE,
                        query.trim()
                )
                .stream()
                .map(bookMapper::toDto)
                .toList();
    }
}