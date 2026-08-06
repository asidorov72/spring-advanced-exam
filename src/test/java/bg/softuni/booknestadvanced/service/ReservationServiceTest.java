package bg.softuni.booknestadvanced.service;

import bg.softuni.booknestadvanced.client.TransactionServiceClient;
import bg.softuni.booknestadvanced.exception.BookAlreadyReservedException;
import bg.softuni.booknestadvanced.exception.BookNotAvailableException;
import bg.softuni.booknestadvanced.exception.BookNotFoundException;
import bg.softuni.booknestadvanced.mapper.ReservationMapper;
import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.model.entity.Book;
import bg.softuni.booknestadvanced.model.entity.Reservation;
import bg.softuni.booknestadvanced.model.entity.User;
import bg.softuni.booknestadvanced.model.enums.BookStatus;
import bg.softuni.booknestadvanced.model.enums.Genre;
import bg.softuni.booknestadvanced.repository.BookRepository;
import bg.softuni.booknestadvanced.repository.ReservationRepository;
import bg.softuni.booknestadvanced.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private TransactionServiceClient transactionServiceClient;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReservationMapper reservationMapper;

    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(
                reservationRepository,
                transactionServiceClient,
                bookRepository,
                userRepository,
                reservationMapper
        );
    }

    @Test
    void reserveBookShouldCreateReservationAndSendTransactionRequest() {
        UUID bookId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID reservationId = UUID.randomUUID();

        Book book = createBook();
        User user = createUser();

        user.setId(userId);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(reservationRepository.existsByBookIdAndUserId(bookId, userId))
                .thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> {
                    Reservation reservation = invocation.getArgument(0);
                    reservation.setId(reservationId);
                    return reservation;
                });

        reservationService.reserveBook(bookId, userId);

        ArgumentCaptor<Reservation> reservationCaptor =
                ArgumentCaptor.forClass(Reservation.class);

        ArgumentCaptor<TransactionCreateRequest> requestCaptor =
                ArgumentCaptor.forClass(TransactionCreateRequest.class);

        verify(reservationRepository)
                .save(reservationCaptor.capture());

        verify(transactionServiceClient)
                .createTransaction(requestCaptor.capture());

        Reservation savedReservation = reservationCaptor.getValue();
        TransactionCreateRequest transactionRequest = requestCaptor.getValue();

        assertEquals(book, savedReservation.getBook());
        assertEquals(user, savedReservation.getUser());

        assertEquals(userId, transactionRequest.getUserId());
        assertEquals(reservationId, transactionRequest.getReservationId());
        assertEquals(book.getRentalPrice(), transactionRequest.getAmount());
    }

    @Test
    void reserveBookShouldThrowExceptionWhenBookDoesNotExist() {
        UUID bookId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.empty());

        BookNotFoundException exception = assertThrows(
                BookNotFoundException.class,
                () -> reservationService.reserveBook(bookId, userId)
        );

        assertEquals(
                "Book with id '%s' was not found.".formatted(bookId),
                exception.getMessage()
        );

        verify(bookRepository).findById(bookId);
    }

    @Test
    void reserveBookShouldThrowExceptionWhenBookIsInactive() {
        UUID bookId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Book book = createBook()
                .setStatus(BookStatus.INACTIVE);

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        BookNotAvailableException exception = assertThrows(
                BookNotAvailableException.class,
                () -> reservationService.reserveBook(bookId, userId)
        );

        assertEquals(
                "Book with id '%s' is not available for reservation."
                        .formatted(bookId),
                exception.getMessage()
        );

        verify(bookRepository).findById(bookId);
    }

    @Test
    void reserveBookShouldThrowExceptionWhenUserAlreadyReservedBook() {
        UUID bookId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Book book = createBook();

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        when(reservationRepository.existsByBookIdAndUserId(bookId, userId))
                .thenReturn(true);

        BookAlreadyReservedException exception = assertThrows(
                BookAlreadyReservedException.class,
                () -> reservationService.reserveBook(bookId, userId)
        );

        assertEquals(
                "User with id '%s' has already reserved book with id '%s'."
                        .formatted(userId, bookId),
                exception.getMessage()
        );

        verify(bookRepository).findById(bookId);
        verify(reservationRepository)
                .existsByBookIdAndUserId(bookId, userId);
    }

    private Book createBook() {
        return new Book()
                .setTitle("Dune")
                .setAuthor("Frank Herbert")
                .setDescription("Desert planet")
                .setGenre(Genre.SCIENCE_FICTION)
                .setStatus(BookStatus.ACTIVE)
                .setBookImage("/images/dune.jpg")
                .setReleaseYear(1965)
                .setRentalPrice(BigDecimal.TEN)
                .setFeatured(false);
    }

    private User createUser() {
        return new User()
                .setUsername("test")
                .setEmail("test@test.com")
                .setPassword("123");
    }
}