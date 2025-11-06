import { Injectable } from '@angular/core';
import { Lugar } from '../../models/lugar';

@Injectable({
  providedIn: 'root'
})
export class BoletoDataService {

  lugarSeleccionado: Lugar | null = null;
  BoletoTemporal: { fechaBoleto: string; idiomaTour : string; cantidadAdultos: number; cantidadNinos: number } | null = null;

  constructor() { }

  limpiarDatos() {
    this.lugarSeleccionado = null;
    this.BoletoTemporal = null;
  }
  
}
