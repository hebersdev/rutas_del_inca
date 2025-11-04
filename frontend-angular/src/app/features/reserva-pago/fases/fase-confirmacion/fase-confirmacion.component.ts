import { CommonModule } from '@angular/common';
import { Component, Input, Output, EventEmitter } from '@angular/core';

@Component({
  selector: 'app-fase-confirmacion',
  imports: [CommonModule],
  templateUrl: './fase-confirmacion.component.html',
  styleUrls: ['./fase-confirmacion.component.css']
})
export class FaseConfirmacionComponent {
  @Input() exito = true;
  @Input() reserva: any;
  @Output() volverInicio = new EventEmitter<void>();
}
