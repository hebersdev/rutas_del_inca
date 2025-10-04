import { Component } from '@angular/core';
import { ThemeService } from '../../../../core/services/theme.service';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-panel-admin',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './panel-admin.component.html',
  styleUrl: './panel-admin.component.css'
})
export class PanelAdminComponent {
  
  
  isCollapsed = false;
  toggleSidebar() {
    this.isCollapsed = !this.isCollapsed;
  }

  constructor(public themeService: ThemeService) {}
  
    
}
