package com.studyroom.booking;

import com.studyroom.booking.model.Booker;
import com.studyroom.booking.model.Booking;
import com.studyroom.booking.model.Room;
import com.studyroom.booking.model.RoomFeatures;
import com.studyroom.booking.model.TimeSlot;
import com.studyroom.booking.policy.ActiveBookingLimitPolicy;
import com.studyroom.booking.policy.EligibilityPolicy;
import com.studyroom.booking.repository.BookingRepository;
import com.studyroom.booking.repository.InMemoryBookingRepository;
import com.studyroom.booking.service.AvailabilityService;
import com.studyroom.booking.service.BookingService;

import java.time.LocalDateTime;
import java.util.*;
//laying the gorunds works for tracing
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        List<Booking> activeSchedule = new ArrayList<>();
        BookingRepository repository = new InMemoryBookingRepository() {
            @Override
            public synchronized void save(Booking booking) {
                super.save(booking);
                activeSchedule.remove(booking);
                activeSchedule.add(booking);
            }
        };

        EligibilityPolicy policy = new ActiveBookingLimitPolicy(repository, 2);
        AvailabilityService availabilityService = new AvailabilityService(activeSchedule);
        BookingService bookingService = new BookingService(repository, availabilityService, policy);
        
    }
}
