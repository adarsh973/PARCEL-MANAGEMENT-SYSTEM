import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FeedbackService } from '../../services/feedback.service';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';
import { User } from '../../models/user.model';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-admin-feedbacks',
  standalone: true,
  imports: [CommonModule, NavbarComponent, FooterComponent],
  templateUrl: './admin-feedbacks.component.html',
  styleUrl: './admin-feedbacks.component.css',
})
export class AdminFeedbacksComponent implements OnInit {
  feedbacks: any[] = [];
  loading = true;
  errorMessage = '';
  currentUser: User | null = null;

  constructor(
    private feedbackService: FeedbackService,
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$.subscribe((user) => {
      this.currentUser = user;
      if (!user || user.role !== 'ADMIN') {
        this.router.navigate(['/']);
      }
    });
    this.loadAllFeedbacks();
  }

  loadAllFeedbacks(): void {
    this.loading = true;
    this.feedbackService.getAllFeedbacks().subscribe({
      next: (response) => {
        if (response.success) {
          this.feedbacks = response.feedbacks;
        } else {
          this.errorMessage = response.message;
        }
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load feedbacks';
        this.loading = false;
      },
    });
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString();
  }

  getAverageRating(): string {
    if (this.feedbacks.length === 0) return '0.0';
    const total = this.feedbacks.reduce((sum, f) => sum + f.rating, 0);
    return (total / this.feedbacks.length).toFixed(1);
  }

  getPositiveCount(): number {
    return this.feedbacks.filter((f) => f.rating >= 4).length;
  }

  getStars(rating: number): string[] {
    const stars = [];
    for (let i = 1; i <= 5; i++) {
      stars.push(i <= rating ? 'filled' : 'empty');
    }
    return stars;
  }

  getSentiment(rating: number): string {
    if (rating >= 4) return 'Positive';
    if (rating >= 3) return 'Neutral';
    return 'Negative';
  }

  getSentimentClass(rating: number): string {
    if (rating >= 4) return 'positive';
    if (rating >= 3) return 'neutral';
    return 'negative';
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }
}
