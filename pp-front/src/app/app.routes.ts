import { Routes } from '@angular/router';
import { LandingComponent } from './components/landing/landing.component';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { AdminDashboardComponent } from './components/admin-dashboard/admin-dashboard.component';
import { CreateBookingComponent } from './components/create-booking/create-booking.component';
import { TrackBookingsComponent } from './components/track-bookings/track-bookings.component';
import { BookingDetailsComponent } from './components/booking-details/booking-details.component';
import { PaymentComponent } from './components/payment/payment.component';
import { PreviousBookingsComponent } from './components/previous-bookings/previous-bookings.component';
import { CancelledBookingsComponent } from './components/cancelled-bookings/cancelled-bookings.component';
import { AdminAllBookingsComponent } from './components/admin-all-bookings/admin-all-bookings.component';
import { AdminFeedbacksComponent } from './components/admin-feedbacks/admin-feedbacks.component';
import { AdminTrackingComponent } from './components/admin-tracking/admin-tracking.component';
import { AdminDeliveryStatusComponent } from './components/admin-delivery-status/admin-delivery-status.component';
import { AdminBookingDetailsComponent } from './components/admin-bookings-details/admin-booking-details.component';
import { SupportComponent } from './components/support/support.component';
import { OfficerDashboardComponent } from './components/officer-dashboard/officer-dashboard.component';

export const routes: Routes = [
  { path: '', component: LandingComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'admin-dashboard', component: AdminDashboardComponent },
  { path: 'officer-dashboard', component: OfficerDashboardComponent },
  { path: 'create-booking', component: CreateBookingComponent },
  { path: 'track-bookings', component: TrackBookingsComponent },
  { path: 'previous-bookings', component: PreviousBookingsComponent },
  { path: 'cancelled-bookings', component: CancelledBookingsComponent },
  { path: 'admin/all-bookings', component: AdminAllBookingsComponent },
  { path: 'admin/feedbacks', component: AdminFeedbacksComponent },
  { path: 'admin/tracking', component: AdminTrackingComponent },
  { path: 'admin/delivery-status', component: AdminDeliveryStatusComponent },
  {
    path: 'admin/booking-details/:id',
    component: AdminBookingDetailsComponent,
  },
  { path: 'booking-details/:id', component: BookingDetailsComponent },
  { path: 'payment/:id', component: PaymentComponent },
  { path: 'support', component: SupportComponent },
  { path: '**', redirectTo: '/' },
];
