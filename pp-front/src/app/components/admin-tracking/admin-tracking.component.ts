import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { BookingService } from '../../services/booking.service';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';
import { User } from '../../models/user.model';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-admin-tracking',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent, FooterComponent],
  templateUrl: './admin-tracking.component.html',
  styleUrl: './admin-tracking.component.css',
})
export class AdminTrackingComponent {
  bookingId: number | null = null;
  loading = false;
  errorMessage = '';
  trackingResult: any = null;
  currentUser: User | null = null;
  constructor(
    private authService: AuthService,
    private bookingService: BookingService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$.subscribe((user) => {
      this.currentUser = user;
      if (!user || (user.role !== 'ADMIN' && user.role !== 'OFFICER')) {
        this.router.navigate(['/']);
      }
    });
  }

  trackBooking(): void {
    if (!this.bookingId) return;

    this.loading = true;
    this.errorMessage = '';
    this.trackingResult = null;

    this.bookingService.trackBooking(this.bookingId).subscribe({
      next: (response) => {
        if (response.success) {
          this.trackingResult = response.tracking;
        } else {
          this.errorMessage = response.message;
        }
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to track booking';
        this.loading = false;
      },
    });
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
