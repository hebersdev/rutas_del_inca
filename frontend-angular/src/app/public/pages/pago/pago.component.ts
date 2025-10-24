import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { ReservasService } from '../../../core/services/reservas.service';
import { Reserva } from '../../../models/reserva';
import { FormsModule } from '@angular/forms';
import { HeaderComponent } from '../../../shared/header/header.component';
import { FooterComponent } from '../../../shared/footer/footer.component';

@Component({
  selector: 'app-pago',
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent, FooterComponent],
  templateUrl: './pago.component.html',
  styleUrls: ['./pago.component.css']
})
export class PagoComponent {
  reserva?: Reserva;
  metodo: 'PAYPAL'|'YAPE'|'PLIN'|'TARJETA' = 'PAYPAL';
  codigoPago = '';
  error = '';
  pagando = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private reservasService: ReservasService,
  ) {}

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.reservasService.obtener(id).subscribe({
        next: (r) => this.reserva = r,
        error: () => this.error = 'No se pudo cargar la reserva'
      });
    }
  }

  confirmarPago() {
    if (!this.reserva) return;
    if (!this.codigoPago) {
      this.error = 'Ingrese un código de pago';
      return;
    }
    this.pagando = true;
    this.reservasService.pagar(this.reserva.id, this.metodo, this.codigoPago).subscribe({
      next: (r) => {
        this.reserva = r;
        this.pagando = false;
        // redirigir a detalle o a éxito
        this.router.navigate(['/']);
      },
      error: () => {
        this.error = 'Error al procesar el pago';
        this.pagando = false;
      }
    });
  }
}
