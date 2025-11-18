import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Output, OnInit, ElementRef, HostListener, Input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CalendarModule } from 'primeng/calendar';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { LugaresService } from '../../core/services/lugares.service';

@Component({
  selector: 'app-boleto-form',
  standalone: true,
  imports: [CommonModule, FormsModule, CalendarModule, ButtonModule, DropdownModule],
  templateUrl: './boleto-form.component.html',
  styleUrl: './boleto-form.component.css'
})
export class BoletoFormComponent implements OnInit {

  @Input() lugarId?: number;

  @Output() BoletoDatos = new EventEmitter<{
    fechaBoleto: string;
    cantidadAdultos: number;
    cantidadNinos: number;
    idiomaTour: string;
    categoriaLugar: string;
  }>();

  fechaBoleto!: Date;
  cantidadAdultos = 1;
  cantidadNinos = 0;
  idiomas: { label: string; value: string }[] = [];
  idiomaSeleccionado: string = '';
  categoriaLugar: string = '';

  // ---------- CALENDARIO ----------
  minDate: Date = new Date();
  es: any = {
    firstDayOfWeek: 1,
    dayNames: ["domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado"],
    dayNamesShort: ["dom", "lun", "mar", "mié", "jue", "vie", "sáb"],
    dayNamesMin: ["D", "L", "M", "M", "J", "V", "S"],
    monthNames: [
      "enero", "febrero", "marzo", "abril", "mayo", "junio",
      "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    ],
    today: "Hoy",
    clear: "Limpiar"
  };

  mostrarSelector: boolean = false;

  constructor(
    private eRef: ElementRef,
    private lugaresService: LugaresService
  ) {}

  ngOnInit() {
    if (this.lugarId) {
      this.cargarDatosDelLugar(this.lugarId);
    }
  }

  cargarDatosDelLugar(idLugar: number) {
    this.lugaresService.obtenerLugarPorId(idLugar).subscribe({
      next: (lugar) => {

        if (Array.isArray(lugar.idiomasTour)) {
          this.idiomas = lugar.idiomasTour.map((idioma: string) => ({
            label: this.formatearIdioma(idioma),
            value: idioma
          }));

          this.idiomaSeleccionado = this.idiomas[0]?.value || '';
        } else {
          this.idiomas = [];
        }

        this.categoriaLugar =
          typeof lugar.categoriaLugar === 'string' ? lugar.categoriaLugar : '';
      }
    });
  }

  formatearIdioma(idioma: string): string {
    const formatos: any = {
      'ESPAÑOL': 'Español',
      'INGLES': 'Inglés',
      'FRANCES': 'Francés',
      'JAPONES': 'Japonés',
      'PORTUGUES': 'Portugués'
    };
    return formatos[idioma] || idioma;
  }

  toggleSelector() {
    this.mostrarSelector = !this.mostrarSelector;
  }

  aumentarAdultos(event: Event) {
    event.stopPropagation();
    this.cantidadAdultos++;
  }

  disminuirAdultos(event: Event) {
    event.stopPropagation();
    if (this.cantidadAdultos > 1) this.cantidadAdultos--;
  }

  aumentarNinos(event: Event) {
    event.stopPropagation();
    this.cantidadNinos++;
    
  }

  disminuirNinos(event: Event) {
    event.stopPropagation();
    if (this.cantidadNinos > 0) this.cantidadNinos--;
  }

  textoParticipantes() {
  const adultosLabel = this.cantidadAdultos === 1 ? 'adulto' : 'adultos';
  const ninosLabel   = this.cantidadNinos === 1 ? 'niño'   : 'niños';

  if (this.cantidadNinos > 0) {
    return `${this.cantidadAdultos} ${adultosLabel}, ${this.cantidadNinos} ${ninosLabel}`;
  }

  return `${this.cantidadAdultos} ${adultosLabel}`;
}

  enviarBoleto() {
    if (!this.fechaBoleto || !this.idiomaSeleccionado) {
      alert('Selecciona la fecha y el idioma.');
      return;
    }

    const fechaSolo = this.fechaBoleto.toISOString().split('T')[0];

    this.BoletoDatos.emit({
      fechaBoleto: fechaSolo,
      cantidadAdultos: this.cantidadAdultos,
      cantidadNinos: this.cantidadNinos,
      idiomaTour: this.idiomaSeleccionado,
      categoriaLugar: this.categoriaLugar
    });
  }

  @HostListener('document:click', ['$event'])
  clickFuera(event: any) {
    if (!this.eRef.nativeElement.contains(event.target)) {
      this.mostrarSelector = false;
    }
  }
}
