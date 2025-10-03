import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ThemeService } from '../../core/services/theme.service';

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


  

   constructor(public themeService: ThemeService) {}


}
