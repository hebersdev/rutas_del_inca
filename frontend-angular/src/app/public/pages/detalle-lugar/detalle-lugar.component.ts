import { Component } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Lugar } from '../../../models/lugar';
import { LugaresService } from '../../../core/services/lugares.service';
import { CommonModule } from '@angular/common';
import { HeaderComponent } from "../../../shared/header/header.component";
import { FooterComponent } from "../../../shared/footer/footer.component";
import { EnumFormatPipe } from '../../../shared/pipes/enum-format.pipe';
import { ArrayToStringPipe } from '../../../shared/pipes/array-to-string.pipe';

@Component({
  selector: 'app-detalle-lugar',
  imports: [CommonModule, HeaderComponent, FooterComponent, EnumFormatPipe, ArrayToStringPipe],
  templateUrl: './detalle-lugar.component.html',
  styleUrl: './detalle-lugar.component.css'
})
export class DetalleLugarComponent {
  lugar?: Lugar;
  acordeonActivo: string = 'que-haras';
  mostrarDetalleCompleto: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private lugaresService: LugaresService,
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.cargarLugar(id);
    }
  }

  cargarLugar(id: number): void {
    this.lugaresService.obtenerLugarPorId(id).subscribe({
      next: (data) => (this.lugar = data),
      error: (err) => console.error('Error al cargar detalle del lugar', err),
    });
  }

  toggleAcordeon(seccion: string) {
    if (this.acordeonActivo === seccion) {
      this.acordeonActivo = '';
    } else {
      this.acordeonActivo = seccion;
    }
  }
}