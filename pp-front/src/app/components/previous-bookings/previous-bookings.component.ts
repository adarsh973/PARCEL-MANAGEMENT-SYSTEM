import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { BookingService } from '../../services/booking.service';
import { Booking } from '../../models/booking.model';
import { NavbarComponent } from '../shared/navbar.component';

@Component({
  selector: 'app-previous-bookings',
  standalone: true,
  imports: [CommonModule, NavbarComponent],
  templateUrl:'./previous-bookings.component.html',
  styleUrl: './previous-bookings.component.css'
})
export class PreviousBookingsComponent implements OnInit {
  bookings: Booking[] = [];
  loading = true;
  errorMessage = '';

  constructor(private bookingService: BookingService, private router: Router) {}

  ngOnInit(): void {
    this.loadPreviousBookings();
  }

  loadPreviousBookings(): void {
    this.loading = true;
    this.bookingService.getDeliveredBookings().subscribe({
      next: (response) => {
        if (response.success) {
          this.bookings = response.bookings;
        } else {
          this.errorMessage = response.message;
        }
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load previous bookings';
        this.loading = false;
      }
    });
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString();
  }

  viewDetails(bookingId: number): void {
    this.router.navigate(['/booking-details', bookingId]);
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }
}