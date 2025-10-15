import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { BookingService } from '../../services/booking.service';
import { Booking } from '../../models/booking.model';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-track-bookings',
  standalone: true,
  imports: [CommonModule, NavbarComponent, FormsModule, FooterComponent],
  templateUrl:'./track-bookings.component.html',
  styleUrl: './track-bookings.component.css'
})
export class TrackBookingsComponent implements OnInit {
  bookings: Booking[] = [];
  loading = true;
  errorMessage = '';

  constructor(private bookingService: BookingService, private router: Router) {}

  ngOnInit(): void {
    this.loadBookings();
  }

  loadBookings(): void {
    this.loading = true;
    this.bookingService.getMyBookings().subscribe({
      next: (response) => {
        if (response.success) {
          // Filter out cancelled and delivered bookings
          this.bookings = response.bookings.filter((booking: Booking) => 
            booking.status !== 'CANCELLED' && booking.status !== 'DELIVERED'
          );
        } else {
          this.errorMessage = response.message;
        }
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load bookings';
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