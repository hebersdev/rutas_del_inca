import { Component } from '@angular/core';
import { LugaresService } from '../../../../core/services/lugares.service';
import { Router } from '@angular/router';
import { Lugar } from '../../../../models/lugar';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EnumFormatPipe } from '../../../../shared/pipes/enum-format.pipe';

@Component({
  selector: 'app-consulta-lugar',
  imports: [CommonModule, FormsModule, EnumFormatPipe],
  templateUrl: './consulta-lugar.component.html',
  styleUrl: './consulta-lugar.component.css'
})
export class ConsultaLugarComponent {
  lugares: Lugar[] = [];
  loading = false;
  errorMessage = '';
  searchTerm: string = '';
  lugaresFiltrados: any[] = [];

  constructor(
    private lugaresService: LugaresService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.cargarLugares();

  }
  
  onSearchInput(event: Event) {
    const inputElement = event.target as HTMLInputElement;
    this.searchTerm = inputElement.value.trim();
    
    if (this.searchTerm === '') {
      return;
    }
    
    this.filtrarLugares();
  }

  filtrarLugares() {
    if (!this.searchTerm.trim()) {
      this.lugaresFiltrados = [...this.lugares];
    } else {
      const term = this.searchTerm.toLowerCase().trim();
      this.lugaresFiltrados = this.lugares.filter(lugar => 
        lugar.nombre.toLowerCase().includes(term)
      );
    }
  }

  actualizarLugaresFiltrados() {
    if(this.searchTerm){
    this.filtrarLugares();
    }
  }  

  cargarLugares(): void {
    this.loading = true;
    this.lugaresService.listarLugares().subscribe({
      next: (lugares) => {
        this.lugares = lugares;
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = 'Error al cargar los lugares: ' + error.message;
        this.loading = false;
        console.error('Error:', error);
      }
    });
  }

  editarLugar(lugar: Lugar): void {
    this.router.navigate(['/administracion/registroLugar', lugar.id_lugar]);
  }

  eliminarLugar(id: number): void {
    if (confirm('¿Estás seguro de que quieres eliminar este lugar?')) {
      this.lugaresService.eliminarLugar(id).subscribe({
        next: () => {
          this.lugares = this.lugares.filter(l => l.id_lugar !== id);
        },
        error: (error) => {
          this.errorMessage = 'Error al eliminar el lugar: ' + error.message;
          console.error('Error:', error);
        }
      });
    }
  }

  getCategoriasString(categorias: any[]): string {
    return categorias?.join(', ') || '';
  }
  getActividadesString(actividades :any[]) : string {
    return actividades?.join(', ')|| '';
  }

  getIdiomasString(idiomas: any[]): string {
    return idiomas?.join(', ') || '';
  }
  
}