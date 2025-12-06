import { Component, OnInit } from '@angular/core';
import { BoletoService } from '../../../core/services/boleto.service';
import { CommonModule } from '@angular/common';
import { HeaderComponent } from '../../../shared/header/header.component';
import { FooterComponent} from '../../../shared/footer/footer.component';
import { FormsModule } from '@angular/forms';
import { CategoriaLugar } from '../../../models/categoriaLugar';

@Component({
  selector: 'app-mis-boletos',
  standalone: true,
  imports: [CommonModule, HeaderComponent, FooterComponent, FormsModule],
  templateUrl: './mis-boletos.component.html',
  styleUrls: ['./mis-boletos.component.css']
})
export class MisBoletosComponent implements OnInit {

  tickets: any[] = [];
  filteredTickets: any[] = [];

  availableCategories: string[] = Object.values(CategoriaLugar);
  selectedCategories: string[] = [];

  showCategoryFilter: boolean = false;
  searchTerm: string = '';

  constructor(private ticketService: BoletoService) {}

  ngOnInit(): void {
    this.ticketService.ObtenerMisBoletos().subscribe(data => {
      const now = new Date();
      const thirtyDaysAgo = new Date(now.getTime() - (30 * 24 * 60 * 60 * 1000));
      
      this.tickets = data
        .filter(ticket => {
          const ticketDate = new Date(ticket.fechaBoleto);
          return ticketDate >= thirtyDaysAgo;
        })
        .map(ticket => ({
          ...ticket,
          isExpired: new Date(ticket.fechaBoleto) < now
        }))
        .sort((a, b) => {
          const purchaseDateA = a.fechaPago ? new Date(a.fechaPago).getTime() : 0;
          const purchaseDateB = b.fechaPago ? new Date(b.fechaPago).getTime() : 0;
          return purchaseDateB - purchaseDateA;
        });

      this.filteredTickets = [...this.tickets];
    });
  }

  formatLanguage(language: string): string {
    if (!language) return 'No especificado';
    
    const languageMap: { [key: string]: string } = {
      'ESPANOL': 'Español',
      'INGLES': 'Inglés',
      'FRANCES': 'Francés',
      'JAPONES': 'Japonés',
      'PORTUGUES': 'Portugués'
    };
    
    return languageMap[language.toUpperCase()] || language.charAt(0).toUpperCase() + language.slice(1).toLowerCase();
  }

  formatCategory(category: string): string {
    if (!category) return 'No especificado';
    return category.charAt(0).toUpperCase() + category.slice(1).toLowerCase();
  }

  toggleFilter(): void {
    this.showCategoryFilter = !this.showCategoryFilter;
  }

  selectCategory(category: string): void {
    if (this.selectedCategories.includes(category)) {
      this.selectedCategories = this.selectedCategories.filter(c => c !== category);
    } else {
      this.selectedCategories.push(category);
    }
  }

  applyFilters(): void {
    let result = [...this.tickets];

    if (this.selectedCategories.length > 0) {
      result = result.filter(ticket => {
        const ticketCategory = ticket.lugar?.categoriaLugar;
        const categoryStr = ticketCategory ? ticketCategory.toString() : '';
        
        return this.selectedCategories.some(selectedCat => 
          categoryStr.toUpperCase() === selectedCat.toUpperCase()
        );
      });
    }

    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase().trim();
      result = result.filter(ticket => {
        const name = ticket.lugar?.nombre?.toLowerCase() || '';
        const category = ticket.lugar?.categoriaLugar?.toString().toLowerCase() || '';
        const language = ticket.idiomaTour?.toLowerCase() || '';
        
        return name.includes(term) || category.includes(term) || language.includes(term);
      });
    }

    this.filteredTickets = result;
    this.showCategoryFilter = false;
  }

  clearFilter(): void {
    this.selectedCategories = [];
    this.searchTerm = '';
    this.filteredTickets = [...this.tickets];
    this.showCategoryFilter = false;
  }

  applySearch(): void {
    this.applyFilters();
  }

  downloadReceipt(ticketId: number): void {
    this.ticketService.generarComprobante(ticketId).subscribe((blob: Blob) => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `comprobante-${ticketId}.pdf`;
      a.click();
      window.URL.revokeObjectURL(url);
    });
  }
}
