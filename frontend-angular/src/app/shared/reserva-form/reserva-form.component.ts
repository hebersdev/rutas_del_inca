import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-reserva-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reserva-form.component.html',
  styleUrls: ['./reserva-form.component.css']
})
export class ReservaFormComponent {
  fechaReserva = '';
  cantidadAdultos = 0;
  cantidadNinos = 0;

  @Output() reservaDatos = new EventEmitter<{
    fechaReserva: string;
    cantidadAdultos: number;
    cantidadNinos: number;
  }>();

  enviarReserva() {
    this.reservaDatos.emit({
      fechaReserva: this.fechaReserva,
      cantidadAdultos: this.cantidadAdultos,
      cantidadNinos: this.cantidadNinos
    });
  }
}
