import { Injectable } from '@angular/core';
import { Lugar } from '../../models/lugar';

@Injectable({
  providedIn: 'root'
})
export class ReservaDataService {

  lugarSeleccionado: Lugar | null = null;
  reservaTemporal: { fechaReserva: string; idiomaTour : string; cantidadAdultos: number; cantidadNinos: number } | null = null;

  constructor() { }

  limpiarDatos() {
    this.lugarSeleccionado = null;
    this.reservaTemporal = null;
  }
  
}
