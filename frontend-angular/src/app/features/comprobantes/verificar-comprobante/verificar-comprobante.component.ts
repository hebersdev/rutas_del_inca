import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ZXingScannerModule } from '@zxing/ngx-scanner';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ThemeService } from '../../../core/services/theme.service';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-verificar-comprobante',
  imports: [CommonModule, FormsModule, ZXingScannerModule],
  templateUrl: './verificar-comprobante.component.html',
  styleUrls: ['./verificar-comprobante.component.css']
})
export class VerificarComprobanteComponent {
  scannerEnabled: boolean = false;
  qrResultString: string = '';
  verificationResult: any = null;
  isLoading: boolean = false;
  error: string = '';
  cameraError: string = '';
  manualCode: string = '';

  constructor(private http: HttpClient, public themeService : ThemeService) {}

  onCodeResult(resultString: string) {
    this.qrResultString = resultString;
    this.scannerEnabled = false;
    this.verifyReceipt(resultString);
  }

  onCameraError(error: any): void {
    if (error.name === 'NotReadableError') {
      this.cameraError = 'La cámara no está disponible. Verifica que no esté en uso por otra aplicación.';
    } else if (error.name === 'NotAllowedError') {
      this.cameraError = 'Permiso de cámara denegado. Permite el acceso en la configuración del navegador.';
    } else {
      this.cameraError = 'No se puede acceder a la cámara en este momento.';
    }
    this.scannerEnabled = false;
  }

  enableScanner() {
    this.scannerEnabled = true;
  }

  verifyManual(): void {
    if (!this.manualCode?.trim()) {
      this.error = 'Ingresa un código válido';
      return;
    }
    this.verifyReceipt(this.manualCode.trim());
  }

  verifyReceipt(code: string) {
    this.isLoading = true;
    this.error = '';
    this.verificationResult = null;

    this.http.get(`${environment.apiUrl}/api/comprobantes/verificar/${code}`)
      .subscribe({
        next: (response: any) => {
          this.isLoading = false;
          this.verificationResult = response;
          
          if (response.valido) {
            if (confirm('¿Desea validar este boleto?')) {
              this.validateTicket(code);
            }
          }
          this.manualCode = '';
        },
        error: (error) => {
          this.isLoading = false;
          this.error = error.status === 404 ? 'Comprobante no encontrado' : 'Error al verificar el comprobante';
          this.manualCode = '';
        }
      });
  }

  validateTicket(code: string) {
    this.http.put(`${environment.apiUrl}/api/comprobantes/validar/${code}`, {})
    .subscribe({
      next: (response: any) => {
        console.log('Boleto validado exitosamente');
        this.verificationResult = response;
      },
      error: (error) => {
        console.error('Error al validar boleto:', error);
        this.error = 'Error al validar el boleto: ' + (error.error || 'Error desconocido');
      }
    });
  }

  getStatusText(estado: string): string {
    switch(estado) {
      case 'DISPONIBLE': return 'Disponible';
      case 'USADO': return 'Utilizado';
      case 'EXPIRADO': return 'Expirado';
      default: return estado;
    }
  }

  disableScanner() {
    this.scannerEnabled = false;
  }

  formatDate(fecha: string): string {
    const [año, mes, dia] = fecha.split('-');
    return `${dia}/${mes}/${año}`;
  }
}