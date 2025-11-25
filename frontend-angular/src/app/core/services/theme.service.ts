import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class ThemeService {
  currentTheme: 'light-theme' | 'dark-theme' = 'light-theme';
  useSystemTheme = false;

  constructor() {
    this.loadTheme();
  }

  loadTheme(): void {
    const useSystem = localStorage.getItem('useSystemTheme');
    
    if (useSystem === 'true') {
      this.detectSystemTheme();
    } else {
      const savedTheme = localStorage.getItem('theme');
      if (savedTheme) {
        this.currentTheme = savedTheme as 'light-theme' | 'dark-theme';
        this.useSystemTheme = false;
      }
      this.applyTheme();
    }
  }

  detectSystemTheme(): void {
    this.useSystemTheme = true;
    localStorage.setItem('useSystemTheme', 'true');
    localStorage.removeItem('theme');
    
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    this.currentTheme = prefersDark ? 'dark-theme' : 'light-theme';
    this.applyTheme();
  }

  setTheme(theme: 'light-theme' | 'dark-theme'): void {
    this.useSystemTheme = false;
    this.currentTheme = theme;
    localStorage.setItem('theme', this.currentTheme);
    localStorage.setItem('useSystemTheme', 'false');
    this.applyTheme();
  }
  

  applyTheme(): void {
    document.body.classList.remove('light-theme', 'dark-theme');
    document.body.classList.add(this.currentTheme);
  }
}

