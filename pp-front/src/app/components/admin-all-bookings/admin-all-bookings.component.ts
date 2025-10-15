import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { BookingService } from '../../services/booking.service';
import { Booking } from '../../models/booking.model';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';
import { AuthService } from '../../services/auth.service';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-admin-all-bookings',
  standalone: true,
  imports: [CommonModule, NavbarComponent, FooterComponent],
  templateUrl: './admin-all-bookings.component.html',
  styleUrl: './admin-all-bookings.component.css',
})
export class AdminAllBookingsComponent implements OnInit {
  bookings: Booking[] = [];
  loading = true;
  errorMessage = '';
  currentPage = 0;
  totalPages = 0;
  totalElements = 0;
  pageSize = 10;
  currentUser: User | null = null;
  constructor(
    private authService: AuthService,
    private bookingService: BookingService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$.subscribe((user) => {
      this.currentUser = user;
      if (!user || user.role !== 'ADMIN') {
        this.router.navigate(['/']);
      }
    });
    this.loadAllBookings();
  }

  loadAllBookings(page: number = 0): void {
    this.loading = true;
    this.bookingService.getAllBookingsForAdmin(page, this.pageSize).subscribe({
      next: (response) => {
        if (response.success) {
          this.bookings = response.bookings;
          this.currentPage = response.currentPage;
          this.totalPages = response.totalPages;
          this.totalElements = response.totalElements;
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

  onPageChange(page: number): void {
    this.loadAllBookings(page);
  }

  getPaginationArray(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i);
  }

  viewDetails(bookingId: number): void {
    this.router.navigate(['/admin/booking-details', bookingId]);
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString();
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }
}
