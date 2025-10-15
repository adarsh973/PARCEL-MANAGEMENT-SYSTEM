import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { PaymentService } from '../../services/payment.service';
import { BookingService } from '../../services/booking.service';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent, FooterComponent],
  templateUrl: './payment.component.html',
  styleUrl: './payment.component.css',
})
export class PaymentComponent implements OnInit {
  bookingId: number = 0;
  totalAmount: number = 0;
  loading = true;
  processing = false;
  showConfirmation = false;
  paymentSuccess = false;
  errorMessage = '';
  bookingStatus = '';

  paymentData = {
    cardNumber: '',
    expiryDate: '',
    cvv: '',
    cardholderName: '',
  };

  paymentResult: any = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private paymentService: PaymentService,
    private bookingService: BookingService
  ) {}

  ngOnInit(): void {
    this.bookingId = Number(this.route.snapshot.paramMap.get('id'));
    this.loadBookingDetails();
  }

  loadBookingDetails(): void {
    this.bookingService.getBooking(this.bookingId).subscribe({
      next: (response) => {
        if (response.success) {
          this.totalAmount = response.booking.serviceCost;
          this.bookingStatus =
            response.booking.paymentStatus || response.booking.status;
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

  processPayment(): void {
    if (this.validateCard()) {
      this.showConfirmation = true;
      this.errorMessage = '';
    }
  }

  validateCard(): boolean {
    const currentDate = new Date();
    const currentYear = currentDate.getFullYear() % 100;
    const currentMonth = currentDate.getMonth() + 1;

    const [month, year] = this.paymentData.expiryDate.split('/').map(Number);

    if (year < currentYear || (year === currentYear && month < currentMonth)) {
      this.errorMessage = 'Card has expired';
      return false;
    }

    return true;
  }

  confirmPayment(): void {
    this.processing = true;
    this.errorMessage = '';

    const paymentRequest = {
      bookingId: this.bookingId,
      cardNumber: this.paymentData.cardNumber,
      expiryDate: this.paymentData.expiryDate,
      cvv: this.paymentData.cvv,
      cardholderName: this.paymentData.cardholderName,
    };

    this.paymentService.processPayment(paymentRequest).subscribe({
      next: (response) => {
        if (response.success) {
          this.paymentResult = response;
          this.paymentSuccess = true;
          this.showConfirmation = false;
        } else {
          this.errorMessage = response.message;
          this.showConfirmation = false;
        }
        this.processing = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Payment failed';
        this.showConfirmation = false;
        this.processing = false;
      },
    });
  }

  cancelConfirmation(): void {
    this.showConfirmation = false;
  }

  downloadReceipt(): void {
    this.generateReceiptPDF();
  }

  private generateReceiptPDF(): void {
    const receiptContent = this.createReceiptHTML();

    // Create a new window for printing
    const printWindow = window.open('', '_blank');
    if (printWindow) {
      printWindow.document.write(receiptContent);
      printWindow.document.close();

      // Auto-print and close
      printWindow.onload = () => {
        printWindow.print();
        setTimeout(() => printWindow.close(), 1000);
      };
    }
  }

  private createReceiptHTML(): string {
    const currentDate = new Date().toLocaleString();

    return `
      <!DOCTYPE html>
      <html>
      <head>
        <title>Payment Receipt</title>
        <style>
          body { font-family: Arial, sans-serif; margin: 20px; }
          .header { text-align: center; border-bottom: 2px solid #333; padding-bottom: 10px; margin-bottom: 20px; }
          .section { margin-bottom: 15px; }
          .row { display: flex; justify-content: space-between; margin: 5px 0; }
          .label { font-weight: bold; }
          .total { border-top: 1px solid #333; padding-top: 10px; font-size: 1.2em; font-weight: bold; }
          @media print { body { margin: 0; } }
        </style>
      </head>
      <body>
        <div class="header">
          <h1>PARCEL PRO</h1>
          <h2>Payment Receipt</h2>
        </div>
        
        <div class="section">
          <h3>Payment Details</h3>
          <div class="row"><span class="label">Payment ID:</span> <span>${this.paymentResult.paymentId}</span></div>
          <div class="row"><span class="label">Transaction ID:</span> <span>${this.paymentResult.transactionId}</span></div>
          <div class="row"><span class="label">Payment Date:</span> <span>${currentDate}</span></div>
          <div class="row"><span class="label">Status:</span> <span>${this.paymentResult.status}</span></div>
        </div>
        
        <div class="section">
          <h3>Booking Details</h3>
          <div class="row"><span class="label">Booking ID:</span> <span>${this.paymentResult.bookingId}</span></div>
          <div class="row"><span class="label">Service:</span> <span>Parcel Delivery</span></div>
        </div>
        
        <div class="section">
          <h3>Amount Details</h3>
          <div class="row total"><span class="label">Total Paid:</span> <span>₹${this.paymentResult.amount}</span></div>
        </div>
        
        <div class="section" style="margin-top: 30px; text-align: center; font-size: 0.9em; color: #666;">
          <p>Thank you for using Parcel Pro!</p>
          <p>For support, contact us at support@parcelpro.com</p>
        </div>
      </body>
      </html>
    `;
  }

  goBack(): void {
    this.router.navigate(['/create-booking']);
  }

  canMakePayment(): boolean {
    return (
      this.bookingStatus !== 'PAID' &&
      this.bookingStatus !== 'CANCELLED' &&
      this.bookingStatus !== 'DELIVERED'
    );
  }

  goToDashboard(): void {
    this.router.navigate(['/dashboard']);
  }
}
