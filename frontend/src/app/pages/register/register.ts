import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth-service/auth-service';
import { FormsModule } from '@angular/forms';
import { ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'app-register',
  imports: [FormsModule, CommonModule],
  templateUrl: './register.html',
  styleUrl: './register.scss'
})
export class Register {
  
  user = {
    nom: '',
    prenom: '',
    mail: '',
    motDePasse: '',
    confirmMotDePasse: ''
  };

  // Variables pour le toast
  toastMessage: string = '';
  toastVisible: boolean = false;
  toastType: 'success' | 'error' = 'success';

  constructor(
    private authService: AuthService,
    private router: Router,
    private cd: ChangeDetectorRef
  ) {}

  // Vérifie si le mot de passe et sa confirmation correspondent
  passwordsMatch(): boolean {
    return this.user.motDePasse === this.user.confirmMotDePasse;
  }

  // Affichage du toast
  showToast(message: string, type: 'success' | 'error' = 'success', duration: number = 3000) {
    this.toastMessage = message;
    this.toastType = type;
    this.toastVisible = true;
    this.cd.detectChanges(); // Forcer Angular à mettre à jour la vue

    setTimeout(() => {
      this.toastVisible = false;
      this.toastMessage = '';
    }, duration);
  }

  // Soumission du formulaire
  onSubmit(): void {
    if (!this.passwordsMatch()) {
      this.showToast("Les mots de passe ne correspondent pas !", 'error');
      return;
    }

    this.authService.register(this.user).subscribe({
      next: (token: string) => {
        localStorage.setItem('token', token);
        this.showToast("Compte créé avec succès !", 'success');

        // Redirection après la durée du toast
        setTimeout(() => {
          this.router.navigate(['']);
        }, 2000);
      },
      error: (err) => {
        console.error("Erreur lors de l'inscription :", err);
        this.showToast("Erreur lors de l'inscription. Vérifiez vos informations.", 'error');
      }
    });
  }

  // Redirection vers login
  goToLogin(): void {
    this.router.navigate(['']);
  }
}