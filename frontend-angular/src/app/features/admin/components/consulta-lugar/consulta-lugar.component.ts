import { Component, ViewEncapsulation } from '@angular/core';
import { LugaresService } from '../../../../core/services/lugares.service';
import { Router } from '@angular/router';
import { Lugar } from '../../../../models/lugar';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EnumFormatPipe } from '../../../../shared/pipes/enum-format.pipe';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { TagModule } from 'primeng/tag';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { InputTextModule } from 'primeng/inputtext';

@Component({
  selector: 'app-consulta-lugar',
  imports: [
    CommonModule, 
    FormsModule, 
    EnumFormatPipe,
    TableModule,
    ButtonModule,
    TagModule,
    IconFieldModule,
    InputIconModule,
    InputTextModule
  ],
  templateUrl: './consulta-lugar.component.html',
  styleUrl: './consulta-lugar.component.css',
  encapsulation: ViewEncapsulation.None
})
export class ConsultaLugarComponent {
  lugares: Lugar[] = [];
  cargando: boolean = false;
  mensajeError: string = '';
  terminoBusqueda: string = '';
  lugaresFiltrados: any[] = [];

  constructor(
    private servicioLugares: LugaresService,
    private enrutador: Router
  ) { }

  ngOnInit(): void {
    this.cargarLugares();
  }
  
  onSearchInput(evento: Event) {
    const elementoInput = evento.target as HTMLInputElement;
    this.terminoBusqueda = elementoInput.value.trim();
    
    if (this.terminoBusqueda === '') {
      return;
    }
    
    this.filtrarLugares();
  }

  filtrarLugares() {
    if (!this.terminoBusqueda.trim()) {
      this.lugaresFiltrados = [...this.lugares];
    } else {
      const termino = this.terminoBusqueda.toLowerCase().trim();
      this.lugaresFiltrados = this.lugares.filter(lugar => 
        lugar.nombre.toLowerCase().includes(termino)
      );
    }
  }

  actualizarLugaresFiltrados() {
    if(this.terminoBusqueda){
      this.filtrarLugares();
    }
  }  

  cargarLugares(): void {
    this.cargando = true;
    this.servicioLugares.listarLugares().subscribe({
      next: (lugares) => {
        this.lugares = lugares;
        this.cargando = false;
      },
      error: (error) => {
        this.mensajeError = 'Error al cargar los lugares: ' + error.message;
        this.cargando = false;
        console.error('Error:', error);
      }
    });
  }

  editarLugar(lugar: Lugar): void {
    this.enrutador.navigate(['/administracion/registroLugar', lugar.id_lugar]);
  }

  eliminarLugar(id: number): void {
    if (confirm('¿Estás seguro de que quieres eliminar este lugar?')) {
      this.servicioLugares.eliminarLugar(id).subscribe({
        next: () => {
          this.lugares = this.lugares.filter(l => l.id_lugar !== id);
        },
        error: (error) => {
          this.mensajeError = 'Error al eliminar el lugar: ' + error.message;
          console.error('Error:', error);
        }
      });
    }
  }

  obtenerCadenaCategorias(categorias: any[]): string {
    return categorias?.join(', ') || '';
  }

  obtenerCadenaActividades(actividades: any[]): string {
    return actividades?.join(', ') || '';
  }

  obtenerCadenaIdiomas(idiomas: any[]): string {
    return idiomas?.join(', ') || '';
  }
}