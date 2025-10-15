import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class FeedbackService {
  private apiUrl = 'http://localhost:5000/api/feedback';

  constructor(private http: HttpClient, private authService: AuthService) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  submitFeedback(bookingId: number, description: string, rating: number): Observable<any> {
    const params = new URLSearchParams();
    params.set('bookingId', bookingId.toString());
    params.set('description', description);
    params.set('rating', rating.toString());
    
    return this.http.post(`${this.apiUrl}?${params.toString()}`, {}, { headers: this.getHeaders() });
  }

  getFeedbackByBooking(bookingId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/booking/${bookingId}`, { headers: this.getHeaders() });
  }

  getAllFeedbacks(): Observable<any> {
    return this.http.get(`${this.apiUrl}/all`, { headers: this.getHeaders() });
  }
}