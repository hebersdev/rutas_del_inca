import { Component } from '@angular/core';
import { LugaresService } from '../../../../core/services/lugares.service';
import { Router } from '@angular/router';
import { Lugar } from '../../../../models/lugar';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-consulta-lugar',
  imports: [CommonModule],
  templateUrl: './consulta-lugar.component.html',
  styleUrl: './consulta-lugar.component.css'
})
export class ConsultaLugarComponent {
 lugares: Lugar[] = [];
  loading = false;
  errorMessage = '';

  constructor(
    private lugaresService: LugaresService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.cargarLugares();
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
    // Navegar al componente de registro con el ID del lugar usando la ruta correcta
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


  // Métodos auxiliares para mostrar los arrays
  getCategoriasString(categorias: any[]): string {
    return categorias?.join(', ') || '';
  }

  getIdiomasString(idiomas: any[]): string {
    return idiomas?.join(', ') || '';
  }
}