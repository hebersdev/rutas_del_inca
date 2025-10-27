import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReservaService } from '../../core/services/reserva.service';
import { ReservaDataService } from '../../core/services/reserva-data.service';
import { AuthService } from '../../features/auth/auth.service';

@Component({
  selector: 'app-reserva-pago',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reserva-pago.component.html',
  styleUrls: ['./reserva-pago.component.css']
})
export class ReservaPagoComponent implements OnInit {
  fase = 1;
  procesandoPago = false;
  numeroReserva: string = '';

  reserva: any = {
    lugar: null,
    fechaReserva: '',
    cantidadAdultos: 0,
    cantidadNinos: 0,
    total: 0,
    estadoPago: 'PENDIENTE',
  };

  personas: any[] = [];
  nombre = '';
  correo = '';
  metodoPago = '';

  // Datos de tarjeta (simulación)
  numeroTarjeta = '';
  fechaExpiracion = '';
  cvv = '';
  nombreTitular = '';

  constructor(
    private reservaService: ReservaService,
    private reservaDataService: ReservaDataService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const datos = this.reservaDataService.reservaTemporal;
    const lugar = this.reservaDataService.lugarSeleccionado;

    if (datos && lugar) {
      this.reserva = {
        ...this.reserva,
        ...datos,
        lugar: { id_lugar: lugar.id_lugar },
        total: (lugar.precio || 0) * (datos.cantidadAdultos + datos.cantidadNinos),
      };

      this.personas = Array(datos.cantidadAdultos + datos.cantidadNinos)
        .fill(0)
        .map(() => ({ nombres: '', apellidos: '', dia: '', mes: '', anio: '' }));
    }

    const userData = this.authService.getUserData();
    if (userData) {
      this.nombre = userData.nombre || '';
      this.correo = userData.email || '';
      this.nombreTitular = userData.nombre || '';
    }
  }

  continuarAPago() {
    const lugar = this.reservaDataService.lugarSeleccionado;

    if (lugar?.stockAdulto !== undefined && this.reserva.cantidadAdultos > lugar.stockAdulto) {
      alert('No hay suficientes vacantes para adultos.');
      return;
    }

    if (lugar?.stockNino !== undefined && this.reserva.cantidadNinos > lugar.stockNino) {
      alert('No hay suficientes vacantes para niños.');
      return;
    }

    if (!this.nombre || !this.correo) {
      alert('Completa tus datos personales.');
      return;
    }

    for (let p of this.personas) {
      if (!p.nombres || !p.apellidos || !p.dia || !p.mes || !p.anio) {
        alert('Completa todos los datos de los acompañantes.');
        return;
      }
    }

    this.fase = 2;
  }

  seleccionarMetodoPago(metodo: string) {
    this.metodoPago = metodo;
    this.fase = 3; // Ir a detalles de pago
  }

  procesarPago() {
    if (!this.validarDatosPago()) {
      return;
    }

    this.procesandoPago = true;

    // ✅ 1. Primero crear la reserva en estado PENDIENTE
    const reservaFinal = {
      lugar: { id_lugar: this.reserva.lugar?.id_lugar },
      fechaReserva: this.reserva.fechaReserva,
      cantidadAdultos: this.reserva.cantidadAdultos || 0,
      cantidadNinos: this.reserva.cantidadNinos || 0,
      total: this.reserva.total || 0,
      estadoPago: 'PENDIENTE'
    };

    console.log('📝 Creando reserva...', reservaFinal);

    this.reservaService.crearReserva(reservaFinal).subscribe({
      next: (reservaCreada) => {
        console.log('✅ Reserva creada:', reservaCreada);
        this.numeroReserva = reservaCreada.id_reserva.toString();
        
        // ✅ 2. Simular procesamiento de pago
        this.simularProcesamientoPago(reservaCreada.id_reserva);
      },
      error: (err) => {
        console.error('❌ Error al crear reserva:', err);
        alert('Error al crear la reserva: ' + err.error?.message);
        this.procesandoPago = false;
      },
    });
  }

  simularProcesamientoPago(idReserva: number) {
    console.log('💳 Simulando procesamiento de pago...');
    
    // Simular delay de procesamiento de pago (2-4 segundos)
    const tiempoProcesamiento = 2000 + Math.random() * 2000;
    
    setTimeout(() => {
      // ✅ 3. Simular resultado de pago (90% éxito, 10% error)
      const exito = Math.random() > 0.1;
      
      if (exito) {
        this.confirmarPagoExitoso(idReserva);
      } else {
        this.simularErrorPago(idReserva);
      }
    }, tiempoProcesamiento);
  }

  confirmarPagoExitoso(idReserva: number) {
    console.log('✅ Pago exitoso, confirmando en backend...');
    
    this.reservaService.pagarReserva(idReserva).subscribe({
      next: (reservaPagada) => {
        console.log('🎉 Pago confirmado:', reservaPagada);
        this.procesandoPago = false;
        this.fase = 4; // Ir a confirmación exitosa
      },
      error: (err) => {
        console.error('❌ Error al confirmar pago:', err);
        alert('Error al confirmar el pago, pero la reserva fue creada. Contacta soporte.');
        this.procesandoPago = false;
        this.fase = 5; // Ir a estado pendiente
      },
    });
  }

  simularErrorPago(idReserva: number) {
    console.error('❌ Pago rechazado por el banco (simulación)');
    this.procesandoPago = false;
    
    // Opcional: podrías cancelar la reserva aquí
    // this.reservaService.cancelarReserva(idReserva).subscribe();
    
    alert('❌ Pago rechazado: Fondos insuficientes. Por favor, intenta con otro método de pago.');
    this.fase = 3; // Volver a pantalla de pago
  }

  validarDatosPago(): boolean {
    if (this.metodoPago === 'tarjeta') {
      if (!this.numeroTarjeta || this.numeroTarjeta.replace(/\s/g, '').length !== 16) {
        alert('Número de tarjeta inválido. Debe tener 16 dígitos.');
        return false;
      }
      if (!this.fechaExpiracion || !this.fechaExpiracion.match(/^\d{2}\/\d{2}$/)) {
        alert('Fecha de expiración inválida. Usa el formato MM/AA.');
        return false;
      }
      if (!this.cvv || this.cvv.length !== 3) {
        alert('CVV inválido. Debe tener 3 dígitos.');
        return false;
      }
      if (!this.nombreTitular) {
        alert('Ingresa el nombre del titular de la tarjeta.');
        return false;
      }
    }
    return true;
  }

  generarNumeroReserva(): string {
    return 'RSV-' + Date.now().toString().slice(-8);
  }
}