import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class ThemeService {
  currentTheme: 'light-theme' | 'dark-theme' = 'light-theme';
  useSystemTheme = false;

  constructor() {
    this.loadTheme(); // Al iniciar, carga el tema guardado
  }

  loadTheme(): void {
    const savedTheme = localStorage.getItem('theme');
    if (savedTheme) {
      this.setTheme(savedTheme as 'light-theme' | 'dark-theme');
    } else if (this.useSystemTheme) {
      this.detectSystemTheme();
    } else {
      this.applyTheme();
    }
  }

  detectSystemTheme(): void {
    this.useSystemTheme = true;
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    this.currentTheme = prefersDark ? 'dark-theme' : 'light-theme';
    localStorage.setItem('theme', this.currentTheme);
    this.applyTheme();
  }

  setTheme(theme: 'light-theme' | 'dark-theme'): void {
    this.useSystemTheme = false;
    this.currentTheme = theme;
    localStorage.setItem('theme', this.currentTheme);
    this.applyTheme();
  }

  applyTheme(): void {
    document.body.classList.remove('light-theme', 'dark-theme');
    document.body.classList.add(this.currentTheme);
  }
}
