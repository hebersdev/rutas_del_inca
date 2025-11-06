import { Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FaseDatosComponent } from './fases/fase-datos/fase-datos.component';
import { FaseConfirmacionComponent } from './fases/fase-confirmacion/fase-confirmacion.component';
import { Boleto } from '../../models/boleto';
import { BoletoDataService } from '../../core/services/boleto-data.service';
import { BoletoService } from '../../core/services/boleto.service';
import { FaseMetodoPagoComponent } from './fases/fase-metodo-pago/fase-metodo-pago.component';
@Component({
  selector: 'app-boleto-pago',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    FaseDatosComponent,
    FaseConfirmacionComponent,
    FaseMetodoPagoComponent
  ],
  templateUrl: './boleto-pago.component.html',
  styleUrls: ['./boleto-pago.component.css']
})
export class BoletoPagoComponent implements OnInit {
  fase = 1;
  metodoPago = '';
  boleto: any;
  BoletoCreada?: Boleto;
  exito = false;
  id_BoletoConfirmada?: number;

  @ViewChild(FaseConfirmacionComponent) faseConfirmacion!: FaseConfirmacionComponent;

  constructor(
    public BoletoDataService: BoletoDataService,
    private BoletoService : BoletoService
  ) {}

  ngOnInit() {
    this.boleto = this.BoletoDataService.BoletoTemporal;
  }

  calcularTotalBoleto(): number {
    const boleto = this.BoletoDataService.BoletoTemporal;
    const lugar = this.BoletoDataService.lugarSeleccionado;
    if (!boleto || !lugar) return 0;

    const adultos = boleto.cantidadAdultos || 0;
    const ninos = boleto.cantidadNinos || 0;

    return (adultos * lugar.precio) + (ninos * lugar.precio * 0.5);
  }

  cambiarFase(nuevaFase: number) {
    this.fase = nuevaFase;
  }

  onPagoExitoso(id_Boleto: number) {

    this.id_BoletoConfirmada = id_Boleto;
    this.exito = true;
    this.cambiarFase(3);
}

  onPagoPendiente() {
    this.exito = false;
    this.cambiarFase(3);
  }

  get cantidadAdultos(): number {
    return this.BoletoDataService.BoletoTemporal?.cantidadAdultos || 0;
  }

  get cantidadNinos(): number {
    return this.BoletoDataService.BoletoTemporal?.cantidadNinos || 0;
  }
}
