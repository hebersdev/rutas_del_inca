import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Resena } from '../../models/resena';
import { Boleto } from '../../models/boleto';
import { ResenaService } from '../../core/services/resena.service';
import { BoletoService } from '../../core/services/boleto.service';
import { AuthService } from '../auth/auth.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-resenas',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './resenas.component.html',
  styleUrls: ['./resenas.component.css']
})
export class ResenasComponent implements OnInit {
  @Input() idLugar!: number;
  resenas: Resena[] = [];
  boletosUsuario: Boleto[] = [];
  resumenCalificaciones: any = {};
  modalAbierto = false;
  cargando = true;
  cargandoBoletos = false;
  error: string | null = null;
  
  nuevaResena = {
    calificacionGeneral: 5,
    atencion: 5,
    experiencia: 5,
    recomendacion: 5,
    comentario: ''
  };

  constructor(
    private resenaService: ResenaService,
    private boletoService: BoletoService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    if (!this.idLugar) {
      this.error = 'No se recibió el ID del lugar';
      this.cargando = false;
      return;
    }

    this.cargarResenas();
    this.cargarResumen();
    this.cargarBoletosUsuario();
  }

  cargarResenas(): void {
    this.cargando = true;
    this.error = null;

    this.resenaService.obtenerResenasPorLugar(this.idLugar).subscribe({
      next: (resenas) => {
        this.resenas = resenas;
        this.cargando = false;
      },
      error: (err) => {
        this.error = 'No se pudieron cargar las reseñas';
        this.cargando = false;
        this.resenas = [];
      }
    });
  }

  cargarResumen(): void {
    this.resenaService.obtenerResumenCalificaciones(this.idLugar).subscribe({
      next: (resumen) => {
        this.resumenCalificaciones = resumen;
      },
      error: (err) => {
        this.resumenCalificaciones = {};
      }
    });
  }

  cargarBoletosUsuario(): void {
    if (!this.authService.estaAutenticado()) {
      return;
    }

    this.cargandoBoletos = true;
    
    this.boletoService.ObtenerMisBoletos().subscribe({
      next: (boletos) => {
        this.boletosUsuario = boletos.filter(boleto => {
          const lugarId = boleto.lugar?.id_lugar || boleto.id_lugar || boleto.lugar?.idLugar;          return lugarId === this.idLugar;
        });
        
        this.cargandoBoletos = false;
      },
      error: (err) => {
        this.boletosUsuario = [];
        this.cargandoBoletos = false;
      }
    });
  }

  abrirModal(): void {
    if (!this.authService.estaAutenticado()) {
      this.error = 'Debes iniciar sesión para escribir una reseña';
      return;
    }

    const usuarioId = this.authService.obtenerUsuarioId();
    const usuarioTieneResena = this.resenas.some(resena => 
      resena.usuario?.idUsuario === usuarioId
    );

    if (usuarioTieneResena) {
      this.error = 'Ya has escrito una reseña para este lugar';
      return;
    }

    if (this.boletosUsuario.length === 0) {
      this.error = 'Necesitas tener un boleto para este lugar para escribir una reseña';
      return;
    }

    this.modalAbierto = true;
  }

  cerrarModal(): void {
    this.modalAbierto = false;
    this.error = null;
    
    this.nuevaResena = {
      calificacionGeneral: 5,
      atencion: 5,
      experiencia: 5,
      recomendacion: 5,
      comentario: ''
    };
  }

  crearResena(): void {
    if (!this.nuevaResena.comentario) {
      this.error = 'El comentario es requerido';
      return;
    }

    if (this.boletosUsuario.length === 0) {
      this.error = 'No tienes boletos para este lugar';
      return;
    }

    const resenaData = {
      ...this.nuevaResena,
      idLugar: this.idLugar
    };

    this.resenaService.crearResena(resenaData).subscribe({
      next: (resena) => {
        this.resenas.unshift(resena);
        this.cerrarModal();
        this.error = null;
        this.cargarResumen();
      },
      error: (err) => {
        this.error = err.error?.message || err.error || 'Error al crear la reseña';
      }
    });
  }

  puedeEscribirResena(): boolean {
    if (!this.authService.estaAutenticado()) return false;
    
    const usuarioId = this.authService.obtenerUsuarioId();
    const usuarioTieneResena = this.resenas.some(resena => 
      resena.usuario?.idUsuario === usuarioId
    );
    
    const tieneBoletos = this.boletosUsuario.length > 0;
    
    return !usuarioTieneResena && tieneBoletos;
  }

  obtenerEntero(numero: number): number {
    return parseInt(numero.toString());
  }

  generarEstrellas(calificacion: number): number[] {
    const estrellasLlenas = this.obtenerEntero(calificacion);
    return Array(estrellasLlenas).fill(0);
  }

  generarEstrellasVacias(calificacion: number): number[] {
    const estrellasLlenas = this.obtenerEntero(calificacion);
    const estrellasVacias = 5 - estrellasLlenas;
    return Array(estrellasVacias).fill(0);
  }
}
