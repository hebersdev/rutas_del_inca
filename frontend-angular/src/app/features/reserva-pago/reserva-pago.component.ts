import { Component, OnInit } from '@angular/core';
import { ReservaDataService } from '../../core/services/reserva-data.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FaseDatosComponent } from './fases/fase-datos/fase-datos.component';
import { FaseMetodoPagoComponent } from './fases/fase-metodo-pago/fase-metodo-pago.component';
import { FaseConfirmacionComponent } from './fases/fase-confirmacion/fase-confirmacion.component';

@Component({
  selector: 'app-reserva-pago',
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

  constructor(public reservaDataService: ReservaDataService) {}

  ngOnInit() {
    this.reserva = this.reservaDataService.reservaTemporal;
  }

  calcularTotalReserva(): number {
    const reserva = this.reservaDataService.reservaTemporal;
    const lugar = this.reservaDataService.lugarSeleccionado;
    
    if (!reserva || !lugar) return 0;
    
    const cantidadAdultos = reserva.cantidadAdultos || 0;
    const cantidadNinos = reserva.cantidadNinos || 0;
    
    return (cantidadAdultos * lugar.precio) + (cantidadNinos * lugar.precio * 0.5);
  }

  cambiarFase(nuevaFase: number) {
    this.fase = nuevaFase;
  }

  seleccionarMetodo(metodo: string) {
    this.metodoPago = metodo;
    this.cambiarFase(3);
  }

  procesarConfirmacion(resultado: any) {
    this.cambiarFase(resultado.exito ? 4 : 5);
  }
  get cantidadAdultos(): number {
    return this.reservaDataService.reservaTemporal?.cantidadAdultos || 0;
  }
  
  get cantidadNinos(): number {
    return this.reservaDataService.reservaTemporal?.cantidadNinos || 0;
  }
  
}