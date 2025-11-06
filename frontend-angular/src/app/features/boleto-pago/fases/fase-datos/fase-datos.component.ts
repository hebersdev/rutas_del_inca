import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Output, Input, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CalendarModule } from 'primeng/calendar';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { DividerModule } from 'primeng/divider';
import { CardModule } from 'primeng/card';
import { IftaLabelModule } from 'primeng/iftalabel';
import { AuthService } from '../../../auth/auth.service';
import { BoletoDataService } from '../../../../core/services/boleto-data.service';

@Component({
  selector: 'app-fase-datos',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CalendarModule,
    ButtonModule,
    InputTextModule,
    DividerModule,
    CardModule,
    IftaLabelModule
  ],
  templateUrl: './fase-datos.component.html',
  styleUrls: ['./fase-datos.component.css']
})
export class FaseDatosComponent implements OnInit {
  @Output() continuar = new EventEmitter<void>();
  @Input() lugar: any;

  nombre = '';
  correo = '';
  personas: any[] = [];
  precioTotal: number = 0;

  constructor(
    private BoletoDataService: BoletoDataService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.cargarDatosUsuario();
    this.actualizarAcompanantes();
    this.calcularPrecioTotal();
  }

  cargarDatosUsuario() {
    const userData = this.authService.getUserData();

    if (userData) {
      this.nombre = userData.nombre || '';
      this.correo = userData.email || userData.username || '';
    } else {
      const username = this.authService.getUsername();
      if (username) {
        this.correo = username;
        this.nombre = username.split('@')[0];
      }
    }
  }

  actualizarAcompanantes() {
    const totalPersonas = (this.BoletoDataService.BoletoTemporal?.cantidadAdultos || 1) - 1;
    this.personas = Array.from({ length: Math.max(0, totalPersonas) }, () => ({
      nombres: '',
      apellidos: '',
      fechaNacimiento: null
    }));
  }

  calcularPrecioTotal() {
    if (this.lugar && this.BoletoDataService.BoletoTemporal) {
      const cantidadAdultos = this.BoletoDataService.BoletoTemporal.cantidadAdultos || 0;
      const cantidadNinos = this.BoletoDataService.BoletoTemporal.cantidadNinos || 0;

      this.precioTotal = (cantidadAdultos * this.lugar.precio) + (cantidadNinos * this.lugar.precio * 0.5);
    }
  }

  continuarAPago() {
    if (this.nombre.trim() && this.correo.trim()) {
      this.continuar.emit();
    } else {
      alert('Completa todos los campos obligatorios.');
    }
  }
}
