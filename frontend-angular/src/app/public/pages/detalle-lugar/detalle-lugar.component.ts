import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Lugar } from '../../../models/lugar';
import { LugaresService } from '../../../core/services/lugares.service';
import { HeaderComponent } from '../../../shared/header/header.component';
import { FooterComponent } from '../../../shared/footer/footer.component';
import { EnumFormatPipe } from '../../../shared/pipes/enum-format.pipe';
import { ArrayToStringPipe } from '../../../shared/pipes/array-to-string.pipe';
import { BoletoDataService } from '../../../core/services/boleto-data.service';
import { BoletoFormComponent } from '../../../features/boleto-form/boleto-form.component';
import { ResenasComponent } from '../../../features/resenas/resenas.component';

@Component({
  selector: 'app-detalle-lugar',
  standalone: true,
  imports: [
    CommonModule,
    HeaderComponent,
    FooterComponent,
    EnumFormatPipe,
    ArrayToStringPipe,
    BoletoFormComponent,
    ResenasComponent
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
    private BoletoDataService: BoletoDataService
  ) {}

  ngOnInit(): void {
    const slugOrId = this.route.snapshot.paramMap.get('slug');
    if (slugOrId) {
      // Intentar como slug primero, si es número usar ID (compatibilidad)
      if (isNaN(Number(slugOrId))) {
        this.cargarLugarPorSlug(slugOrId);
      } else {
        this.cargarLugar(Number(slugOrId));
      }
    }
  }

  cargarLugar(id: number): void {
    this.lugaresService.obtenerLugarPorId(id).subscribe({
      next: (data) => {
        this.lugar = data;
        console.log('Lugar cargado por ID:', data);
      },
      error: (err) => console.error('Error al cargar detalle del lugar', err),
    });
  }

  cargarLugarPorSlug(slug: string): void {
    this.lugaresService.obtenerLugarPorSlug(slug).subscribe({
      next: (data) => {
        this.lugar = data;
        console.log('Lugar cargado por slug:', data);
      },
      error: (err) => console.error('Error al cargar detalle del lugar por slug', err),
    });
  }

  toggleAcordeon(seccion: string): void {
    this.acordeonActivo = this.acordeonActivo === seccion ? '' : seccion;
  }

  recibirDatos(datos: {
    fechaBoleto: string;
    cantidadAdultos: number;
    cantidadNinos: number;
    idiomaTour: string;
  }) {
    console.log('Datos recibidos del formulario:', datos);
    if (this.lugar) {
      this.BoletoDataService.lugarSeleccionado = this.lugar;
      this.BoletoDataService.BoletoTemporal = {
        ...datos,
        idiomaTour: datos.idiomaTour
      };
      this.router.navigate(['/boleto-pago']);
    }
  }
}
