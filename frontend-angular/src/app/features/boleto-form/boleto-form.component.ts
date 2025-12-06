import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Output, OnInit, Input, ViewChild } from '@angular/core';
import { ButtonModule } from 'primeng/button';
import { LugaresService } from '../../core/services/lugares.service';
import { ParticipantSelectorComponent, ParticipantsData } from '../../shared/participant-selector/participant-selector.component';
import { DatePickerComponent, DateSelection } from '../../shared/date-picker/date-picker.component';
import { LanguageSelectorComponent, LanguageOption } from '../../shared/language-selector/language-selector.component';

@Component({
  selector: 'app-boleto-form',
  standalone: true,
  imports: [CommonModule, ButtonModule, ParticipantSelectorComponent, DatePickerComponent, LanguageSelectorComponent],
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

  @ViewChild(DatePickerComponent) datePicker!: DatePickerComponent;
  @ViewChild(LanguageSelectorComponent) languageSelector!: LanguageSelectorComponent;

  fechaBoleto!: Date;
  cantidadAdultos = 1;
  cantidadNinos = 0;
  idiomas: LanguageOption[] = [];
  idiomaSeleccionado: string = '';
  categoriaLugar: string = '';

  minDate: Date = new Date();
  isSubmitted: boolean = false;

  constructor(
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
            value: idioma.toLowerCase()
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
      'ESPANOL': 'Español',
      'INGLES': 'Inglés',
      'FRANCES': 'Francés',
      'JAPONES': 'Japonés',
      'PORTUGUES': 'Portugués'
    };
    return formatos[idioma] || idioma;
  }

  onParticipantesChange(data: ParticipantsData): void {
    this.cantidadAdultos = data.adults;
    this.cantidadNinos = data.children;
  }

  onDateChange(selection: DateSelection): void {
    this.fechaBoleto = selection.date;
  }

  enviarBoleto() {
    this.isSubmitted = true;

    if (!this.fechaBoleto) {
      setTimeout(() => {
        this.datePicker.open();
      }, 0);
      return;
    }

    if (!this.idiomaSeleccionado) {
      setTimeout(() => {
        this.languageSelector.open();
      }, 0);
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
}
