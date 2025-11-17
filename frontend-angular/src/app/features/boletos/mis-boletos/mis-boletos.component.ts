import { Component, OnInit } from '@angular/core';
import { BoletoService } from '../../../core/services/boleto.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-mis-boletos',
  imports: [CommonModule],
  templateUrl: './mis-boletos.component.html',
  styleUrls: ['./mis-boletos.component.css']
})
export class MisBoletosComponent implements OnInit {

  boletos: any[] = [];

  constructor(private boletoService: BoletoService) {}

  ngOnInit(): void {
    this.boletoService.ObtenerMisBoletos().subscribe(data => {
      this.boletos = data.map(b => ({
        ...b,
        expirado: new Date(b.fechaBoleto) < new Date()
      }));
    });
  }

  descargarPDF(id_Boleto: number) {
    this.boletoService.generarComprobante(id_Boleto).subscribe((blob: Blob) => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `comprobante-${id_Boleto}.pdf`;
      a.click();
      window.URL.revokeObjectURL(url);
    });
  }

  eliminarBoleto(id_Boleto: number) {
    if (!confirm("¿Seguro que deseas eliminar este boleto?")) return;

    this.boletoService.eliminarBoleto(id_Boleto).subscribe(() => {
      this.boletos = this.boletos.filter(b => b.id_Boleto !== id_Boleto);
    });
  }
}
