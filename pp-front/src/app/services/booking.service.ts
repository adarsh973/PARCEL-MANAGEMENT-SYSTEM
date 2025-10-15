import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Booking, BookingRequest } from '../models/booking.model';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class BookingService {
  private apiUrl = 'http://localhost:5000/api/bookings';

  constructor(private http: HttpClient, private authService: AuthService) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  createBooking(request: BookingRequest): Observable<any> {
    return this.http.post(this.apiUrl, request, { headers: this.getHeaders() });
  }

  getMyBookings(): Observable<any> {
    return this.http.get(`${this.apiUrl}/my-bookings`, { headers: this.getHeaders() });
  }

  getActiveBookings(): Observable<any> {
    return this.http.get(`${this.apiUrl}/my-bookings`, { headers: this.getHeaders() });
  }

  getDeliveredBookings(): Observable<any> {
    return this.http.get(`${this.apiUrl}/my-delivered-bookings`, { headers: this.getHeaders() });
  }

  getBookingsByStatus(status: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/my-bookings?status=${status}`, { headers: this.getHeaders() });
  }

  trackBooking(bookingId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/track/${bookingId}`, { headers: this.getHeaders() });
  }

  cancelBooking(bookingId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/${bookingId}/cancel`, {}, { headers: this.getHeaders() });
  }

  getBooking(bookingId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/${bookingId}`, { headers: this.getHeaders() });
  }

  updateBooking(bookingId: number, updateData: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/${bookingId}`, updateData, { headers: this.getHeaders() });
  }

  calculatePrice(deliveryType: string, packingPreference: string, weightInGrams: number): Observable<any> {
    const params = new URLSearchParams();
    params.set('deliveryType', deliveryType);
    params.set('packingPreference', packingPreference);
    params.set('weightInGrams', weightInGrams.toString());
    
    return this.http.get(`${this.apiUrl}/calculate-price?${params.toString()}`);
  }

  getAllBookingsForAdmin(page: number = 0, size: number = 10): Observable<any> {
    return this.http.get(`${this.apiUrl}/admin/all?page=${page}&size=${size}`, { headers: this.getHeaders() });
  }

  updateBookingStatus(bookingId: number, status: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/${bookingId}/status`, { status }, { headers: this.getHeaders() });
  }

  getBookingDetails(bookingId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/${bookingId}`, { headers: this.getHeaders() });
  }
}