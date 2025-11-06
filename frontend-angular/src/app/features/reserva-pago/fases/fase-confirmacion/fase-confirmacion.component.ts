import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { ReservaService } from '../../../../core/services/reserva.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-fase-confirmacion',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './fase-confirmacion.component.html',
  styleUrls: ['./fase-confirmacion.component.css']
})
export class FaseConfirmacionComponent implements OnChanges {
  @Input() id_reserva?: number;
  @Input() exito: boolean = false;

  constructor(private reservaService: ReservaService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['id_reserva']) {
    }
  }

  ngOnInit(): void {
  }

  descargarComprobante() {
    if (this.id_reserva) {
      this.reservaService.generarComprobante(this.id_reserva).subscribe({
        next: (pdfBlob) => {
          const url = window.URL.createObjectURL(pdfBlob);
          const link = document.createElement('a');
          link.href = url;
          link.download = `comprobante_reserva_${this.id_reserva}.pdf`;
          document.body.appendChild(link);
          link.click();
          document.body.removeChild(link);
          window.URL.revokeObjectURL(url);
        },
        error: () => {
          alert('Error al descargar el comprobante. Intente nuevamente.');
        }
      });
    } else {
      alert('No se encontró información de la reserva para descargar.');
    }
  }
}
