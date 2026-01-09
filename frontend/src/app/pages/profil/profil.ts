import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth-service/auth-service';
import { ApiService } from '../../services/api-service/api-service';
import { Utilisateur } from '../../models/utilisateur/utilisateur.model';

@Component({
  selector: 'app-profil',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profil.html',
  styleUrls: ['./profil.scss']
})
export class ProfilComponent implements OnInit {

  user: Utilisateur | null = null;

  editUser: Utilisateur = {
    id_utilisateur: 0,
    nom: '',
    prenom: '',
    mail: '',
    role_utilisateur: ''
  };

  editMode: boolean = false;

  constructor(
    private router: Router,
    private authService: AuthService,
    private apiService: ApiService
  ) {}

  ngOnInit(): void {
    this.apiService.getMe().subscribe({
      next: (data: Utilisateur) => {
        this.user = data;
        this.editUser = { ...data };
      },
      error: () => this.router.navigate(['/login'])
    });
  }

  logout(): void {
    localStorage.removeItem('token');
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  enableEdit(): void {
    if (this.user) {
      this.editUser = { ...this.user };
      this.editMode = true;
    }
  }

  disableEdit(): void {
    this.editMode = false;
    if (this.user) this.editUser = { ...this.user };
  }

  updateUser(): void {
    this.apiService.updateMe(this.editUser).subscribe({
      next: (updatedUser: Utilisateur) => {
        this.user = updatedUser;
        this.editMode = false;
      }
    });
  }
}
