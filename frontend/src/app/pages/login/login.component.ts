import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth-service/auth-service';




@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  
  mail: string = '';
  motDePasse: string = '';

  // Toast
  toastMessage: string = '';
  toastType: 'success' | 'error' = 'success';
  toastVisible: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private cd: ChangeDetectorRef
  ) {}

  showToast(message: string, type: 'success' | 'error' = 'success', duration: number = 3000) {
    this.toastMessage = message;
    this.toastType = type;
    this.toastVisible = true;
    this.cd.detectChanges();

    setTimeout(() => {
      this.toastVisible = false;
      this.toastMessage = '';
    }, duration);
  }

  onSubmit() {
    if (!this.mail || !this.motDePasse) {
      this.showToast("Veuillez remplir tous les champs.", "error");
      return;
    }

    this.authService.login(this.mail, this.motDePasse).subscribe({
      next: (res: any) => {
        console.log("Réponse login:", res);

        const token = res.token || res; 

        if (token) {
          localStorage.setItem('token', token);
          this.showToast("Connexion réussie !", "success");

          // Redirection vers le layout privé
          setTimeout(() => {
            this.router.navigate(['/home']); 

            
            
          }, 1500);
        } else {
          this.showToast("Erreur lors de la connexion.", "error");
        }
      },
      error: (err) => {
        console.error("Erreur login :", err);
        const msg = err.error?.message || "E-mail ou mot de passe incorrect.";
        this.showToast(msg, "error");
      }
    });
  }

  goToRegister() {
    this.router.navigate(['/register']);
  }
}