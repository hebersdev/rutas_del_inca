import { Component, OnInit, ViewChild } from '@angular/core';
import { ReservaDataService } from '../../core/services/reserva-data.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FaseDatosComponent } from './fases/fase-datos/fase-datos.component';
import { FaseMetodoPagoComponent } from './fases/fase-metodo-pago/fase-metodo-pago.component';
import { FaseConfirmacionComponent } from './fases/fase-confirmacion/fase-confirmacion.component';
import { ReservaService } from '../../core/services/reserva.service';
import { Reserva } from '../../models/reserva';

@Component({
  selector: 'app-reserva-pago',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    FaseDatosComponent,
    FaseMetodoPagoComponent,
    FaseConfirmacionComponent,
  ],
  templateUrl: './reserva-pago.component.html',
  styleUrls: ['./reserva-pago.component.css']
})
export class ReservaPagoComponent implements OnInit {
  fase = 1;
  metodoPago = '';
  reserva: any;
  reservaCreada?: Reserva;
  exito = false;
  id_reservaConfirmada?: number;

  @ViewChild(FaseConfirmacionComponent) faseConfirmacion!: FaseConfirmacionComponent;

  constructor(
    public reservaDataService: ReservaDataService,
    private reservaService: ReservaService
  ) {}

  ngOnInit() {
    this.reserva = this.reservaDataService.reservaTemporal;
  }

  calcularTotalReserva(): number {
    const reserva = this.reservaDataService.reservaTemporal;
    const lugar = this.reservaDataService.lugarSeleccionado;
    if (!reserva || !lugar) return 0;

    const adultos = reserva.cantidadAdultos || 0;
    const ninos = reserva.cantidadNinos || 0;

    return (adultos * lugar.precio) + (ninos * lugar.precio * 0.5);
  }

  cambiarFase(nuevaFase: number) {
    this.fase = nuevaFase;
  }

  onPagoExitoso(id_reserva: number) {
    
    this.id_reservaConfirmada = id_reserva;
    this.exito = true;
    this.cambiarFase(3);
}

  onPagoPendiente() {
    this.exito = false;
    this.cambiarFase(3);
  }

  get cantidadAdultos(): number {
    return this.reservaDataService.reservaTemporal?.cantidadAdultos || 0;
  }
  
  get cantidadNinos(): number {
    return this.reservaDataService.reservaTemporal?.cantidadNinos || 0;
  }
}