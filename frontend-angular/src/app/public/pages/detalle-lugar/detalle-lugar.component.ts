import { Component } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Lugar } from '../../../models/lugar';
import { LugaresService } from '../../../core/services/lugares.service';
import { CommonModule } from '@angular/common';
import { HeaderComponent } from "../../../shared/header/header.component";
import { FooterComponent } from "../../../shared/footer/footer.component";
import { EnumFormatPipe } from '../../../shared/pipes/enum-format.pipe';
import { ArrayToStringPipe } from '../../../shared/pipes/array-to-string.pipe';
import { FormsModule } from '@angular/forms';
import { ReservasService } from '../../../core/services/reservas.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-detalle-lugar',
  imports: [CommonModule, FormsModule, HeaderComponent, FooterComponent, EnumFormatPipe, ArrayToStringPipe],
  templateUrl: './detalle-lugar.component.html',
  styleUrl: './detalle-lugar.component.css'
})
export class DetalleLugarComponent {
  lugar?: Lugar;
  acordeonActivo: string = 'que-haras';
  mostrarDetalleCompleto: boolean = false;
  fechaSeleccionada: string = '';
  adultos: number = 1;
  ninos: number = 0;
  horarios: string[] = [];
  horarioSeleccionado: string = '';
  buscandoHorarios = false;
  errorDisponibilidad = '';

  constructor(
    private route: ActivatedRoute,
    private lugaresService: LugaresService,
    private reservasService: ReservasService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.cargarLugar(id);
    }
  }

  cargarLugar(id: number): void {
    this.lugaresService.obtenerLugarPorId(id).subscribe({
      next: (data) => (this.lugar = data),
      error: (err) => console.error('Error al cargar detalle del lugar', err),
    });
  }

  toggleAcordeon(seccion: string) {
    if (this.acordeonActivo === seccion) {
      this.acordeonActivo = '';
    } else {
      this.acordeonActivo = seccion;
    }
  }

  buscarDisponibilidad() {
    if (!this.lugar || !this.fechaSeleccionada || this.adultos < 0 || this.ninos < 0) {
      return;
    }
    this.buscandoHorarios = true;
    this.errorDisponibilidad = '';
    this.horarios = [];
    this.horarioSeleccionado = '';
    this.reservasService
      .disponibilidad(this.lugar.id_lugar, this.fechaSeleccionada, this.adultos, this.ninos)
      .subscribe({
        next: (data) => {
          this.horarios = data;
          this.buscandoHorarios = false;
          if (this.horarios.length === 1) {
            this.horarioSeleccionado = this.horarios[0];
          }
        },
        error: (err) => {
          this.errorDisponibilidad = 'Error al consultar disponibilidad';
          this.buscandoHorarios = false;
        },
      });
  }

  reservar() {
    if (!this.lugar || !this.fechaSeleccionada || !this.horarioSeleccionado) {
      return;
    }
    this.reservasService
      .crearReserva({
        lugarId: this.lugar.id_lugar,
        fecha: this.fechaSeleccionada,
        horario: this.horarioSeleccionado,
        adultos: this.adultos,
        ninos: this.ninos,
      })
      .subscribe({
        next: (reserva) => {
          this.router.navigate(['/pago', reserva.id]);
        },
        error: () => {
          this.errorDisponibilidad = 'No se pudo crear la reserva';
        },
      });
  }
}