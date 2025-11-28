import { Component, EventEmitter, Output } from '@angular/core';
import { MetodoPago } from '../../../../models/metodoPago';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { FaseConfirmacionComponent } from '../fase-confirmacion/fase-confirmacion.component';
import { BoletoDataService } from '../../../../core/services/boleto-data.service';
import { BoletoService } from '../../../../core/services/boleto.service';

@Component({
  selector: 'app-fase-metodo-pago',
  imports: [FormsModule, CommonModule],
  templateUrl: './fase-metodo-pago.component.html',
  styleUrls: ['./fase-metodo-pago.component.css']
})
export class FaseMetodoPagoComponent {
  @Output() pagoExitoso = new EventEmitter<any>();
  @Output() pagoPendiente = new EventEmitter<void>();

  metodoActivo: string | null = null;
  cargando = false;
  mensaje = '';
  tipoTarjeta: string | null = null;

  datosTarjeta = {
    numero: '',
    fechaExpiracion: '',
    cvv: '',
    nombreTitular: ''
  };

  private patronesTarjetas = [
    { tipo: 'visa', patron: /^4/, longitud: [13, 16, 19], imagen: '/assets/imagenes/metodos-pago/tarjetaVisa.svg', nombre: 'Visa' },
    { tipo: 'mastercard', patron: /^(5[1-5]|2[2-7])/, longitud: [16], imagen: '/assets/imagenes/metodos-pago/tarjetaMastercard.svg', nombre: 'Mastercard' },
    { tipo: 'amex', patron: /^3[47]/, longitud: [15], imagen: '/assets/imagenes/metodos-pago/tarjetaAmerican.svg', nombre: 'American Express' },
    { tipo: 'diners', patron: /^3(?:0[0-5]|[68])/, longitud: [14], imagen: '/assets/imagenes/metodos-pago/tarjetaDiners.svg', nombre: 'Diners Club' }
  ];

  metodosPago: MetodoPago[] = [
    { id: 'apple-pay', nombre: 'Apple Pay', imagen: '/assets/imagenes/metodos-pago/metodoPagoApplepay.png', descripcion: 'Te redirigiremos a la página de Apple Pay en una nueva ventana para completar el pago. Al continuar, aceptas los términos y condiciones generales de Rutas del Inca.', textoBoton: 'Pagar con' },
    { id: 'paypal', nombre: 'PayPal', imagen: '/assets/imagenes/metodos-pago/metodoPagoPaypal.png', descripcion: 'Te redirigiremos a la página de PayPal en una nueva ventana para completar el pago. Al continuar, aceptas los términos y condiciones generales de Rutas del Inca.', textoBoton: 'Pagar con' },
    { id: 'tarjeta-credito-debito', nombre: 'Tarjeta de crédito o débito', imagen: '<i class="fa-regular fa-credit-card"></i>', descripcion: 'Paga de forma segura con tu tarjeta de crédito o débito.', textoBoton: 'Pagar con' }
  ];

  constructor(private boletoService: BoletoService, public BoletoDataService: BoletoDataService) {}

  esIcono(imagen: string): boolean {
    return imagen?.includes('</i>') || imagen?.startsWith('<i');
  }

  seleccionarMetodo(metodoId: string): void {
    this.metodoActivo = this.metodoActivo === metodoId ? null : metodoId;
  }

  pagarConMetodo(metodoId: string): void {
    if (metodoId === 'tarjeta-credito-debito' && !this.validarTarjeta()) return;
    this.procesarPago(metodoId);
  }

  formatearNumeroTarjeta(event: any): void {
    let value = event.target.value.replace(/\s+/g, '').replace(/[^0-9]/gi, '');
    const matches = value.match(/\d{4,16}/g);
    const match = matches ? matches[0] : '';
    const parts = [];
    for (let i = 0; i < match.length; i += 4) parts.push(match.substring(i, i + 4));
    this.datosTarjeta.numero = parts.length ? parts.join(' ') : value;
    this.detectarTipoTarjeta(value);
  }

  detectarTipoTarjeta(numero: string): void {
    if (!numero) {
      this.tipoTarjeta = null;
      return;
    }
    const tarjetaEncontrada = this.patronesTarjetas.find(tarjeta => tarjeta.patron.test(numero));
    this.tipoTarjeta = tarjetaEncontrada ? tarjetaEncontrada.tipo : null;
  }

  obtenerImagenTarjeta(): string {
    if (!this.tipoTarjeta) return '';
    const tarjeta = this.patronesTarjetas.find(t => t.tipo === this.tipoTarjeta);
    return tarjeta ? tarjeta.imagen : '';
  }

