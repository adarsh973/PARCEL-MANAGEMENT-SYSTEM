import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private apiUrl = 'http://localhost:5000/api/payments';

  constructor(private http: HttpClient, private authService: AuthService) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  processPayment(paymentRequest: any): Observable<any> {
    return this.http.post(this.apiUrl, paymentRequest, { headers: this.getHeaders() });
  }

  getPaymentByBooking(bookingId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/booking/${bookingId}`, { headers: this.getHeaders() });
  }
}