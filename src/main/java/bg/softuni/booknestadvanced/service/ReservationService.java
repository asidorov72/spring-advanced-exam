package bg.softuni.booknestadvanced.service;

import bg.softuni.booknestadvanced.exception.*;
import bg.softuni.booknestadvanced.mapper.ReservationMapper;
import bg.softuni.booknestadvanced.model.dto.ReservationDto;
import bg.softuni.booknestadvanced.model.dto.ReservationEditRequest;
import bg.softuni.booknestadvanced.model.entity.Book;
import bg.softuni.booknestadvanced.model.entity.Reservation;
import bg.softuni.booknestadvanced.model.entity.User;
import bg.softuni.booknestadvanced.model.enums.BookStatus;
import bg.softuni.booknestadvanced.client.TransactionServiceClient;
import bg.softuni.booknestadvanced.model.dto.TransactionCreateRequest;
import bg.softuni.booknestadvanced.repository.BookRepository;
import bg.softuni.booknestadvanced.repository.ReservationRepository;
import bg.softuni.booknestadvanced.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final TransactionServiceClient transactionServiceClient;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final ReservationMapper reservationMapper;

    public ReservationService(ReservationRepository reservationRepository,
                              TransactionServiceClient transactionServiceClient,
                              BookRepository bookRepository,
                              UserRepository userRepository,
                              ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.transactionServiceClient = transactionServiceClient;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.reservationMapper = reservationMapper;
    }

    @Transactional
    public void reserveBook(UUID bookId, UUID userId) {

        LOGGER.info(
                "Creating reservation for book {} and user {}.",
                bookId,
                userId
        );

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new BookNotFoundException(
                                "Book with id '%s' was not found."
                                        .formatted(bookId)
                        )
                );

        if (book.getStatus() != BookStatus.ACTIVE) {
            LOGGER.warn(
                    "Book {} is not available for reservation. Current status: {}.",
                    bookId,
                    book.getStatus()
            );

            throw new BookNotAvailableException(
                    "Book with id '%s' is not available for reservation."
                            .formatted(bookId)
            );
        }

        if (reservationRepository.existsByBookIdAndUserId(bookId, userId)) {

            LOGGER.warn(
                    "User {} has already reserved book {}.",
                    userId,
                    bookId
            );

            throw new BookAlreadyReservedException(
                    "User with id '%s' has already reserved book with id '%s'."
                            .formatted(userId, bookId)
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User with id '%s' was not found."
                                        .formatted(userId)
                        )
                );

        Reservation reservation = new Reservation()
                .setUser(user)
                .setBook(book)
                .setReservationDate(LocalDate.now())
                .setReturnDate(LocalDate.now().plusDays(14));

        reservationRepository.save(reservation);

        TransactionCreateRequest request = new TransactionCreateRequest()
                .setUserId(user.getId())
                .setReservationId(reservation.getId())
                .setAmount(book.getRentalPrice());

        transactionServiceClient.createTransaction(request);

        LOGGER.info(
                "Reservation {} successfully created for book {} and user {}.",
                reservation.getId(),
                bookId,
                userId
        );
    }

    public boolean isReservedByCurrentUser(UUID bookId, UUID userId) {
        return reservationRepository.existsByBookIdAndUserId(bookId, userId);
    }

    public List<ReservationDto> getUserReservations(UUID userId) {
        return reservationRepository
                .findAllByUserIdOrderByReservationDateDesc(userId)
                .stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    public long getReservationCount(UUID userId) {
        return reservationRepository.countByUserId(userId);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAllByOrderByReservationDateDesc();
    }

    public Reservation getReservationById(UUID id) {
        return reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ReservationNotFoundException(
                                "Reservation with id '%s' was not found."
                                        .formatted(id)
                        )
                );
    }

    public void updateReservation(UUID id, ReservationEditRequest request) {
        Reservation reservation = getReservationById(id);

        reservation
                .setReservationDate(request.getReservationDate())
                .setReturnDate(request.getReturnDate());

        reservationRepository.save(reservation);
    }

    @Transactional
    public void deleteReservation(UUID id) {

        LOGGER.info(
                "Deleting reservation {}.",
                id
        );

        Reservation reservation = getReservationById(id);

        transactionServiceClient.deleteTransactionByReservationId(
                reservation.getId()
        );

        reservationRepository.delete(reservation);

        LOGGER.info(
                "Reservation {} successfully deleted.",
                id
        );
    }

    public long getReservationsCount() {
        return reservationRepository.count();
    }
}