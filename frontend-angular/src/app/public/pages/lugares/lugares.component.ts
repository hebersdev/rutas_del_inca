import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { Lugares } from '../../../models/lugares';
import { LugaresService } from '../../../core/services/lugares.service';
import { FooterComponent } from '../../../shared/footer/footer.component';
import { HeaderComponent } from '../../../shared/header/header.component';

@Component({
  selector: 'app-lugares',
  imports: [CommonModule, FooterComponent, RouterOutlet, HeaderComponent],
  templateUrl: './lugares.component.html',
  styleUrls: ['./lugares.component.css', '../../../../styles.css']
})
export class LugaresComponent implements OnInit {

  lugares : Lugares[]=[];
  modalesAbiertos: { [key: number]: boolean } = {};
  constructor(private lugaresService : LugaresService) {}
  ngOnInit(): void {
      this.cargarLugares();
  }
  cargarLugares(): void {
    this.lugaresService.listarLugares().subscribe({
      next: (data) => {
        this.lugares = data;
        this.lugares.forEach(lugar => this.modalesAbiertos[lugar.id_lugar] = false);
      
      },
      error(err) {
          console.error("Error al cargar lugares", err)
      },
    })
  }
   abrirModal(id: number): void {
    this.modalesAbiertos[id] = true;
  }

  // Cerrar modal por id
  cerrarModal(id: number): void {
    this.modalesAbiertos[id] = false;
  }

  // Calcular precio con descuento
  precioConDescuento(lugar: Lugares): number {
    if (!lugar.descuento || lugar.descuento <= 0) return lugar.precio;
    return lugar.precio * (100 - lugar.descuento) / 100;
  }
}

