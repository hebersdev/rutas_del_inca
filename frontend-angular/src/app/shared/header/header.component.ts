import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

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


  

currentTheme: 'light-theme' | 'dark-theme' = 'light-theme';
useSystemTheme = false;

ngOnInit(): void {
  if (this.useSystemTheme) {
    this.detectSystemTheme();
  } else {
    this.applyTheme();
  }
}

detectSystemTheme(): void {
  this.useSystemTheme = true;
  const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
  this.currentTheme = prefersDark ? 'dark-theme' : 'light-theme';
  this.applyTheme();
}

setLightTheme(): void {
  this.useSystemTheme = false;
  this.currentTheme = 'light-theme';
  this.applyTheme();
}

setDarkTheme(): void {
  this.useSystemTheme = false;
  this.currentTheme = 'dark-theme';
  this.applyTheme();
}

applyTheme(): void {
  document.body.classList.remove('light-theme', 'dark-theme');
  document.body.classList.add(this.currentTheme);
}


}
