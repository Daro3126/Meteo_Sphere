import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { RouterModule } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth-service/auth-service';


@Component({
  selector: 'app-header',
  imports: [RouterModule,
    MatToolbarModule,
    MatIconModule,
    MatButtonModule,
    FormsModule],
  templateUrl: './header.html',
  styleUrl: './header.scss'
})
export class Header {

    menuOpen = false;

  constructor(
    private router: Router,
    public auth: AuthService      
  ) {}

  navigateTo(path: string): void {
    this.router.navigate([path]);
    this.menuOpen = false;
  }

  toggleMenu(): void {
    this.menuOpen = !this.menuOpen;
  }
}