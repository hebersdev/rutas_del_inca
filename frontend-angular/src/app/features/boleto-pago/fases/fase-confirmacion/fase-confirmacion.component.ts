import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { BoletoService } from '../../../../core/services/boleto.service';

@Component({
  selector: 'app-fase-confirmacion',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './fase-confirmacion.component.html',
  styleUrls: ['./fase-confirmacion.component.css']
})
export class FaseConfirmacionComponent implements OnChanges {
  @Input() id_Boleto?: number;
  @Input() exito: boolean = false;

  constructor(private boletoService: BoletoService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['id_Boleto']) {
    }
  }

  ngOnInit(): void {
  }

  descargarComprobante() {
    if (this.id_Boleto) {
      this.boletoService.generarComprobante(this.id_Boleto).subscribe({
        next: (pdfBlob) => {
          const url = window.URL.createObjectURL(pdfBlob);
          const link = document.createElement('a');
          link.href = url;
          link.download = `COMPROBANTE DEL BOLETO ${this.id_Boleto}.pdf`;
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
      alert('No se encontró información de la boleto para descargar.');
    }
  }
}
