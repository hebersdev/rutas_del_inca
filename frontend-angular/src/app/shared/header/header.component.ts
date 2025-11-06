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
    return this.authService.getFirstName();
  }

  getFullName(): string {
    return this.authService.getFullName();
  }

  isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  isTrabajador(): boolean {
    return this.authService.isTrabajador();
  }

  isUsuario(): boolean {
    return this.authService.isUsuario();
  }

  isLoggedIn(): boolean {
    return this.authService.isAuthenticated();
  }

  logout() {
    this.authService.logout();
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