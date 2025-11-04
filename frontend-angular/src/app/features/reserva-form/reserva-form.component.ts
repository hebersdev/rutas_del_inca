import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Output, OnInit, ElementRef, HostListener, Input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CalendarModule } from 'primeng/calendar';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { LugaresService } from '../../core/services/lugares.service';

@Component({
  selector: 'app-reserva-form',
  standalone: true,
  imports: [CommonModule, FormsModule, CalendarModule, ButtonModule, DropdownModule, HttpClientModule],
  templateUrl: './reserva-form.component.html',
  styleUrls: ['./reserva-form.component.css']
})
export class ReservaFormComponent implements OnInit {
  @Input() lugarId?: number;
  @Output() reservaDatos = new EventEmitter<{
    fechaReserva: string;
    cantidadAdultos: number;
    cantidadNinos: number;
    idiomaTour: string;
  }>();

  fechaReserva!: Date;
  cantidadAdultos = 1;
  cantidadNinos = 0;
  mostrarSelector = false;
  minDate!: Date;
  es: any;

  idiomas: any[] = [];
  idiomaSeleccionado: string = '';

  constructor(
    private eRef: ElementRef,
    private lugaresService: LugaresService
  ) {}

  ngOnInit() {
    this.minDate = new Date();
    this.minDate.setHours(0, 0, 0, 0);

    this.es = {
      firstDayOfWeek: 1,
      dayNames: ['domingo', 'lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado'],
      dayNamesShort: ['dom', 'lun', 'mar', 'mié', 'jue', 'vie', 'sáb'],
      dayNamesMin: ['D', 'L', 'M', 'X', 'J', 'V', 'S'],
      monthNames: [
        'enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio',
        'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre'
      ],
      monthNamesShort: [
        'ene.', 'feb.', 'mar.', 'abr.', 'may.', 'jun.',
        'jul.', 'ago.', 'sep.', 'oct.', 'nov.', 'dic.'
      ],
    };

    if (this.lugarId) {
      this.cargarIdiomasPorLugar(this.lugarId);
    }
  }

  cargarIdiomasPorLugar(idLugar: number) {
    this.lugaresService.obtenerLugarPorId(idLugar).subscribe({
      next: (lugar) => {
        if (lugar.idiomasTour && Array.isArray(lugar.idiomasTour)) {
          this.idiomas = lugar.idiomasTour.map((idioma: any) => {
            const valorIdioma = typeof idioma === 'string' ? idioma : idioma.value || idioma;
            
            return {
              label: this.formatearIdioma(valorIdioma),
              value: valorIdioma
            };
          });
          
          if (this.idiomas.length > 0) {
            this.idiomaSeleccionado = this.idiomas[0].value;
          }
        } else {
          this.idiomas = [];
        }
      },
      error: (err) => console.error('Error al obtener los idiomas del lugar:', err)
    });
  }

  formatearIdioma(idioma: string): string {
    const formatos: { [key: string]: string } = {
      'ESPAÑOL': 'Español',
      'INGLES': 'Inglés', 
      'FRANCES': 'Francés',
      'JAPONES': 'Japonés',
      'PORTUGUES': 'Portugués'
    };
    
    return formatos[idioma] || idioma.charAt(0) + idioma.slice(1).toLowerCase();
  }

  toggleSelector() {
    this.mostrarSelector = !this.mostrarSelector;
  }

  @HostListener('document:click', ['$event'])
  handleClickOutside(event: MouseEvent) {
    if (this.mostrarSelector && !this.eRef.nativeElement.contains(event.target)) {
      this.mostrarSelector = false;
    }
  }

  aumentarAdultos(event: Event) {
    event.stopPropagation();
    this.cantidadAdultos++;
  }

  disminuirAdultos(event: Event) {
    event.stopPropagation();
    if (this.cantidadAdultos > 1) {
      this.cantidadAdultos--;
    }
  }

  aumentarNinos(event: Event) {
    event.stopPropagation();
    this.cantidadNinos++;
  }

  disminuirNinos(event: Event) {
    event.stopPropagation();
    if (this.cantidadNinos > 0) {
      this.cantidadNinos--;
    }
  }

  textoParticipantes() {
    const adultos = this.cantidadAdultos;
    const ninos = this.cantidadNinos;

    if (adultos === 1 && ninos === 0) return '1 adulto';
    if (adultos > 0 && ninos === 0) return `${adultos} adultos`;
    if (adultos === 1 && ninos > 0) return `1 adulto, ${ninos} ${ninos === 1 ? 'niño' : 'niños'}`;
    if (adultos > 0 && ninos > 0) return `${adultos} adultos, ${ninos} ${ninos === 1 ? 'niño' : 'niños'}`;
    return 'Participantes';
  }

  enviarReserva() {
    if (!this.fechaReserva || !this.idiomaSeleccionado) {
      alert('Por favor selecciona la fecha y el idioma del tour.');
      return;
    }

    const fechaISO = this.fechaReserva.toISOString();
    const fechaSolo = fechaISO.split('T')[0];

    this.reservaDatos.emit({
      fechaReserva: fechaSolo,
      cantidadAdultos: this.cantidadAdultos,
      cantidadNinos: this.cantidadNinos,
      idiomaTour: this.idiomaSeleccionado
    });
  }
}