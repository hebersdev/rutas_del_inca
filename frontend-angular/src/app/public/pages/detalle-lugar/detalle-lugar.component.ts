import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';

import { Lugar } from '../../../models/lugar';
import { LugaresService } from '../../../core/services/lugares.service';
import { ReservaDataService } from '../../../core/services/reserva-data.service';

import { HeaderComponent } from '../../../shared/header/header.component';
import { FooterComponent } from '../../../shared/footer/footer.component';
import { EnumFormatPipe } from '../../../shared/pipes/enum-format.pipe';
import { ArrayToStringPipe } from '../../../shared/pipes/array-to-string.pipe';
import { ReservaFormComponent } from '../../../features/reserva-form/reserva-form.component';

@Component({
  selector: 'app-detalle-lugar',
  standalone: true,
  imports: [
    CommonModule,
    HeaderComponent,
    FooterComponent,
    EnumFormatPipe,
    ArrayToStringPipe,
    ReservaFormComponent
  ],
  templateUrl: './detalle-lugar.component.html',
  styleUrls: ['./detalle-lugar.component.css']
})
export class DetalleLugarComponent implements OnInit {
  lugar?: Lugar;
  acordeonActivo = 'que-haras';
  mostrarDetalleCompleto = false;

  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private lugaresService: LugaresService,
    private reservaDataService: ReservaDataService
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.cargarLugar(id);
    }
  }

  cargarLugar(id: number): void {
    this.lugaresService.obtenerLugarPorId(id).subscribe({
      next: (data) => {
        this.lugar = data;
        console.log('Lugar cargado en detalle:', data);
        console.log('ID del lugar:', data.id_lugar);  
      },
      error: (err) => console.error('Error al cargar detalle del lugar', err),
    });
  }

  toggleAcordeon(seccion: string): void {
    this.acordeonActivo = this.acordeonActivo === seccion ? '' : seccion;
  }

  recibirDatos(datos: { 
    fechaReserva: string; 
    cantidadAdultos: number; 
    cantidadNinos: number;
    idiomaTour: string;
  }) {
    console.log('Datos recibidos del formulario:', datos);
    if (this.lugar) {
      this.reservaDataService.lugarSeleccionado = this.lugar;
      this.reservaDataService.reservaTemporal = {
        ...datos,
        idiomaTour: datos.idiomaTour
      };
      this.router.navigate(['/reserva-pago']);
    }
  }
}