  obtenerNombreTarjeta(): string {
    if (!this.tipoTarjeta) return '';
    const tarjeta = this.patronesTarjetas.find(t => t.tipo === this.tipoTarjeta);
    return tarjeta ? tarjeta.nombre : '';
  }

  formatearFechaExpiracion(event: any): void {
    let value = event.target.value.replace(/\D/g, '');
    if (value.length >= 2) value = value.substring(0, 2) + '/' + value.substring(2, 4);
    this.datosTarjeta.fechaExpiracion = value;
  }

  validarTarjeta(): boolean {
    const numeroLimpio = this.datosTarjeta.numero.replace(/\s/g, '');
    const fechaValida = /^(0[1-9]|1[0-2])\/([0-9]{2})$/.test(this.datosTarjeta.fechaExpiracion);
    const cvvValido = /^[0-9]{3,4}$/.test(this.datosTarjeta.cvv);
    const nombreValido = this.datosTarjeta.nombreTitular.trim().length > 2;
    const numeroValido = this.validarNumeroTarjeta(numeroLimpio);
    return numeroValido && fechaValida && cvvValido && nombreValido;
  }

  validarNumeroTarjeta(numero: string): boolean {
    if (!numero || numero.length < 13) return false;
    const tarjeta = this.patronesTarjetas.find(t => t.patron.test(numero));
    if (tarjeta && !tarjeta.longitud.includes(numero.length)) return false;
    let sum = 0, isEven = false;
    for (let i = numero.length - 1; i >= 0; i--) {
      let digit = parseInt(numero.charAt(i), 10);
      if (isEven) {
        digit *= 2;
        if (digit > 9) digit -= 9;
      }
      sum += digit;
      isEven = !isEven;
    }
    return sum % 10 === 0;
  }

  validarFormulario(metodoId: string): boolean {
    if (metodoId === 'tarjeta-credito-debito') return this.validarTarjeta();
    return true;
  }

  esActivo(id: string): boolean {
    return this.metodoActivo === id;
  }

  obtenerTextoBoton(metodo: MetodoPago): string {
    return this.cargando ? 'Procesando' : metodo.textoBoton;
  }

  mostrarIconoBoton(metodo: MetodoPago): boolean {
    return !this.cargando && this.esIcono(metodo.imagen);
  }

  mostrarLogoBoton(metodo: MetodoPago): boolean {
    return !this.cargando && !this.esIcono(metodo.imagen);
  }

  procesarPago(metodoPagoId: string) {
    const lugar = this.BoletoDataService.lugarSeleccionado;
    const boleto = this.BoletoDataService.BoletoTemporal;

    if (!lugar || !boleto) {
      this.mensaje = 'Faltan datos para procesar la boleto.';
      return;
    }

    this.cargando = true;
    this.mensaje = 'Procesando pago';

    const payloadBoleto = {
      lugar: { id_lugar: lugar.id_lugar },
      nombreLugar: lugar.nombre,
      cantidadAdultos: boleto.cantidadAdultos,
      cantidadNinos: boleto.cantidadNinos,
      fechaBoleto: boleto.fechaBoleto,
      idiomaTour: boleto.idiomaTour.toUpperCase(),
      total: this.calcularTotal(boleto),
      estadoPago: 'PAGADO',
      metodoPago: metodoPagoId,
      ...(metodoPagoId === 'tarjeta-credito-debito' && {
        datosPago: {
          ultimosDigitos: this.datosTarjeta.numero.slice(-4),
          tipoTarjeta: this.tipoTarjeta
        }
      })
    };

    this.boletoService.crearBoleto(payloadBoleto).subscribe({
      next: (BoletoCreada) => {
        this.cargando = false;
        this.mensaje = 'Boleto adquirido exitosamente.';
        this.BoletoDataService.BoletoTemporal = BoletoCreada;

        if (BoletoCreada && BoletoCreada.id_Boleto) {
          this.pagoExitoso.emit(BoletoCreada.id_Boleto);
        } else {
          this.mensaje = 'Error: No se pudo obtener el ID del boleto.';
        }
      },
      error: (err) => {
        this.cargando = false;
        this.mensaje = 'No se pudo completar la compra del boleto: ' + (err.error?.message || err.message);
        this.pagoPendiente.emit();
      }
    });
  }

  calcularTotal(boleto: any): number {
    const baseAdulto = 50;
    const baseNino = 25;
    return (boleto.cantidadAdultos || 0) * baseAdulto + (boleto.cantidadNinos || 0) * baseNino;
  }
}
