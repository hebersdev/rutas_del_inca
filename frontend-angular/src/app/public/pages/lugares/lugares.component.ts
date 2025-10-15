import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet } from '@angular/router';
import { Lugar } from '../../../models/lugar';
import { LugaresService } from '../../../core/services/lugares.service';
import { FooterComponent } from '../../../shared/footer/footer.component';
import { HeaderComponent } from '../../../shared/header/header.component';
import { ArrayToStringPipe } from '../../../shared/pipes/array-to-string.pipe';
import { EnumFormatPipe } from '../../../shared/pipes/enum-format.pipe';

@Component({
  selector: 'app-lugares',
  imports: [CommonModule, RouterOutlet, FooterComponent, HeaderComponent, ArrayToStringPipe, EnumFormatPipe],
  templateUrl: './lugares.component.html',
  styleUrls: ['./lugares.component.css', '../../../../styles.css']
})
export class LugaresComponent implements OnInit {

  lugares: Lugar[] = [];

  constructor(
    private lugaresService: LugaresService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.cargarLugares();
  }

  cargarLugares(): void {
    this.lugaresService.listarLugares().subscribe({
      next: (data) => {
        this.lugares = data;
      },
      error: (err) => {
        console.error('Error al cargar lugares', err);
      },
    });
  }

  verDetalles(id: number): void {
    this.router.navigate(['/lugares', id]);
  }
}
