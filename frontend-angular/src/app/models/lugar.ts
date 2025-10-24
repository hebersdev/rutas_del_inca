import { actividadesLugar } from "./actividadLugar";
import { CategoriaLugar } from "./categoriaLugar";
import { IdiomaTour } from "./idiomaTour";

export interface Lugar {
  id_lugar: number;
  nombre: string;
  descripcion: string;
  categoriaLugar: CategoriaLugar[];
  precio: number;
  duracionTour: number;
  idiomasTour: IdiomaTour[];
  actividadesProgramadas: string[];
  imagenUrl?: string;
  detalle: string;
  actividadesLugar: actividadesLugar[];
  permitido?: string[];
  noPermitido? : string[];
  noAptoPara?: string[];
  incluye: string[];
  linkDireccion : string;
  horariosDisponibles?: string[];
  stockAdultosPorHorario?: number;
  stockNinosPorHorario?: number;
  maxPorReserva?: number;
  codigoPagoComercio?: string;
}

export interface CreateLugarRequest {
  nombre: string;
  descripcion: string;
  categoriaLugar: CategoriaLugar[];
  precio: number;
  duracionTour: number;
  idiomasTour: IdiomaTour[];
  detalle: string;
  actividadesProgramadas: string[];
  imagenUrl?: string;
  actividadesLugar: actividadesLugar[];
  permitido?: string[];
  noAptoPara?: string[];
  incluye: string[];
  linkDireccion : string;
  horariosDisponibles?: string[];
  stockAdultosPorHorario?: number;
  stockNinosPorHorario?: number;
  maxPorReserva?: number;
  codigoPagoComercio?: string;

}