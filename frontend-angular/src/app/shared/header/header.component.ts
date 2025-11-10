import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ThemeService } from '../../core/services/theme.service';
import { AuthService } from '../../features/auth/auth.service';

@Component({
  selector: 'app-header',
  imports: [CommonModule, RouterLink],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent {

  isProfileMenuOpen = false;
  isAppearanceMenuOpen = false;
  private focusInsideProfile = false;

  constructor(
    public themeService: ThemeService,
    public authService: AuthService
  ) {}

  getFirstName(): string {
    return this.authService.obtenerPrimerNombre();
  }

  getFullName(): string {
    return this.authService.obtenerNombreCompleto();
  }

  isAdmin(): boolean {
    return this.authService.esAdministrador();
  }

  isTrabajador(): boolean {
    return this.authService.esTrabajador();
  }

  isUsuario(): boolean {
    return this.authService.esUsuario();
  }

  isLoggedIn(): boolean {
    return this.authService.estaAutenticado();
  }

  logout() {
    this.authService.cerrarSesion();
    window.location.href = '/login';
  }

  openProfileMenu() {
    this.isProfileMenuOpen = true;
  }

  closeProfileMenuIfNeeded() {
    if (!this.focusInsideProfile) {
      this.isProfileMenuOpen = false;
    }
  }

  onFocusInProfile() {
    this.focusInsideProfile = true;
    this.openProfileMenu();
  }

  onFocusOutProfile() {
    this.focusInsideProfile = false;
    this.closeProfileMenuIfNeeded();
  }

  toggleAppearanceMenu(isOpen: boolean) {
    this.isAppearanceMenuOpen = isOpen;
  }  
}