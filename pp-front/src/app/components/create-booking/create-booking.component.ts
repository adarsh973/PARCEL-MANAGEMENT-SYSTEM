import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { BookingService } from '../../services/booking.service';
import { BookingRequest } from '../../models/booking.model';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';

@Component({
  selector: 'app-create-booking',
  standalone: true,
  imports: [CommonModule, FormsModule, NavbarComponent, FooterComponent],
  templateUrl: './create-booking.component.html',
  styleUrl: './create-booking.component.css',
})
export class CreateBookingComponent {
  bookingData: BookingRequest = {
    receiverName: '',
    receiverAddress: '',
    receiverPin: '',
    receiverContact: '',
    parcelDescription: '',
    weightInGrams: 0,
    deliveryType: '',
    packingPreference: '',
    pickupTime: '',
    dropoffTime: '',
  };

  loading = false;
  errorMessage = '';
  bookingCreated = false;
  createdBooking: any = null;

  priceCalculated = false;
  calculatingPrice = false;
  priceBreakdown = {
    deliveryCost: 0,
    packingCost: 0,
    weightCost: 0,
    baseRate: 0,
    tax: 0,
    totalCost: 0,
  };
  private priceCalculationTimeout: any;

  constructor(private bookingService: BookingService, private router: Router) {}

  calculatePrice(): void {
    if (this.priceCalculationTimeout) {
      clearTimeout(this.priceCalculationTimeout);
    }

    this.priceCalculationTimeout = setTimeout(() => {
      this.performPriceCalculation();
    }, 500);
  }

  private performPriceCalculation(): void {
    if (
      this.bookingData.deliveryType &&
      this.bookingData.packingPreference &&
      this.bookingData.weightInGrams > 0
    ) {
      this.calculatingPrice = true;
      this.priceCalculated = false;

      this.bookingService
        .calculatePrice(
          this.bookingData.deliveryType,
          this.bookingData.packingPreference,
          this.bookingData.weightInGrams
        )
        .subscribe({
          next: (response) => {
            if (response.success) {
              const pb = response.priceBreakdown;
              this.priceBreakdown = {
                deliveryCost: pb.deliveryCost,
                packingCost: pb.packingCost,
                weightCost: pb.weightCost,
                baseRate: pb.baseRate,
                tax: pb.tax,
                totalCost: pb.totalCost,
              };
              this.priceCalculated = true;
            }
            this.calculatingPrice = false;
          },
          error: () => {
            this.priceCalculated = false;
            this.calculatingPrice = false;
          },
        });
    } else {
      this.priceCalculated = false;
      this.calculatingPrice = false;
    }
  }

  onSubmit(): void {
    this.loading = true;
    this.errorMessage = '';

    this.bookingService.createBooking(this.bookingData).subscribe({
      next: (response) => {
        if (response.success) {
          this.bookingCreated = true;
          this.createdBooking = response;
        } else {
          this.errorMessage = response.message;
        }
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Booking creation failed';
        this.loading = false;
      },
    });
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }

  goToDashboard(): void {
    this.router.navigate(['/dashboard']);
  }

  goToPayment(): void {
    this.router.navigate(['/payment', this.createdBooking.bookingId]);
  }
}
