import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { BookingService } from '../../services/booking.service';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';
import { User } from '../../models/user.model';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-admin-delivery-status',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent, FooterComponent],
  templateUrl: './admin-delivery-status.component.html',
  styleUrl: './admin-delivery-status.component.css',
})
export class AdminDeliveryStatusComponent implements OnInit {
  bookings: any[] = [];
  loading = true;
  updating: number | null = null;
  errorMessage = '';
  successMessage = '';
  currentUser: User | null = null;
  constructor(
    private bookingService: BookingService,
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.loadBookings();
    this.authService.currentUser$.subscribe((user) => {
      this.currentUser = user;
      if (!user || (user.role !== 'ADMIN' && user.role !== 'OFFICER')) {
        this.router.navigate(['/']);
      }
    });
  }

  loadBookings(): void {
    this.loading = true;
    this.bookingService.getAllBookingsForAdmin().subscribe({
      next: (response) => {
        if (response.success) {
          this.bookings = response.bookings
            .filter(
              (b: any) => b.status !== 'DELIVERED' && b.status !== 'CANCELLED'
            )
            .map((b: any) => ({ ...b, newStatus: b.status }));
        } else {
          this.errorMessage = response.message;
        }
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load bookings';
        this.loading = false;
      },
    });
  }

  updateStatus(booking: any): void {
    if (!this.canUpdateStatus(booking)) return;

    this.updating = booking.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.bookingService
      .updateBookingStatus(booking.id, booking.newStatus)
      .subscribe({
        next: (response) => {
          if (response.success) {
            booking.status = booking.newStatus;
            this.successMessage = `Booking #${booking.id} status updated to ${booking.newStatus}`;
          } else {
            this.errorMessage = response.message;
          }
          this.updating = null;
        },
        error: (error) => {
          this.errorMessage = error.error?.message || 'Failed to update status';
          this.updating = null;
        },
      });
  }

  isPaymentComplete(booking: any): boolean {
    return (
      booking.paymentStatus === 'PAID' || booking.paymentStatus === 'COMPLETED'
    );
  }

  canUpdateStatus(booking: any): boolean {
    return (
      this.isPaymentComplete(booking) &&
      booking.newStatus &&
      booking.newStatus !== booking.status
    );
  }

  getPaymentStatus(booking: any): string {
    return booking.paymentStatus || 'PENDING';
  }

  getPaymentStatusClass(booking: any): string {
    const status = this.getPaymentStatus(booking);
    return status === 'PAID' || status === 'COMPLETED' ? 'paid' : 'pending';
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }
}
