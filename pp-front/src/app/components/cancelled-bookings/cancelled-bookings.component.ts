import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { BookingService } from '../../services/booking.service';
import { Booking } from '../../models/booking.model';
import { NavbarComponent } from '../shared/navbar.component';

@Component({
  selector: 'app-cancelled-bookings',
  standalone: true,
  imports: [CommonModule, NavbarComponent],
  templateUrl:'./cancelled-bookings.component.html',
  styleUrl: './cancelled-bookings.component.css'
})
export class CancelledBookingsComponent implements OnInit {
  bookings: Booking[] = [];
  loading = true;
  errorMessage = '';

  constructor(
    private bookingService: BookingService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCancelledBookings();
  }

  loadCancelledBookings(): void {
    this.loading = true;
    this.bookingService.getBookingsByStatus('CANCELLED').subscribe({
      next: (response) => {
        if (response.success) {
          this.bookings = response.bookings;
        } else {
          this.errorMessage = response.message;
        }
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load cancelled bookings';
        this.loading = false;
      }
    });
  }

  viewDetails(bookingId: number): void {
    this.router.navigate(['/booking-details', bookingId]);
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString();
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }
}