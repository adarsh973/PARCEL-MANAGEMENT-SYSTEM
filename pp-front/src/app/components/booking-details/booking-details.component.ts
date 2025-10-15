import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { BookingService } from '../../services/booking.service';
import { FeedbackService } from '../../services/feedback.service';
import { PaymentService } from '../../services/payment.service';
import { Booking } from '../../models/booking.model';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';

@Component({
  selector: 'app-booking-details',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent, FooterComponent],
  templateUrl: './booking-details.component.html',
  styleUrl: './booking-details.component.css',
})
export class BookingDetailsComponent implements OnInit {
  booking: Booking | null = null;
  originalBooking: Booking | null = null;
  loading = true;
  editMode = false;
  saving = false;
  errorMessage = '';
  successMessage = '';
  bookingId: number = 0;

  showFeedbackForm = false;
  submittingFeedback = false;
  existingFeedback: any = null;
  feedbackData = {
    rating: '',
    description: '',
  };
  cancelling = false;
  payment: any = null;
  paymentLoading = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private bookingService: BookingService,
    private feedbackService: FeedbackService,
    private paymentService: PaymentService
  ) {}

  ngOnInit(): void {
    this.bookingId = Number(this.route.snapshot.paramMap.get('id'));
    this.loadBookingDetails();
  }

  loadBookingDetails(): void {
    this.loading = true;
    this.bookingService.getBooking(this.bookingId).subscribe({
      next: (response) => {
        if (response.success) {
          this.booking = response.booking;
          this.originalBooking = { ...response.booking };
          if (this?.booking?.status === 'DELIVERED') {
            this.loadFeedback();
          }
          if (this?.booking?.status !== 'CANCELLED') {
            this.loadPayment();
          }
        } else {
          this.errorMessage = response.message;
        }
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Failed to load booking details';
        this.loading = false;
      },
    });
  }

  canEdit(): boolean {
    return (
      this.booking?.status === 'NEW' || this.booking?.status === 'SCHEDULED'
    );
  }

  canCancelBooking(): boolean {
    return (
      this.booking?.status !== 'DELIVERED' &&
      this.booking?.status !== 'CANCELLED'
    );
  }

  toggleEdit(): void {
    this.editMode = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  cancelEdit(): void {
    this.booking = { ...this.originalBooking! };
    this.editMode = false;
    this.errorMessage = '';
    this.successMessage = '';
  }

  saveChanges(): void {
    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';

    const updateData = {
      receiverName: this.booking!.receiverName,
      receiverAddress: this.booking!.receiverAddress,
      receiverPin: this.booking!.receiverPin,
      receiverContact: this.booking!.receiverContact,
      parcelDescription: this.booking!.parcelDescription,
    };

    this.bookingService.updateBooking(this.bookingId, updateData).subscribe({
      next: (response) => {
        if (response.success) {
          this.originalBooking = { ...this.booking! };
          this.editMode = false;
          this.successMessage = 'Booking details updated successfully';
        } else {
          this.errorMessage = response.message;
        }
        this.saving = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to update booking';
        this.saving = false;
      },
    });
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString();
  }

  formatDateTime(dateString: string): string {
    return new Date(dateString).toLocaleString();
  }

  loadFeedback(): void {
    this.feedbackService.getFeedbackByBooking(this.bookingId).subscribe({
      next: (response) => {
        if (response.success && response.feedback) {
          this.existingFeedback = response.feedback;
        }
      },
      error: () => {},
    });
  }

  submitFeedback(): void {
    this.submittingFeedback = true;
    this.errorMessage = '';

    this.feedbackService
      .submitFeedback(
        this.bookingId,
        this.feedbackData.description,
        Number(this.feedbackData.rating)
      )
      .subscribe({
        next: (response) => {
          if (response.success) {
            this.existingFeedback = response.feedback;
            this.showFeedbackForm = false;
            this.successMessage = 'Feedback submitted successfully';
          } else {
            this.errorMessage = response.message;
          }
          this.submittingFeedback = false;
        },
        error: (error) => {
          this.errorMessage =
            error.error?.message || 'Failed to submit feedback';
          this.submittingFeedback = false;
        },
      });
  }

  cancelFeedback(): void {
    this.showFeedbackForm = false;
    this.feedbackData = { rating: '', description: '' };
  }

  cancelBooking(): void {
    if (confirm('Are you sure you want to cancel this booking?')) {
      this.cancelling = true;
      this.errorMessage = '';

      this.bookingService.cancelBooking(this.bookingId).subscribe({
        next: (response) => {
          if (response.success) {
            this.booking!.status = 'CANCELLED';
            this.successMessage = response.message;
          } else {
            this.errorMessage = response.message;
          }
          this.cancelling = false;
        },
        error: (error) => {
          this.errorMessage =
            error.error?.message || 'Failed to cancel booking';
          this.cancelling = false;
        },
      });
    }
  }

  loadPayment(): void {
    this.paymentLoading = true;
    this.paymentService.getPaymentByBooking(this.bookingId).subscribe({
      next: (response: any) => {
        if (response.success) {
          this.payment = response.payment;
        }
        this.paymentLoading = false;
      },
      error: () => {
        this.paymentLoading = false;
      },
    });
  }

  printInvoice(): void {
    window.print();
  }

  goToPayment(): void {
    this.router.navigate(['/payment', this.bookingId]);
  }

  goBack(): void {
    this.router.navigate(['/track-bookings']);
  }
}
