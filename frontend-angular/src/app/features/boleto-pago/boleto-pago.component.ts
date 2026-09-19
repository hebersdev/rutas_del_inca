import { Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule, registerLocaleData } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { FaseDatosComponent } from './fases/fase-datos/fase-datos.component';
import { FaseConfirmacionComponent } from './fases/fase-confirmacion/fase-confirmacion.component';
import { FaseMetodoPagoComponent } from './fases/fase-metodo-pago/fase-metodo-pago.component';
import { Boleto } from '../../models/boleto';
import { BoletoDataService } from '../../core/services/boleto-data.service';
import { BoletoService } from '../../core/services/boleto.service';
import localeEs from '@angular/common/locales/es';

registerLocaleData(localeEs);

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
  currentStep = 1;
  
  paymentMethod = '';
  isPaymentSuccessful = false;
  confirmedTicketId?: number;
  
  ticketData: any;
  createdTicket?: Boleto;

  @ViewChild(FaseConfirmacionComponent) confirmationStep!: FaseConfirmacionComponent;

  constructor(
    public ticketDataService: BoletoDataService,
    private ticketService: BoletoService,
    private router: Router
  ) {}

  ngOnInit(): void {
    if (!this.ticketDataService.lugarSeleccionado || !this.ticketDataService.BoletoTemporal) {
      this.router.navigate(['/lugares']);
      return;
    }

    this.ticketData = this.ticketDataService.BoletoTemporal;
  }

  calculateTotal(): number {
    const ticket = this.ticketDataService.BoletoTemporal;
    const location = this.ticketDataService.lugarSeleccionado;
    
    if (!ticket || !location) return 0;

    const adultsCount = ticket.cantidadAdultos || 0;
    const childrenCount = ticket.cantidadNinos || 0;

    return (adultsCount + childrenCount) * location.precio;
  }

  goToStep(step: number): void {
    this.currentStep = step;
  }

  onPaymentSuccess(ticketId: number): void {
    this.confirmedTicketId = ticketId;
    this.isPaymentSuccessful = true;
    this.goToStep(3);
  }

  onPaymentPending(): void {
    this.isPaymentSuccessful = false;
    this.goToStep(3);
  }

  get adultsCount(): number {
    return this.ticketDataService.BoletoTemporal?.cantidadAdultos || 0;
  }

  get childrenCount(): number {
    return this.ticketDataService.BoletoTemporal?.cantidadNinos || 0;
  }
  
  get formattedDate(): string {
    const fechaStr = this.ticketDataService.BoletoTemporal?.fechaBoleto;
    if (!fechaStr) return '';
    
    const meses = [
      'enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio',
      'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre'
    ];
    
    const fecha = new Date(fechaStr + 'T00:00:00');
    const dia = fecha.getDate();
    const mes = meses[fecha.getMonth()];
    const anio = fecha.getFullYear();
    
    return `${dia} de ${mes} ${anio}`;
  }
  
  get languageName(): string {
    const idioma = this.ticketDataService.BoletoTemporal?.idiomaTour;
    if (!idioma) return '';
    
    const idiomas: { [key: string]: string } = {
      'ESPANOL': 'Español',
      'espanol': 'Español',
      'INGLES': 'Inglés',
      'ingles': 'Inglés',
      'FRANCES': 'Francés',
      'frances': 'Francés',
      'JAPONES': 'Japonés',
      'japones': 'Japonés',
      'PORTUGUES': 'Portugués',
      'portugues': 'Portugués'
    };
    
    return idiomas[idioma] || idioma;
  }
}
