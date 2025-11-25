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
  isMenuOpen = false;
  private focusInsideProfile = false;
  private closeMenuTimeout: any = null;
  private lastInteractionWasTouch = false;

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
    if (this.lastInteractionWasTouch) return;
    
    if (this.closeMenuTimeout) {
      clearTimeout(this.closeMenuTimeout);
      this.closeMenuTimeout = null;
    }
    this.isProfileMenuOpen = true;
  }

  closeProfileMenu() {

    if (this.lastInteractionWasTouch) return;
    
    this.closeMenuTimeout = setTimeout(() => {
      this.isProfileMenuOpen = false;
      this.focusInsideProfile = false;
    }, 100);
  }

  toggleProfileMenu() {
    if (this.closeMenuTimeout) {
      clearTimeout(this.closeMenuTimeout);
      this.closeMenuTimeout = null;
    }
    this.isProfileMenuOpen = !this.isProfileMenuOpen;
  }

  onTouchStart(event: TouchEvent) {
    this.lastInteractionWasTouch = true;
    
    event.preventDefault();
    
    this.toggleProfileMenu();
    
    setTimeout(() => {
      this.lastInteractionWasTouch = false;
    }, 1000);
  }

  onProfileClick(event: MouseEvent) {
    if (this.lastInteractionWasTouch) {
      event.preventDefault();
      return;
    }
    
    this.toggleProfileMenu();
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
    if (this.closeMenuTimeout) {
      clearTimeout(this.closeMenuTimeout);
      this.closeMenuTimeout = null;
    }
    
    this.isAppearanceMenuOpen = isOpen;
  }

  toggleMenu() {
    this.isMenuOpen = !this.isMenuOpen;
  }
}