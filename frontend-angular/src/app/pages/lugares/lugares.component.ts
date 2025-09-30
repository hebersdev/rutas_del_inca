import { Component, OnInit } from '@angular/core';
import { Lugares } from '../../models/lugares';
import { LugaresService } from '../../core/services/lugares.service';
import { CommonModule } from '@angular/common';
import { FooterComponent } from '../../shared/footer/footer.component';

@Component({
  selector: 'app-lugares',
  imports: [CommonModule, FooterComponent],
  templateUrl: './lugares.component.html',
  styleUrl: './lugares.component.css'
})
export class LugaresComponent implements OnInit {
  lugares : Lugares[]=[];
  constructor(private lugaresService : LugaresService) {}
  ngOnInit(): void {
      this.cargarLugares();
  }
  cargarLugares(): void {
    this.lugaresService.listarLugares().subscribe({
      next: (data) => {
        this.lugares = data;
      },
      error(err) {
          console.error("Error al cargar lugares", err)
      },
    })
  }
}

