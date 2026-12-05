package com.homefix.HomeFix.service.Impl;

import com.homefix.HomeFix.dto.request.BookingRequestDto;
import com.homefix.HomeFix.dto.response.BookingResponseDto;
import com.homefix.HomeFix.enums.BookingStatus;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.model.*;
import com.homefix.HomeFix.repository.*;
import com.homefix.HomeFix.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final AddressRepository addressRepository;
    private  final ServiceProviderRepository serviceProviderRepository;

    @Override
    @Transactional
    public BookingResponseDto createBooking(String userEmail, BookingRequestDto requestDto) throws ResourceNotFoundException {
        User user = userRepository.findByEmail(userEmail);

        if(user == null){
            throw new ResourceNotFoundException("User not found with email: " + userEmail);
        }

        ServiceItem serviceItem = serviceItemRepository.findById(requestDto.getServiceItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Service item not found with id: " + requestDto.getServiceItemId()));

        Address address = addressRepository.findByIdAndUser(requestDto.getAddressId(), user)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found or does not belong to user with id: " + requestDto.getAddressId()));

        Booking booking = Booking.builder()
                .user(user)
                .serviceItem(serviceItem)
                .address(address)
                .status(BookingStatus.PENDING)
                .scheduledTime(requestDto.getScheduledTime())
                .price(serviceItem.getPrice())
                .notes(requestDto.getNotes())
                .createdAt(LocalDateTime.now())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        try {
            return autoAssignProvider(savedBooking.getId());
        } catch (BadRequestException e) {
            // If no providers are available right now, keep it as PENDING
            // so an admin can assign it later, or handle it based on your business logic.
            return mapToBookingResponseDto(savedBooking);
        }
    }

    @Override
    @Transactional
    public BookingResponseDto updateBookingStatus(Long bookingId, String newStatus) throws ResourceNotFoundException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        booking.setStatus(BookingStatus.valueOf(newStatus.toUpperCase()));
        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingResponseDto(updatedBooking);
    }

    @Override
    @Transactional
    public BookingResponseDto assignProviderToBooking(Long bookingId, Long providerId) throws ResourceNotFoundException, BadRequestException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        ServiceProvider provider = serviceProviderRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Service provider not found with id: " + providerId));

        if (!provider.isVerified()) {
            throw new BadRequestException("Cannot assign an unverified service provider.");
        }

        if (!provider.isAvailable()) {
            throw new BadRequestException("Selected service provider is currently unavailable.");
        }

        // Optional: Match skill category check
        String requiredSkill = booking.getServiceItem().getCategory().getName().toUpperCase();
        if (!provider.getPrimarySkill().equalsIgnoreCase(requiredSkill)) {
            throw new BadRequestException("Provider's skill (" + provider.getPrimarySkill() +
                    ") does not match service requirement (" + requiredSkill + ")");
        }

        booking.setServiceProvider(provider);
        booking.setStatus(BookingStatus.CONFIRMED); // Automatically confirm upon assignment

        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingResponseDto(updatedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getUserBookings(String userEmail) throws ResourceNotFoundException {
        User user = userRepository.findByEmail(userEmail);
        if(user == null){
            throw new ResourceNotFoundException("User not found with email: " + userEmail);
        }
        return bookingRepository.findByUser(user).stream()
                .map(this::mapToBookingResponseDto)
                .collect(Collectors.toList());
    }


    @Override
    @Transactional
    public BookingResponseDto cancelBooking(String userEmail, Long bookingId) throws BadRequestException, ResourceNotFoundException {
        User user = userRepository.findByEmail(userEmail);

        if(user == null){
            throw new ResourceNotFoundException("User not found with email: " + userEmail);
        }
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You are not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED || booking.getStatus() == BookingStatus.IN_PROGRESS) {
            throw new BadRequestException("Cannot cancel booking that is already " + booking.getStatus());
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingResponseDto(updatedBooking);
    }

    private BookingResponseDto mapToBookingResponseDto(Booking booking) {
        return BookingResponseDto.builder()
                .id(booking.getId())
                .serviceName(booking.getServiceItem().getName())
                .price(booking.getPrice())
                .scheduledTime(booking.getScheduledTime())
                .status(booking.getStatus().name())
                .streetAddress(booking.getAddress().getStreetAddress())
                .city(booking.getAddress().getCity())
                .notes(booking.getNotes())
                .createdAt(booking.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public BookingResponseDto autoAssignProvider(Long bookingId) throws BadRequestException, ResourceNotFoundException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Booking is already processed or cancelled.");
        }

        String requiredSkill = booking.getServiceItem().getCategory().getName();

        // Fetch optimal providers sorted by rating and experience automatically
        List<ServiceProvider> candidates = serviceProviderRepository.findOptimalProviders(requiredSkill, booking.getAddress().getCity());

        if (candidates.isEmpty()) {
            throw new BadRequestException("No available service providers found for skill: " + requiredSkill);
        }

        // Pick the top-ranked provider (index 0 has the highest rating and experience)
        ServiceProvider bestProvider = candidates.get(0);

        // Assign and confirm
        booking.setServiceProvider(bestProvider);
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingResponseDto(updatedBooking);
    }
}