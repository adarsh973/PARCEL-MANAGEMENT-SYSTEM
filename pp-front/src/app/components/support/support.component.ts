import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NavbarComponent } from '../shared/navbar.component';
import { FooterComponent } from '../shared/footer.component';

@Component({
  selector: 'app-support',
  standalone: true,
  imports: [CommonModule, NavbarComponent, FooterComponent],
  templateUrl:'./support.component.html',
  styleUrl: './support.component.css',
})
export class SupportComponent {}
