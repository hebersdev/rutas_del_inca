import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ZXingScannerModule } from '@zxing/ngx-scanner';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ThemeService } from '../../../core/services/theme.service';

@Component({
  selector: 'app-verificar-comprobante',
  imports: [CommonModule, FormsModule, ZXingScannerModule],
  templateUrl: './verificar-comprobante.component.html',
  styleUrls: ['./verificar-comprobante.component.css']
})
export class VerificarComprobanteComponent {
  scannerEnabled: boolean = false;
  qrResultString: string = '';
  resultadoVerificacion: any = null;
  cargando: boolean = false;
  error: string = '';
  errorCamara: string = '';
  codigoManual: string = '';

  constructor(private http: HttpClient, public themeService : ThemeService) {}

  onCodeResult(resultString: string) {
    this.qrResultString = resultString;
    this.scannerEnabled = false;
    this.verificarComprobante(resultString);
  }

  onCamaraError(error: any): void {
    if (error.name === 'NotReadableError') {
      this.errorCamara = 'La cámara no está disponible. Verifica que no esté en uso por otra aplicación.';
    } else if (error.name === 'NotAllowedError') {
      this.errorCamara = 'Permiso de cámara denegado. Permite el acceso en la configuración del navegador.';
    } else {
      this.errorCamara = 'No se puede acceder a la cámara en este momento.';
    }
    this.scannerEnabled = false;
  }

  activarScanner() {
    this.scannerEnabled = true;
  }

  verificarManual(): void {
    if (!this.codigoManual?.trim()) {
      this.error = 'Ingresa un código válido';
      return;
    }
    this.verificarComprobante(this.codigoManual.trim());
  }

  verificarComprobante(codigo: string) {
  this.cargando = true;
  this.error = '';
  this.resultadoVerificacion = null;

  this.http.get(`http://localhost:8080/comprobantes/verificar/${codigo}`)
    .subscribe({
      next: (response: any) => {
        this.cargando = false;
        this.resultadoVerificacion = response;
        
        if (response.valido) {
          if (confirm('¿Desea validar este boleto?')) {
            this.validarBoleto(codigo);
          }
        }
        this.codigoManual = '';
      },
      error: (error) => {
        this.cargando = false;
        this.error = error.status === 404 ? 'Comprobante no encontrado' : 'Error al verificar el comprobante';
        this.codigoManual = '';
      }
    });
}

  validarBoleto(codigo: string) {
    this.http.put(`http://localhost:8080/comprobantes/validar/${codigo}`, {})
    .subscribe({
      next: (response: any) => {
        console.log('Boleto validado exitosamente');
        this.resultadoVerificacion = response;
        alert('Boleto validado correctamente');
      },
      error: (error) => {
        console.error('Error al validar boleto:', error);
        alert('Error al validar el boleto: ' + error.error);
      }
    });
  }
  obtenerTextoEstado(estado: string): string {
    switch(estado) {
      case 'DISPONIBLE': return 'Disponible';
      case 'USADO': return 'Utilizado';
      case 'EXPIRADO': return 'Expirado';
      default: return estado;
    }
  }

  desactivarScanner() {
    this.scannerEnabled = false;
  }

  formatearFecha(fecha: string): string {
    const [año, mes, dia] = fecha.split('-');
    return `${dia}/${mes}/${año}`;
  }
}